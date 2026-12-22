package pe.tecsup.pedidos.dto;

public record LoginResponse(String token, String tipo, String username, String rol, long expiraEnSegundos) {
}
