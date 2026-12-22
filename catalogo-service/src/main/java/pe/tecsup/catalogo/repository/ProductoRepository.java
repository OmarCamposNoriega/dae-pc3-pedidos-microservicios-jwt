package pe.tecsup.catalogo.repository;

import org.springframework.stereotype.Repository;
import pe.tecsup.catalogo.model.Producto;

import java.math.BigDecimal;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

/** Almacenamiento en memoria, permitido por el enunciado. */
@Repository
public class ProductoRepository {

    private final Map<Long, Producto> productos = new ConcurrentHashMap<>();

    public ProductoRepository() {
        guardar(new Producto(1L, "Laptop Lenovo", new BigDecimal("2500.00"), 5));
        guardar(new Producto(2L, "Mouse Logitech", new BigDecimal("80.00"), 10));
        guardar(new Producto(3L, "Teclado mecánico", new BigDecimal("180.00"), 0));
    }

    public List<Producto> listar() {
        return productos.values().stream().sorted(Comparator.comparing(Producto::id)).toList();
    }

    public Optional<Producto> buscarPorId(Long id) {
        return Optional.ofNullable(productos.get(id));
    }

    private void guardar(Producto producto) {
        productos.put(producto.id(), producto);
    }
}
