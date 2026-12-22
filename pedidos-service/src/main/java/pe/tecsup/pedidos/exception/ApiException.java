package pe.tecsup.pedidos.exception;

import org.springframework.http.HttpStatus;

/** Base de los rechazos de negocio: cada uno conoce su estado HTTP y su código. */
public abstract class ApiException extends RuntimeException {

    private final HttpStatus status;
    private final String codigo;

    protected ApiException(HttpStatus status, String codigo, String mensaje) {
        super(mensaje);
        this.status = status;
        this.codigo = codigo;
    }

    public HttpStatus getStatus() {
        return status;
    }

    public String getCodigo() {
        return codigo;
    }
}
