package pe.tecsup.pedidos.dto;

import java.time.LocalDateTime;

public record ErrorResponse(LocalDateTime timestamp, int status, String codigo, String mensaje, String ruta) {

    public static ErrorResponse of(int status, String codigo, String mensaje, String ruta) {
        return new ErrorResponse(LocalDateTime.now(), status, codigo, mensaje, ruta);
    }
}
