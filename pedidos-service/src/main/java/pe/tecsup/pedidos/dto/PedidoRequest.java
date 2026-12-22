package pe.tecsup.pedidos.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record PedidoRequest(
        @NotBlank(message = "cliente es obligatorio") String cliente,
        @NotNull(message = "productoId es obligatorio") Long productoId,
        @NotNull(message = "cantidad es obligatoria")
        @Min(value = 1, message = "cantidad debe ser mayor o igual a 1") Integer cantidad) {
}
