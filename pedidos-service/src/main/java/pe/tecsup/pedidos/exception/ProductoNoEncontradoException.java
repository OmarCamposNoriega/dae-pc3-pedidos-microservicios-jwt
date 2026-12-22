package pe.tecsup.pedidos.exception;

import org.springframework.http.HttpStatus;

public class ProductoNoEncontradoException extends ApiException {

    public ProductoNoEncontradoException(Long id) {
        super(HttpStatus.NOT_FOUND, "PRODUCTO_NO_ENCONTRADO", "No existe un producto con id " + id);
    }
}
