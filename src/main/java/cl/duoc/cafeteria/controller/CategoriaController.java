package cl.duoc.cafeteria.controller;

import cl.duoc.cafeteria.dto.CategoriaRequest;
import cl.duoc.cafeteria.model.Categoria;
import cl.duoc.cafeteria.service.CategoriaService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.net.URI;
import java.util.List;

// Endpoints REST del CRUD de categorías: /api/categorias
@RestController
@RequestMapping("/api/categorias")
public class CategoriaController {
    private final CategoriaService service;

    public CategoriaController(CategoriaService service) { this.service = service; }

    @GetMapping
    public List<Categoria> list() { return service.list(); }

    @GetMapping("/{id}")
    public Categoria find(@PathVariable Long id) { return service.find(id); }

    @PostMapping
    public ResponseEntity<Categoria> create(@Valid @RequestBody CategoriaRequest input) {
        Categoria categoria = service.create(input);
        return ResponseEntity.created(URI.create("/api/categorias/" + categoria.getId()))
            .body(categoria);
    }

    @PutMapping("/{id}")
    public Categoria update(@PathVariable Long id,
                            @Valid @RequestBody CategoriaRequest input) {
        return service.update(id, input);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        service.delete(id);
        return ResponseEntity.noContent().build();
    }
}
