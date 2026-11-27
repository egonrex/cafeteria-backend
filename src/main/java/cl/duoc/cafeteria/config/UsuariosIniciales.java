package cl.duoc.cafeteria.config;

import cl.duoc.cafeteria.model.Usuario;
import cl.duoc.cafeteria.repository.UsuarioRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

// Al iniciar la API, si no hay usuarios, crea un administrador y un cliente de prueba.
// Las contraseñas se guardan cifradas con BCrypt.
@Component
public class UsuariosIniciales implements CommandLineRunner {
    private final UsuarioRepository usuarios;
    private final PasswordEncoder encoder;

    public UsuariosIniciales(UsuarioRepository usuarios, PasswordEncoder encoder) {
        this.usuarios = usuarios;
        this.encoder = encoder;
    }

    @Override
    public void run(String... args) {
        if (usuarios.count() > 0) return;
        crear("Admin", "Café Aroma", "admin@cafearoma.cl", "admin123", "admin",
            "Av. Siempre Viva 123", "Región Metropolitana", "Santiago");
        crear("Camila", "Rojas", "cliente@cafearoma.cl", "cliente123", "cliente",
            "Los Aromos 456", "Región Metropolitana", "Maipú");
    }

    private void crear(String nombre, String apellidos, String correo, String clave,
                       String rol, String calle, String region, String comuna) {
        Usuario usuario = new Usuario();
        usuario.setNombre(nombre);
        usuario.setApellidos(apellidos);
        usuario.setCorreo(correo);
        usuario.setClave(encoder.encode(clave));
        usuario.setRol(rol);
        usuario.setCalle(calle);
        usuario.setRegion(region);
        usuario.setComuna(comuna);
        usuarios.save(usuario);
    }
}
