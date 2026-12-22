package pe.tecsup.pedidos.model;

public record Usuario(String username, String passwordHash, Rol rol) {
}
