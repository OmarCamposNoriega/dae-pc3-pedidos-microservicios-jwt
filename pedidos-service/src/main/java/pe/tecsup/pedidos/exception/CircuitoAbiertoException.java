package pe.tecsup.pedidos.exception;

import org.springframework.http.HttpStatus;

public class CircuitoAbiertoException extends ApiException {

    public CircuitoAbiertoException() {
        super(HttpStatus.SERVICE_UNAVAILABLE, "CIRCUITO_ABIERTO", "Circuit Breaker abierto: no se llamó al catálogo. El pedido no fue registrado");
    }
}
