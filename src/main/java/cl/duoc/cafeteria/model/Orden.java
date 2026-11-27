package cl.duoc.cafeteria.model;

import jakarta.persistence.*;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

// Tabla ORDEN: cada compra de la tienda (con su boleta)
@Entity
public class Orden {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String codigo;
    private Instant fecha;
    // "pagada", "rechazada" o "enviada"
    private String estado;
    private Integer total;
    // Correo de la cuenta que hizo la compra (viene del token JWT)
    private String usuarioCorreo;

    @Embedded
    private ClienteOrden cliente;

    @Embedded
    private DireccionOrden direccion;

    // Los productos comprados van en una tabla aparte (ORDEN_ITEMS)
    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(name = "orden_items", joinColumns = @JoinColumn(name = "orden_id"))
    private List<ItemOrden> items = new ArrayList<>();

    public Orden() {}

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getCodigo() { return codigo; }
    public void setCodigo(String codigo) { this.codigo = codigo; }
    public Instant getFecha() { return fecha; }
    public void setFecha(Instant fecha) { this.fecha = fecha; }
    public String getEstado() { return estado; }
    public void setEstado(String estado) { this.estado = estado; }
    public Integer getTotal() { return total; }
    public void setTotal(Integer total) { this.total = total; }
    public String getUsuarioCorreo() { return usuarioCorreo; }
    public void setUsuarioCorreo(String usuarioCorreo) { this.usuarioCorreo = usuarioCorreo; }
    public ClienteOrden getCliente() { return cliente; }
    public void setCliente(ClienteOrden cliente) { this.cliente = cliente; }
    public DireccionOrden getDireccion() { return direccion; }
    public void setDireccion(DireccionOrden direccion) { this.direccion = direccion; }
    public List<ItemOrden> getItems() { return items; }
    public void setItems(List<ItemOrden> items) { this.items = items; }
}
