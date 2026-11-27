package cl.duoc.cafeteria.service;

import cl.duoc.cafeteria.dto.RegistroRequest;
import cl.duoc.cafeteria.dto.UsuarioRequest;
import cl.duoc.cafeteria.model.Usuario;
import cl.duoc.cafeteria.repository.UsuarioRepository;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import java.util.List;

// Lógica de negocio de los usuarios (CRUD + registro de clientes)
@Service
public class UsuarioService {
    private final UsuarioRepository repository;
    private final PasswordEncoder encoder;

    public UsuarioService(UsuarioRepository repository, PasswordEncoder encoder) {
        this.repository = repository;
        this.encoder = encoder;
    }

    public List<Usuario> list() { return repository.findAll(); }

    public Usuario find(Long id) {
        return repository.findById(id).orElseThrow(() ->
            new ResponseStatusException(HttpStatus.NOT_FOUND, "Usuario no encontrado"));
    }

    public Usuario findByCorreo(String correo) {
        return repository.findByCorreoIgnoreCase(correo).orElseThrow(() ->
            new ResponseStatusException(HttpStatus.NOT_FOUND, "Usuario no encontrado"));
    }

    // Un cliente crea su propia cuenta: siempre queda con rol "cliente"
    public Usuario registrar(RegistroRequest input) {
        revisarCorreoLibre(input.correo(), null);
        Usuario usuario = new Usuario();
        usuario.setNombre(input.nombre().trim());
        usuario.setApellidos(input.apellidos().trim());
        usuario.setCorreo(input.correo().trim().toLowerCase());
        usuario.setClave(encoder.encode(input.clave()));
        usuario.setRol("cliente");
        usuario.setCalle(input.calle().trim());
        usuario.setRegion(input.region());
        usuario.setComuna(input.comuna());
        return repository.save(usuario);
    }

    // El administrador crea un usuario y elige su rol
    public Usuario create(UsuarioRequest input) {
        if (input.clave() == null || input.clave().length() < 6) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                "La contraseña debe tener al menos 6 caracteres");
        }
        revisarCorreoLibre(input.correo(), null);
        Usuario usuario = new Usuario();
        copiarDatos(input, usuario);
        return repository.save(usuario);
    }

    public Usuario update(Long id, UsuarioRequest input) {
        Usuario usuario = find(id);
        revisarCorreoLibre(input.correo(), id);
        copiarDatos(input, usuario);
        return repository.save(usuario);
    }

    // correoActual = quien está conectado: nadie puede borrar su propia cuenta
    public void delete(Long id, String correoActual) {
        Usuario usuario = find(id);
        if (usuario.getCorreo().equalsIgnoreCase(correoActual)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                "No puedes eliminar tu propia cuenta");
        }
        repository.delete(usuario);
    }

    // Regla de negocio: el correo no se puede repetir
    private void revisarCorreoLibre(String correo, Long idActual) {
        repository.findByCorreoIgnoreCase(correo.trim()).ifPresent(existente -> {
            if (!existente.getId().equals(idActual)) {
                throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "Ya existe un usuario con ese correo");
            }
        });
    }

    private void copiarDatos(UsuarioRequest input, Usuario usuario) {
        if (!input.rol().equals("admin") && !input.rol().equals("cliente")) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                "El rol debe ser admin o cliente");
        }
        // Si la clave viene vacía (al editar) se mantiene la anterior
        if (input.clave() != null && !input.clave().isBlank()) {
            if (input.clave().length() < 6) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "La contraseña debe tener al menos 6 caracteres");
            }
            usuario.setClave(encoder.encode(input.clave()));
        }
        usuario.setNombre(input.nombre().trim());
        usuario.setApellidos(input.apellidos() == null ? "" : input.apellidos().trim());
        usuario.setCorreo(input.correo().trim().toLowerCase());
        usuario.setRol(input.rol());
        usuario.setCalle(input.calle());
        usuario.setRegion(input.region());
        usuario.setComuna(input.comuna());
    }
}
