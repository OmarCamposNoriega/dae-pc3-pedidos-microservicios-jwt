package pe.tecsup.pedidos.exception;

import org.springframework.http.HttpStatus;

public class PedidoNoEncontradoException extends ApiException {

    public PedidoNoEncontradoException(Long id) {
        super(HttpStatus.NOT_FOUND, "PEDIDO_NO_ENCONTRADO", "No existe un pedido con id " + id);
    }
}
