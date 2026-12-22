package pe.tecsup.pedidos.config;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.core.env.Environment;
import org.springframework.stereotype.Component;

/** Muestra al arrancar con qué configuración quedó el servicio. Nunca imprime la clave JWT. */
@Component
public class ResumenConfiguracion implements ApplicationRunner {

    private static final Logger log = LoggerFactory.getLogger(ResumenConfiguracion.class);

    private final Environment env;

    public ResumenConfiguracion(Environment env) {
        this.env = env;
    }

    @Override
    public void run(ApplicationArguments args) {
        log.info("perfil={} puerto={} catalogo={} jwt-minutos={} JWT_SECRET-externa={}",
                String.join(",", env.getActiveProfiles()), env.getProperty("server.port"),
                env.getProperty("catalogo.url"), env.getProperty("jwt.expiration-minutes"),
                env.containsProperty("JWT_SECRET"));
    }
}
