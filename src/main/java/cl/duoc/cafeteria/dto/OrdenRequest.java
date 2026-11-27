package cl.duoc.cafeteria.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import java.util.List;

// Lo que React envía al pagar. Solo manda id y cantidad de cada producto:
// el precio lo calcula el backend con los datos de la base de datos.
public record OrdenRequest(
    @NotNull(message = "Faltan los datos del cliente") @Valid Cliente cliente,
    @NotNull(message = "Faltan los datos de entrega") Direccion direccion,
    @NotEmpty(message = "El carrito está vacío") @Valid List<Item> items,
    // Pago simulado: true = aprobado, false = rechazado
    boolean pagoAprobado
) {
    public record Cliente(
        @NotBlank(message = "El nombre es obligatorio") String nombre,
        @NotBlank(message = "Los apellidos son obligatorios") String apellidos,
        @NotBlank(message = "El correo es obligatorio")
        @Email(message = "Ingresa un correo válido") String correo
    ) {}

    public record Direccion(
        String entrega, String calle, String departamento,
        String region, String comuna, String indicaciones
    ) {}

    public record Item(
        @NotNull(message = "Falta el producto") Long id,
        @NotNull @Min(value = 1, message = "La cantidad debe ser al menos 1") Integer cantidad
    ) {}
}
