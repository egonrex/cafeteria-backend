package cl.duoc.cafeteria.service;

import cl.duoc.cafeteria.dto.ProductoRequest;
import cl.duoc.cafeteria.model.Producto;
import cl.duoc.cafeteria.repository.CategoriaRepository;
import cl.duoc.cafeteria.repository.ProductoRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import java.util.List;

// Lógica de negocio de los productos (CRUD)
@Service
public class ProductoService {
    private final ProductoRepository repository;
    private final CategoriaRepository categorias;

    public ProductoService(ProductoRepository repository, CategoriaRepository categorias) {
        this.repository = repository;
        this.categorias = categorias;
    }

    public List<Producto> list() { return repository.findAll(); }

    public Producto find(Long id) {
        return repository.findById(id).orElseThrow(() ->
            new ResponseStatusException(HttpStatus.NOT_FOUND,
                "Producto no encontrado"));
    }

    public Producto create(ProductoRequest input) {
        Producto producto = new Producto();
        copiarDatos(input, producto);
        return repository.save(producto);
    }

    public Producto update(Long id, ProductoRequest input) {
        Producto producto = find(id);
        copiarDatos(input, producto);
        return repository.save(producto);
    }

    public void delete(Long id) {
        Producto producto = find(id);
        repository.delete(producto);
    }

    // Revisa las reglas de negocio y pasa los datos del request al producto
    private void copiarDatos(ProductoRequest input, Producto producto) {
        if (!categorias.existsById(input.categoriaId())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                "La categoría no existe");
        }
        int precioOferta = input.precioOferta() == null ? 0 : input.precioOferta();
        if (input.oferta() && (precioOferta <= 0 || precioOferta >= input.precio())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                "El precio de oferta debe ser menor al precio normal");
        }
        producto.setNombre(input.nombre().trim());
        producto.setDescripcion(input.descripcion() == null ? "" : input.descripcion().trim());
        producto.setEmoji(input.emoji() == null || input.emoji().isBlank() ? "☕" : input.emoji());
        producto.setPrecio(input.precio());
        producto.setOferta(input.oferta());
        producto.setPrecioOferta(input.oferta() ? precioOferta : 0);
        producto.setDestacado(input.destacado());
        producto.setStock(input.stock());
        producto.setCategoriaId(input.categoriaId());
    }
}
