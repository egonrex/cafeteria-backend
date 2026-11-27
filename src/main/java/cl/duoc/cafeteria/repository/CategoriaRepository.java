package cl.duoc.cafeteria.repository;

import cl.duoc.cafeteria.model.Categoria;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CategoriaRepository extends JpaRepository<Categoria, Long> {}
