package pe.tecsup.pedidos.config;

import io.github.resilience4j.circuitbreaker.CircuitBreakerRegistry;
import jakarta.annotation.PostConstruct;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.annotation.Configuration;

/** Escribe en el log cada cambio de estado del circuito (CLOSED, OPEN, HALF_OPEN). */
@Configuration
public class CircuitBreakerLogConfig {

    private static final Logger log = LoggerFactory.getLogger(CircuitBreakerLogConfig.class);

    private final CircuitBreakerRegistry registry;

    public CircuitBreakerLogConfig(CircuitBreakerRegistry registry) {
        this.registry = registry;
    }

    @PostConstruct
    public void registrarEventos() {
        registry.circuitBreaker("catalogo").getEventPublisher().onStateTransition(evento ->
                log.warn("Circuit Breaker '{}': {}", evento.getCircuitBreakerName(), evento.getStateTransition()));
    }
}
