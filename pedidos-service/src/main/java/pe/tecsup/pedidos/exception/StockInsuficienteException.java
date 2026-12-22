package pe.tecsup.pedidos.exception;

import org.springframework.http.HttpStatus;

public class StockInsuficienteException extends ApiException {

    public StockInsuficienteException(String nombre, int stock, int cantidad) {
        super(HttpStatus.CONFLICT, "STOCK_INSUFICIENTE", "Stock insuficiente de " + nombre + ": disponible " + stock + ", solicitado " + cantidad);
    }
}
