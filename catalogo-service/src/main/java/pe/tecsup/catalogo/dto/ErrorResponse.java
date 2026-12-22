package pe.tecsup.catalogo.dto;

import java.time.LocalDateTime;

public record ErrorResponse(LocalDateTime timestamp, int status, String codigo, String mensaje, String ruta) {
}
