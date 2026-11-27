package cl.duoc.cafeteria.controller;

import cl.duoc.cafeteria.dto.UsuarioRequest;
import cl.duoc.cafeteria.model.Usuario;
import cl.duoc.cafeteria.service.UsuarioService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;
import java.net.URI;
import java.util.List;

// Endpoints REST del CRUD de usuarios: /api/usuarios (solo ADMIN, ver SecurityConfig)
@RestController
@RequestMapping("/api/usuarios")
public class UsuarioController {
    private final UsuarioService service;

    public UsuarioController(UsuarioService service) { this.service = service; }

    @GetMapping
    public List<Usuario> list() { return service.list(); }

    @GetMapping("/{id}")
    public Usuario find(@PathVariable Long id) { return service.find(id); }

    @PostMapping
    public ResponseEntity<Usuario> create(@Valid @RequestBody UsuarioRequest input) {
        Usuario usuario = service.create(input);
        return ResponseEntity.created(URI.create("/api/usuarios/" + usuario.getId()))
            .body(usuario);
    }

    @PutMapping("/{id}")
    public Usuario update(@PathVariable Long id,
                          @Valid @RequestBody UsuarioRequest input) {
        return service.update(id, input);
    }

    // jwt.getSubject() es el correo de quien hace la petición (viene en el token)
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id,
                                       @AuthenticationPrincipal Jwt jwt) {
        service.delete(id, jwt.getSubject());
        return ResponseEntity.noContent().build();
    }
}
