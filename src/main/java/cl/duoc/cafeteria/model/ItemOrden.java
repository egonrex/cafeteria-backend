package cl.duoc.cafeteria.model;

import jakarta.persistence.Embeddable;

// Un producto comprado: se copia nombre y precio para que la boleta
// no cambie si después se edita el producto
@Embeddable
public class ItemOrden {
    // id del producto (se llama id para que React lo use igual que antes)
    private Long id;
    private String nombre;
    private String emoji;
    private Integer precio;
    private Integer cantidad;

    public ItemOrden() {}

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }
    public String getEmoji() { return emoji; }
    public void setEmoji(String emoji) { this.emoji = emoji; }
    public Integer getPrecio() { return precio; }
    public void setPrecio(Integer precio) { this.precio = precio; }
    public Integer getCantidad() { return cantidad; }
    public void setCantidad(Integer cantidad) { this.cantidad = cantidad; }
}
