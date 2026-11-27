package cl.duoc.cafeteria.model;

import jakarta.persistence.Embeddable;

// Datos de entrega que se guardan dentro de la orden (columnas de la tabla ORDEN)
@Embeddable
public class DireccionOrden {
    // "despacho" o "retiro"
    private String entrega;
    private String calle;
    private String departamento;
    private String region;
    private String comuna;
    private String indicaciones;

    public DireccionOrden() {}

    public String getEntrega() { return entrega; }
    public void setEntrega(String entrega) { this.entrega = entrega; }
    public String getCalle() { return calle; }
    public void setCalle(String calle) { this.calle = calle; }
    public String getDepartamento() { return departamento; }
    public void setDepartamento(String departamento) { this.departamento = departamento; }
    public String getRegion() { return region; }
    public void setRegion(String region) { this.region = region; }
    public String getComuna() { return comuna; }
    public void setComuna(String comuna) { this.comuna = comuna; }
    public String getIndicaciones() { return indicaciones; }
    public void setIndicaciones(String indicaciones) { this.indicaciones = indicaciones; }
}
