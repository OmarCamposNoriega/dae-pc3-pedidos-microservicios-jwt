package pe.tecsup.catalogo.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import pe.tecsup.catalogo.dto.DisponibilidadResponse;
import pe.tecsup.catalogo.exception.DatosInvalidosException;
import pe.tecsup.catalogo.exception.ProductoNoEncontradoException;
import pe.tecsup.catalogo.model.Producto;
import pe.tecsup.catalogo.repository.ProductoRepository;

import java.util.List;

@Service
public class ProductoService {

    private final ProductoRepository repository;
    private final long retardoMs;

    public ProductoService(ProductoRepository repository, @Value("${catalogo.retardo-ms}") long retardoMs) {
        this.repository = repository;
        this.retardoMs = retardoMs;
    }

    public List<Producto> listar() {
        return repository.listar();
    }

    public Producto obtener(Long id) {
        return repository.buscarPorId(id).orElseThrow(() -> new ProductoNoEncontradoException(id));
    }

    public DisponibilidadResponse consultarDisponibilidad(Long id, int cantidad) {
        if (cantidad < 1) {
            throw new DatosInvalidosException("La cantidad debe ser mayor o igual a 1");
        }
        simularLentitud();
        Producto producto = obtener(id);
        return new DisponibilidadResponse(producto.id(), producto.nombre(), producto.precio(),
                producto.stock(), cantidad, producto.stock() >= cantidad);
    }

    /** Solo para demostrar el timeout de pedidos-service. Con CATALOGO_RETARDO_MS=0 no hace nada. */
    private void simularLentitud() {
        if (retardoMs <= 0) {
            return;
        }
        try {
            Thread.sleep(retardoMs);
        } catch (InterruptedException ex) {
            Thread.currentThread().interrupt();
        }
    }
}
