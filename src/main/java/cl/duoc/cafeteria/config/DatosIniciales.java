package cl.duoc.cafeteria.config;

import cl.duoc.cafeteria.model.Categoria;
import cl.duoc.cafeteria.model.Producto;
import cl.duoc.cafeteria.repository.CategoriaRepository;
import cl.duoc.cafeteria.repository.ProductoRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

// Al iniciar la API, si la base de datos está vacía, carga las categorías
// y los productos de la tienda (los mismos que antes estaban en datos.js).
@Component
public class DatosIniciales implements CommandLineRunner {
    private final CategoriaRepository categorias;
    private final ProductoRepository productos;

    public DatosIniciales(CategoriaRepository categorias, ProductoRepository productos) {
        this.categorias = categorias;
        this.productos = productos;
    }

    @Override
    public void run(String... args) {
        if (categorias.count() > 0) return;

        Long calientes = categoria("Cafés calientes", "☕", "Espressos, lattes y cafés de filtro.");
        Long frias = categoria("Bebidas frías", "🧋", "Frappés, cold brew y bebidas heladas.");
        Long pasteleria = categoria("Pastelería", "🍰", "Tortas, kuchenes y galletas caseras.");
        Long salados = categoria("Salados", "🥪", "Sándwiches y empanadas para acompañar.");

        producto("Espresso", calientes, "☕", 2200, 50, 0, true, "Shot intenso de café de especialidad tostado en casa.");
        producto("Café latte", calientes, "🥛", 3200, 40, 2700, true, "Espresso doble con leche vaporizada y suave espuma.");
        producto("Cappuccino", calientes, "☕", 3300, 4, 0, false, "Espresso, leche y mucha espuma con canela.");
        producto("Mocaccino", calientes, "🍫", 3600, 25, 0, false, "Café con chocolate amargo y crema.");
        producto("Frappé de vainilla", frias, "🧋", 3900, 30, 3300, true, "Café helado batido con helado de vainilla.");
        producto("Cold brew", frias, "🧊", 3500, 3, 0, false, "Café infusionado en frío durante 18 horas.");
        producto("Torta de chocolate", pasteleria, "🍰", 3500, 12, 0, true, "Porción de torta húmeda de chocolate amargo.");
        producto("Kuchen de frambuesa", pasteleria, "🥧", 3000, 10, 2500, false, "Kuchen sureño con frambuesas frescas.");
        producto("Sándwich de pollo", salados, "🥪", 4500, 15, 0, false, "Pan ciabatta con pollo, palta y tomate.");
        producto("Empanada de queso", salados, "🥟", 2000, 2, 1600, false, "Empanada horneada rellena de queso derretido.");
    }

    // Guarda una categoría y devuelve el id que le asignó la base de datos
    private Long categoria(String nombre, String emoji, String descripcion) {
        Categoria categoria = new Categoria();
        categoria.setNombre(nombre);
        categoria.setEmoji(emoji);
        categoria.setDescripcion(descripcion);
        return categorias.save(categoria).getId();
    }

    // precioOferta = 0 significa que el producto no está en oferta
    private void producto(String nombre, Long categoriaId, String emoji, int precio,
                          int stock, int precioOferta, boolean destacado, String descripcion) {
        Producto producto = new Producto();
        producto.setNombre(nombre);
        producto.setCategoriaId(categoriaId);
        producto.setEmoji(emoji);
        producto.setPrecio(precio);
        producto.setStock(stock);
        producto.setOferta(precioOferta > 0);
        producto.setPrecioOferta(precioOferta);
        producto.setDestacado(destacado);
        producto.setDescripcion(descripcion);
        productos.save(producto);
    }
}
