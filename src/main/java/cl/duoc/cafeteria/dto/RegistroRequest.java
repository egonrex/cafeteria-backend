package cl.duoc.cafeteria.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

// Lo que React envía cuando un cliente crea su cuenta
public record RegistroRequest(
    @NotBlank(message = "El nombre es obligatorio") String nombre,
    @NotBlank(message = "Los apellidos son obligatorios") String apellidos,
    @NotBlank(message = "El correo es obligatorio")
    @Email(message = "Ingresa un correo válido") String correo,
    @NotNull(message = "La contraseña es obligatoria")
    @Size(min = 6, message = "La contraseña debe tener al menos 6 caracteres") String clave,
    @NotBlank(message = "La dirección es obligatoria") String calle,
    String region,
    String comuna
) {}
