package cl.duoc.cafeteria.controller;

import cl.duoc.cafeteria.dto.ProductoRequest;
import cl.duoc.cafeteria.model.Producto;
import cl.duoc.cafeteria.service.ProductoService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.net.URI;
import java.util.List;

// Endpoints REST del CRUD de productos: /api/productos
@RestController
@RequestMapping("/api/productos")
public class ProductoController {
    private final ProductoService service;

    public ProductoController(ProductoService service) { this.service = service; }

    @GetMapping
    public List<Producto> list() { return service.list(); }

    @GetMapping("/{id}")
    public Producto find(@PathVariable Long id) { return service.find(id); }

    @PostMapping
    public ResponseEntity<Producto> create(@Valid @RequestBody ProductoRequest input) {
        Producto producto = service.create(input);
        return ResponseEntity.created(URI.create("/api/productos/" + producto.getId()))
            .body(producto);
    }

    @PutMapping("/{id}")
    public Producto update(@PathVariable Long id,
                           @Valid @RequestBody ProductoRequest input) {
        return service.update(id, input);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        service.delete(id);
        return ResponseEntity.noContent().build();
    }
}
