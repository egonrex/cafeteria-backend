package cl.duoc.cafeteria.dto;

import jakarta.validation.constraints.NotBlank;

// Lo que el administrador envía para cambiar el estado de una orden
public record EstadoRequest(
    @NotBlank(message = "El estado es obligatorio") String estado
) {}
