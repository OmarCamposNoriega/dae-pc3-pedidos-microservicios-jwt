package pe.tecsup.pedidos.service;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import pe.tecsup.pedidos.exception.CredencialesInvalidasException;
import pe.tecsup.pedidos.model.Rol;
import pe.tecsup.pedidos.model.Usuario;

import java.util.Map;

/** Usuarios de prueba en memoria. Las contraseñas se guardan con BCrypt. */
@Service
public class UsuarioService {

    private final PasswordEncoder encoder;
    private final Map<String, Usuario> usuarios;

    public UsuarioService(PasswordEncoder encoder) {
        this.encoder = encoder;
        this.usuarios = Map.of(
                "admin", new Usuario("admin", encoder.encode("admin123"), Rol.ADMIN),
                "cliente1", new Usuario("cliente1", encoder.encode("cliente123"), Rol.CLIENTE),
                "cliente2", new Usuario("cliente2", encoder.encode("cliente123"), Rol.CLIENTE));
    }

    public Usuario autenticar(String username, String password) {
        Usuario usuario = usuarios.get(username);
        if (usuario == null || !encoder.matches(password, usuario.passwordHash())) {
            throw new CredencialesInvalidasException();
        }
        return usuario;
    }
}
