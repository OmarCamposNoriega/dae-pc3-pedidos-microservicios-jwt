package pe.tecsup.pedidos;

import com.sun.net.httpserver.HttpServer;
import io.github.resilience4j.circuitbreaker.CircuitBreaker;
import io.github.resilience4j.circuitbreaker.CircuitBreakerRegistry;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import pe.tecsup.pedidos.client.CatalogoClient;
import pe.tecsup.pedidos.exception.CatalogoNoDisponibleException;
import pe.tecsup.pedidos.exception.CircuitoAbiertoException;
import pe.tecsup.pedidos.exception.ProductoNoEncontradoException;

import java.io.IOException;
import java.net.InetSocketAddress;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

/** Circuit Breaker, timeout y fallback contra un servidor HTTP real que responde lo que pide cada prueba. */
@SpringBootTest(properties = "catalogo.read-timeout-ms=300")
@ActiveProfiles("test")
class CatalogoClientTest {

    private static final AtomicInteger llamadas = new AtomicInteger();
    private static volatile int estado = 200;
    private static volatile long retardoMs = 0;
    private static HttpServer servidor;

    @Autowired
    private CatalogoClient client;
    @Autowired
    private CircuitBreakerRegistry registry;

    @DynamicPropertySource
    static void propiedades(DynamicPropertyRegistry registro) throws IOException {
        servidor = HttpServer.create(new InetSocketAddress("localhost", 0), 0);
        servidor.setExecutor(Executors.newCachedThreadPool());
        servidor.createContext("/", intercambio -> {
            llamadas.incrementAndGet();
            try {
                Thread.sleep(retardoMs);
            } catch (InterruptedException ex) {
                Thread.currentThread().interrupt();
            }
            intercambio.sendResponseHeaders(estado, -1);
            intercambio.close();
        });
        servidor.start();
        registro.add("catalogo.url", () -> "http://localhost:" + servidor.getAddress().getPort());
    }

    @AfterAll
    static void apagar() {
        servidor.stop(0);
    }

    @BeforeEach
    void reiniciar() {
        registry.circuitBreaker("catalogo").reset();
        llamadas.set(0);
        retardoMs = 0;
    }

    @Test
    void tresFallosAbrenElCircuitoYSeDejaDeLlamar() {
        estado = 500;
        for (int i = 0; i < 3; i++) {
            assertThrows(CatalogoNoDisponibleException.class, () -> client.consultarDisponibilidad(1L, 1));
        }
        assertEquals(CircuitBreaker.State.OPEN, registry.circuitBreaker("catalogo").getState());
        assertThrows(CircuitoAbiertoException.class, () -> client.consultarDisponibilidad(1L, 1));
        assertEquals(3, llamadas.get());
    }

    @Test
    void productoInexistenteNoAbreElCircuito() {
        estado = 404;
        for (int i = 0; i < 6; i++) {
            assertThrows(ProductoNoEncontradoException.class, () -> client.consultarDisponibilidad(99L, 1));
        }
        assertEquals(CircuitBreaker.State.CLOSED, registry.circuitBreaker("catalogo").getState());
    }

    @Test
    void respuestaLentaSeCortaPorTimeout() {
        estado = 200;
        retardoMs = 1500;
        long inicio = System.nanoTime();
        assertThrows(CatalogoNoDisponibleException.class, () -> client.consultarDisponibilidad(1L, 1));
        long ms = (System.nanoTime() - inicio) / 1_000_000;
        assertEquals(true, ms < 1400, "Tardó " + ms + " ms");
    }
}
