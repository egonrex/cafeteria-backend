package cl.duoc.cafeteria.repository;

import cl.duoc.cafeteria.model.Producto;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ProductoRepository extends JpaRepository<Producto, Long> {
    // Spring crea la consulta a partir del nombre del método
    boolean existsByCategoriaId(Long categoriaId);
}
