package cl.duoc.cafeteria.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

// Lo que el administrador envía para crear o editar un usuario.
// Al editar, la clave puede venir vacía: en ese caso se mantiene la anterior.
public record UsuarioRequest(
    @NotBlank(message = "El nombre es obligatorio") String nombre,
    String apellidos,
    @NotBlank(message = "El correo es obligatorio")
    @Email(message = "Ingresa un correo válido") String correo,
    String clave,
    @NotBlank(message = "El rol es obligatorio") String rol,
    String calle,
    String region,
    String comuna
) {}
