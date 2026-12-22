package pe.tecsup.pedidos.exception;

import org.springframework.http.HttpStatus;

public class CatalogoNoDisponibleException extends ApiException {

    public CatalogoNoDisponibleException() {
        super(HttpStatus.SERVICE_UNAVAILABLE, "CATALOGO_NO_DISPONIBLE", "El catálogo no responde. El pedido no fue registrado");
    }
}
