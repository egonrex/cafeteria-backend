package cl.duoc.cafeteria.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.PositiveOrZero;

// Datos que React envía para crear o editar un producto.
// Las anotaciones validan los datos antes de llegar al servicio.
public record ProductoRequest(
    @NotBlank(message = "El nombre es obligatorio") String nombre,
    String descripcion,
    String emoji,
    @NotNull(message = "El precio es obligatorio")
    @Positive(message = "El precio debe ser mayor a 0") Integer precio,
    @PositiveOrZero(message = "El precio de oferta no puede ser negativo") Integer precioOferta,
    boolean oferta,
    boolean destacado,
    @NotNull(message = "El stock es obligatorio")
    @PositiveOrZero(message = "El stock no puede ser negativo") Integer stock,
    @NotNull(message = "La categoría es obligatoria") Long categoriaId
) {}
