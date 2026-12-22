package pe.tecsup.pedidos.dto;

import java.math.BigDecimal;

/** Respuesta de catalogo-service. Es una copia propia: los servicios no comparten clases. */
public record DisponibilidadProducto(Long productoId, String nombre, BigDecimal precio, Integer stock,
                                     Integer cantidadSolicitada, boolean disponible) {
}
