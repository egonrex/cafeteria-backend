package cl.duoc.cafeteria.dto;

import jakarta.validation.constraints.NotBlank;

// Lo que React envía al iniciar sesión
public record LoginRequest(
    @NotBlank(message = "Ingresa tu correo") String correo,
    @NotBlank(message = "Ingresa tu contraseña") String clave
) {}
