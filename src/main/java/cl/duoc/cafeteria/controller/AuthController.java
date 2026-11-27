package cl.duoc.cafeteria.controller;

import cl.duoc.cafeteria.dto.LoginRequest;
import cl.duoc.cafeteria.dto.RegistroRequest;
import cl.duoc.cafeteria.model.Usuario;
import cl.duoc.cafeteria.service.UsuarioService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.*;
import org.springframework.web.bind.annotation.*;
import java.time.Instant;
import java.util.Map;

// Endpoints públicos para iniciar sesión y registrarse: /api/auth
@RestController
@RequestMapping("/api/auth")
public class AuthController {
    private final AuthenticationManager authentication;
    private final JwtEncoder encoder;
    private final UsuarioService usuarios;

    public AuthController(AuthenticationManager authentication, JwtEncoder encoder,
                          UsuarioService usuarios) {
        this.authentication = authentication;
        this.encoder = encoder;
        this.usuarios = usuarios;
    }

    @PostMapping("/login")
    public ResponseEntity<?> login(@Valid @RequestBody LoginRequest input) {
        try {
            // Spring Security revisa el correo y la contraseña cifrada (BCrypt)
            authentication.authenticate(
                new UsernamePasswordAuthenticationToken(input.correo(), input.clave()));
        } catch (AuthenticationException ex) {
            return ResponseEntity.status(401)
                .body(Map.of("message", "Correo o contraseña incorrectos"));
        }
        return ResponseEntity.ok(respuestaConToken(usuarios.findByCorreo(input.correo())));
    }

    // Crea la cuenta (siempre como cliente) y la deja con sesión iniciada
    @PostMapping("/registro")
    public ResponseEntity<?> registro(@Valid @RequestBody RegistroRequest input) {
        Usuario nuevo = usuarios.registrar(input);
        return ResponseEntity.status(201).body(respuestaConToken(nuevo));
    }

    // Arma el token JWT: quién es (sub), su rol, cuándo vence (exp) y quién lo emitió (iss)
    private Map<String, Object> respuestaConToken(Usuario usuario) {
        Instant now = Instant.now();
        long expiresIn = 3600; // 1 hora
        JwtClaimsSet claims = JwtClaimsSet.builder()
            .issuer("cafeteria-api").subject(usuario.getCorreo())
            .claim("rol", usuario.getRol().toUpperCase())
            .issuedAt(now).expiresAt(now.plusSeconds(expiresIn)).build();
        JwsHeader header = JwsHeader.with(MacAlgorithm.HS256).build();
        String token = encoder.encode(
            JwtEncoderParameters.from(header, claims)).getTokenValue();
        return Map.of(
            "accessToken", token,
            "tokenType", "Bearer",
            "expiresIn", expiresIn,
            "usuario", usuario);
    }
}
