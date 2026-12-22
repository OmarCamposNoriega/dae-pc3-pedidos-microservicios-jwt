package pe.tecsup.catalogo.dto;

import java.math.BigDecimal;

/** Incluye el precio para que pedidos-service resuelva todo en una sola llamada. */
public record DisponibilidadResponse(
        Long productoId,
        String nombre,
        BigDecimal precio,
        Integer stock,
        Integer cantidadSolicitada,
        boolean disponible) {
}
