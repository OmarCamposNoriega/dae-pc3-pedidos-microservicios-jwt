package pe.tecsup.pedidos.client;

import io.github.resilience4j.circuitbreaker.CallNotPermittedException;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import pe.tecsup.pedidos.dto.DisponibilidadProducto;
import pe.tecsup.pedidos.exception.CatalogoNoDisponibleException;
import pe.tecsup.pedidos.exception.CircuitoAbiertoException;
import pe.tecsup.pedidos.exception.ProductoNoEncontradoException;

/**
 * Única puerta de salida hacia catalogo-service.
 * Es un componente aparte porque @CircuitBreaker no actúa en llamadas dentro de la misma clase.
 */
@Component
public class CatalogoClient {

    private static final Logger log = LoggerFactory.getLogger(CatalogoClient.class);

    private final RestClient restClient;

    public CatalogoClient(RestClient catalogoRestClient) {
        this.restClient = catalogoRestClient;
    }

    @CircuitBreaker(name = "catalogo", fallbackMethod = "catalogoFallback")
    public DisponibilidadProducto consultarDisponibilidad(Long productoId, int cantidad) {
        log.debug("Llamando al catálogo: producto={} cantidad={}", productoId, cantidad);
        DisponibilidadProducto respuesta = restClient.get()
                .uri("/productos/{id}/disponibilidad?cantidad={cantidad}", productoId, cantidad)
                .retrieve()
                .onStatus(status -> status.value() == 404, (request, response) -> {
                    throw new ProductoNoEncontradoException(productoId);
                })
                .body(DisponibilidadProducto.class);
        if (respuesta == null) {
            throw new IllegalStateException("El catálogo devolvió una respuesta vacía");
        }
        return respuesta;
    }

    /*
     * Resilience4j elige el fallback con la excepción más específica.
     * Ninguno inventa precio ni stock: todos terminan en error y el pedido no se registra.
     */

    /** Un 404 es una respuesta válida del catálogo, no una caída: se devuelve tal cual. */
    private DisponibilidadProducto catalogoFallback(Long productoId, int cantidad, ProductoNoEncontradoException ex) {
        throw ex;
    }

    /** El circuito está abierto: ni siquiera se intentó la llamada. */
    private DisponibilidadProducto catalogoFallback(Long productoId, int cantidad, CallNotPermittedException ex) {
        log.warn("Fallback: circuito abierto, llamada bloqueada");
        throw new CircuitoAbiertoException();
    }

    /** Conexión rechazada, timeout o error 5xx del catálogo. */
    private DisponibilidadProducto catalogoFallback(Long productoId, int cantidad, Throwable ex) {
        log.warn("Fallback: el catálogo falló ({})", ex.getMessage());
        throw new CatalogoNoDisponibleException();
    }
}
