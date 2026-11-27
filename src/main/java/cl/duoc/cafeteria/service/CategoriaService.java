package cl.duoc.cafeteria.service;

import cl.duoc.cafeteria.dto.CategoriaRequest;
import cl.duoc.cafeteria.model.Categoria;
import cl.duoc.cafeteria.repository.CategoriaRepository;
import cl.duoc.cafeteria.repository.ProductoRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import java.util.List;

// Lógica de negocio de las categorías (CRUD)
@Service
public class CategoriaService {
    private final CategoriaRepository repository;
    private final ProductoRepository productos;

    public CategoriaService(CategoriaRepository repository, ProductoRepository productos) {
        this.repository = repository;
        this.productos = productos;
    }

    public List<Categoria> list() { return repository.findAll(); }

    public Categoria find(Long id) {
        return repository.findById(id).orElseThrow(() ->
            new ResponseStatusException(HttpStatus.NOT_FOUND,
                "Categoría no encontrada"));
    }

    public Categoria create(CategoriaRequest input) {
        Categoria categoria = new Categoria();
        copiarDatos(input, categoria);
        return repository.save(categoria);
    }

    public Categoria update(Long id, CategoriaRequest input) {
        Categoria categoria = find(id);
        copiarDatos(input, categoria);
        return repository.save(categoria);
    }

    public void delete(Long id) {
        Categoria categoria = find(id);
        // Regla de negocio: no se borra una categoría que todavía tiene productos
        if (productos.existsByCategoriaId(id)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                "No se puede eliminar: la categoría tiene productos");
        }
        repository.delete(categoria);
    }

    private void copiarDatos(CategoriaRequest input, Categoria categoria) {
        categoria.setNombre(input.nombre().trim());
        categoria.setEmoji(input.emoji() == null || input.emoji().isBlank() ? "☕" : input.emoji());
        categoria.setDescripcion(input.descripcion() == null ? "" : input.descripcion().trim());
    }
}
