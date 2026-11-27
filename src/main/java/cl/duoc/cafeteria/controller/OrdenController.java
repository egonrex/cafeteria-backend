package cl.duoc.cafeteria.controller;

import cl.duoc.cafeteria.dto.EstadoRequest;
import cl.duoc.cafeteria.dto.OrdenRequest;
import cl.duoc.cafeteria.model.Orden;
import cl.duoc.cafeteria.service.OrdenService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import java.net.URI;
import java.util.List;

// Endpoints REST de las órdenes: /api/ordenes
@RestController
@RequestMapping("/api/ordenes")
public class OrdenController {
    private final OrdenService service;

    public OrdenController(OrdenService service) {
        this.service = service;
    }

    // Solo admin (regla en SecurityConfig)
    @GetMapping
    public List<Orden> list() {
        return service.list();
    }

    // El dueño de la orden o un admin
    @GetMapping("/{id}")
    public Orden find(@PathVariable Long id, Authentication auth) {
        Orden orden = service.find(id);
        boolean esAdmin = auth.getAuthorities().stream()
            .anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN"));
        if (!esAdmin && !orden.getUsuarioCorreo().equalsIgnoreCase(auth.getName())) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN,
                "No tienes permisos para ver esta orden");
        }
        return orden;
    }

    // Cualquier usuario con sesión puede comprar. El correo de la cuenta sale del token.
    @PostMapping
    public ResponseEntity<Orden> create(@Valid @RequestBody OrdenRequest input, Authentication auth) {
        Orden creada = service.create(input, auth.getName());
        return ResponseEntity.created(URI.create("/api/ordenes/" + creada.getId())).body(creada);
    }

    // Solo admin: cambiar estado
    @PutMapping("/{id}")
    public Orden updateEstado(@PathVariable Long id, @Valid @RequestBody EstadoRequest input) {
        return service.updateEstado(id, input.estado());
    }

    // Solo admin
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        service.delete(id);
        return ResponseEntity.noContent().build();
    }
}
