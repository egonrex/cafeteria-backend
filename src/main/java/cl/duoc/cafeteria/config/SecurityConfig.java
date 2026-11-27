package cl.duoc.cafeteria.config;

import cl.duoc.cafeteria.repository.UsuarioRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.nimbusds.jose.jwk.source.ImmutableSecret;
import javax.crypto.SecretKey;
import javax.crypto.spec.SecretKeySpec;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.env.Environment;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.ProviderManager;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.*;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationConverter;
import org.springframework.security.oauth2.server.resource.authentication.JwtGrantedAuthoritiesConverter;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.access.AccessDeniedHandler;
import java.util.Base64;
import java.util.Map;

@Configuration
public class SecurityConfig {
    @Bean
    PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    // Los usuarios se buscan en la base de datos por su correo.
    // El rol ("admin" o "cliente") se convierte en ROLE_ADMIN o ROLE_CLIENTE.
    @Bean
    UserDetailsService users(UsuarioRepository usuarios) {
        return correo -> usuarios.findByCorreoIgnoreCase(correo)
            .map(u -> User.withUsername(u.getCorreo())
                .password(u.getClave())
                .roles(u.getRol().toUpperCase())
                .build())
            .orElseThrow(() -> new UsernameNotFoundException("Usuario no encontrado"));
    }

    @Bean
    AuthenticationManager authenticationManager(
            UserDetailsService users, PasswordEncoder encoder) {
        DaoAuthenticationProvider provider = new DaoAuthenticationProvider();
        provider.setUserDetailsService(users);
        provider.setPasswordEncoder(encoder);
        return new ProviderManager(provider);
    }

    // La clave para firmar el token viene de una variable de entorno, no del código
    @Bean
    SecretKey jwtKey(Environment env) {
        byte[] bytes = Base64.getDecoder().decode(
            env.getRequiredProperty("JWT_SECRET_BASE64"));
        if (bytes.length < 32) {
            throw new IllegalArgumentException("JWT requiere al menos 32 bytes");
        }
        return new SecretKeySpec(bytes, "HmacSHA256");
    }

    @Bean
    JwtEncoder jwtEncoder(SecretKey key) {
        return new NimbusJwtEncoder(new ImmutableSecret<>(key));
    }

    @Bean
    JwtDecoder jwtDecoder(SecretKey key) {
        NimbusJwtDecoder decoder = NimbusJwtDecoder.withSecretKey(key)
            .macAlgorithm(MacAlgorithm.HS256).build();
        decoder.setJwtValidator(
            JwtValidators.createDefaultWithIssuer("cafeteria-api"));
        return decoder;
    }

    // Lee el claim "rol" del token (ej: "ADMIN") y lo convierte en ROLE_ADMIN
    @Bean
    JwtAuthenticationConverter jwtAuthenticationConverter() {
        JwtGrantedAuthoritiesConverter roles = new JwtGrantedAuthoritiesConverter();
        roles.setAuthoritiesClaimName("rol");
        roles.setAuthorityPrefix("ROLE_");
        JwtAuthenticationConverter converter = new JwtAuthenticationConverter();
        converter.setJwtGrantedAuthoritiesConverter(roles);
        return converter;
    }

    @Bean
    SecurityFilterChain securityFilterChain(HttpSecurity http,
            ObjectMapper mapper) throws Exception {
        // 401: no hay token o el token no es válido
        AuthenticationEntryPoint unauthorized = (request, response, ex) -> {
            response.setStatus(401);
            response.setContentType("application/json");
            mapper.writeValue(response.getOutputStream(),
                Map.of("message", "Inicia sesión con un token válido"));
        };
        // 403: el token es válido, pero el rol no tiene permiso
        AccessDeniedHandler forbidden = (request, response, ex) -> {
            response.setStatus(403);
            response.setContentType("application/json");
            mapper.writeValue(response.getOutputStream(),
                Map.of("message", "No tienes permisos para esta acción"));
        };
        http.cors(Customizer.withDefaults())
            .csrf(csrf -> csrf.disable())
            .sessionManagement(session -> session
                .sessionCreationPolicy(SessionCreationPolicy.STATELESS))
            .authorizeHttpRequests(auth -> auth
                .requestMatchers(HttpMethod.OPTIONS, "/**").permitAll()
                .requestMatchers("/api/auth/login", "/api/auth/registro", "/error",
                    "/v3/api-docs/**", "/swagger-ui/**", "/swagger-ui.html").permitAll()
                // La tienda es pública: cualquiera puede VER productos y categorías
                .requestMatchers(HttpMethod.GET, "/api/productos", "/api/productos/**",
                    "/api/categorias", "/api/categorias/**").permitAll()
                // Crear, editar y eliminar productos o categorías: solo ADMIN
                .requestMatchers("/api/productos", "/api/productos/**",
                    "/api/categorias", "/api/categorias/**").hasRole("ADMIN")
                // CRUD de usuarios: solo ADMIN
                .requestMatchers("/api/usuarios", "/api/usuarios/**").hasRole("ADMIN")
                // Órdenes: comprar y ver su boleta requiere sesión (cliente o admin).
                // En GET /{id} el controlador revisa que la orden sea suya o que sea admin.
                .requestMatchers(HttpMethod.POST, "/api/ordenes").authenticated()
                .requestMatchers(HttpMethod.GET, "/api/ordenes/*").authenticated()
                // Listar, cambiar estado y eliminar órdenes: solo ADMIN
                .requestMatchers("/api/ordenes", "/api/ordenes/**").hasRole("ADMIN")
                .anyRequest().denyAll())
            .exceptionHandling(errors -> errors
                .authenticationEntryPoint(unauthorized)
                .accessDeniedHandler(forbidden))
            .oauth2ResourceServer(oauth -> oauth
                .jwt(jwt -> jwt.jwtAuthenticationConverter(jwtAuthenticationConverter()))
                .authenticationEntryPoint(unauthorized)
                .accessDeniedHandler(forbidden));
        return http.build();
    }
}
