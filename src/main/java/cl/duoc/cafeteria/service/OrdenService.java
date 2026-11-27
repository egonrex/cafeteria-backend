package cl.duoc.cafeteria.service;

import cl.duoc.cafeteria.dto.OrdenRequest;
import cl.duoc.cafeteria.model.ClienteOrden;
import cl.duoc.cafeteria.model.DireccionOrden;
import cl.duoc.cafeteria.model.ItemOrden;
import cl.duoc.cafeteria.model.Orden;
import cl.duoc.cafeteria.model.Producto;
import cl.duoc.cafeteria.repository.OrdenRepository;
import cl.duoc.cafeteria.repository.ProductoRepository;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import java.time.Instant;
import java.util.List;
import java.util.Set;

// Lógica de negocio de las órdenes (CRUD + compra)
@Service
public class OrdenService {
    private static final Set<String> ESTADOS = Set.of("pagada", "rechazada", "enviada");

    private final OrdenRepository repository;
    private final ProductoRepository productos;

    public OrdenService(OrdenRepository repository, ProductoRepository productos) {
        this.repository = repository;
        this.productos = productos;
    }

    // Todas las órdenes, las más nuevas primero (solo admin)
    public List<Orden> list() {
        return repository.findAll(Sort.by(Sort.Direction.DESC, "fecha"));
    }

    public Orden find(Long id) {
        return repository.findById(id).orElseThrow(() ->
            new ResponseStatusException(HttpStatus.NOT_FOUND, "Orden no encontrada"));
    }

    // Crear la orden al pagar. @Transactional: si algo falla, no se guarda nada
    // (ni la orden ni el descuento de stock).
    @Transactional
    public Orden create(OrdenRequest input, String correoUsuario) {
        Orden orden = new Orden();
        orden.setFecha(Instant.now());
        orden.setUsuarioCorreo(correoUsuario);
        orden.setEstado(input.pagoAprobado() ? "pagada" : "rechazada");
        orden.setCliente(copiarCliente(input.cliente()));
        orden.setDireccion(copiarDireccion(input.direccion()));

        int total = 0;
        for (OrdenRequest.Item pedido : input.items()) {
            Producto producto = productos.findById(pedido.id()).orElseThrow(() ->
                new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "El producto " + pedido.id() + " no existe"));

            // Regla de negocio: no se puede comprar más de lo que hay en stock
            if (producto.getStock() < pedido.cantidad()) {
                throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "No hay stock suficiente de " + producto.getNombre());
            }

            // El precio lo pone el backend (no se confía en el precio que manda el navegador)
            int precio = precioFinal(producto);
            ItemOrden item = new ItemOrden();
            item.setId(producto.getId());
            item.setNombre(producto.getNombre());
            item.setEmoji(producto.getEmoji());
            item.setPrecio(precio);
            item.setCantidad(pedido.cantidad());
            orden.getItems().add(item);
            total += precio * pedido.cantidad();

            // Solo si el pago fue aprobado se descuenta el stock
            if (input.pagoAprobado()) {
                producto.setStock(producto.getStock() - pedido.cantidad());
                productos.save(producto);
            }
        }
        orden.setTotal(total);

        // Primero se guarda para obtener el id y con él se arma el código ORD-00001
        Orden guardada = repository.save(orden);
        guardada.setCodigo(String.format("ORD-%05d", guardada.getId()));
        return repository.save(guardada);
    }

    // El admin cambia el estado (por ejemplo, de "pagada" a "enviada")
    public Orden updateEstado(Long id, String estado) {
        if (!ESTADOS.contains(estado)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                "Estado inválido: usa pagada, rechazada o enviada");
        }
        Orden orden = find(id);
        orden.setEstado(estado);
        return repository.save(orden);
    }

    public void delete(Long id) {
        repository.delete(find(id));
    }

    // Si el producto está en oferta se cobra el precio de oferta
    private int precioFinal(Producto p) {
        if (p.isOferta() && p.getPrecioOferta() != null && p.getPrecioOferta() > 0) {
            return p.getPrecioOferta();
        }
        return p.getPrecio();
    }

    private ClienteOrden copiarCliente(OrdenRequest.Cliente c) {
        ClienteOrden cliente = new ClienteOrden();
        cliente.setNombre(c.nombre());
        cliente.setApellidos(c.apellidos());
        cliente.setCorreo(c.correo());
        return cliente;
    }

    private DireccionOrden copiarDireccion(OrdenRequest.Direccion d) {
        DireccionOrden direccion = new DireccionOrden();
        direccion.setEntrega(d.entrega());
        direccion.setCalle(d.calle());
        direccion.setDepartamento(d.departamento());
        direccion.setRegion(d.region());
        direccion.setComuna(d.comuna());
        direccion.setIndicaciones(d.indicaciones());
        return direccion;
    }
}
