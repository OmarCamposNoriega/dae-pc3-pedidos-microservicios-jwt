package pe.tecsup.pedidos;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.security.servlet.UserDetailsServiceAutoConfiguration;

/** Se excluye el usuario por defecto de Spring Security: los usuarios los maneja UsuarioService. */
@SpringBootApplication(exclude = UserDetailsServiceAutoConfiguration.class)
public class PedidosServiceApplication {

    public static void main(String[] args) {
        SpringApplication.run(PedidosServiceApplication.class, args);
    }
}
