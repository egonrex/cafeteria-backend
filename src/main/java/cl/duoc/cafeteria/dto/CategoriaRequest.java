package cl.duoc.cafeteria.dto;

import jakarta.validation.constraints.NotBlank;

// Datos que React envía para crear o editar una categoría
public record CategoriaRequest(
    @NotBlank(message = "El nombre de la categoría es obligatorio") String nombre,
    String emoji,
    String descripcion
) {}
