package pe.tecsup.pedidos.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.web.client.RestClient;

import java.time.Duration;

@Configuration
public class RestClientConfig {

    /** Los timeouts evitan que una petición quede esperando indefinidamente a un catálogo lento. */
    @Bean
    public RestClient catalogoRestClient(RestClient.Builder builder,
                                         @Value("${catalogo.url}") String url,
                                         @Value("${catalogo.connect-timeout-ms}") long connectTimeoutMs,
                                         @Value("${catalogo.read-timeout-ms}") long readTimeoutMs) {
        SimpleClientHttpRequestFactory factory = new SimpleClientHttpRequestFactory();
        factory.setConnectTimeout(Duration.ofMillis(connectTimeoutMs));
        factory.setReadTimeout(Duration.ofMillis(readTimeoutMs));
        return builder.baseUrl(url).requestFactory(factory).build();
    }
}
