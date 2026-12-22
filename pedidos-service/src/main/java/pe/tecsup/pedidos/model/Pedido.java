package pe.tecsup.pedidos.model;

import java.math.BigDecimal;

public record Pedido(Long id, String cliente, Long productoId, Integer cantidad, BigDecimal total,
                     EstadoPedido estado) {
}
