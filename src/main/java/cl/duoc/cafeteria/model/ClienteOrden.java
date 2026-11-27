package cl.duoc.cafeteria.model;

import jakarta.persistence.Embeddable;

// Datos del cliente que se guardan dentro de la orden (columnas de la tabla ORDEN)
@Embeddable
public class ClienteOrden {
    private String nombre;
    private String apellidos;
    private String correo;

    public ClienteOrden() {}

    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }
    public String getApellidos() { return apellidos; }
    public void setApellidos(String apellidos) { this.apellidos = apellidos; }
    public String getCorreo() { return correo; }
    public void setCorreo(String correo) { this.correo = correo; }
}
