package pe.tecsup.pedidos;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import pe.tecsup.pedidos.client.CatalogoClient;
import pe.tecsup.pedidos.dto.DisponibilidadProducto;

import java.math.BigDecimal;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/** Seguridad y reglas de pedidos, con el catálogo simulado. */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class PedidosApiTest {

    @Autowired
    private MockMvc mvc;
    @Autowired
    private ObjectMapper mapper;
    @MockitoBean
    private CatalogoClient catalogo;

    @Test
    void credencialesIncorrectasDevuelven401() throws Exception {
        login("admin", "incorrecta").andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.codigo").value("CREDENCIALES_INVALIDAS"));
    }

    @Test
    void sinTokenOConTokenAlteradoDevuelve401() throws Exception {
        mvc.perform(post("/pedidos").contentType(MediaType.APPLICATION_JSON).content(cuerpo("cliente1", 1)))
                .andExpect(status().isUnauthorized());
        String token = token("cliente1", "cliente123");
        String alterado = token.substring(0, token.lastIndexOf('.') + 1) + "firmafalsa";
        mvc.perform(get("/pedidos/mis-pedidos").header("Authorization", "Bearer " + alterado))
                .andExpect(status().isUnauthorized());
        verifyNoInteractions(catalogo);
    }

    @Test
    void clienteRegistraYSoloVeLoSuyo() throws Exception {
        when(catalogo.consultarDisponibilidad(any(), anyInt()))
                .thenReturn(new DisponibilidadProducto(1L, "Laptop Lenovo", new BigDecimal("2500.00"), 5, 2, true));
        String cliente1 = token("cliente1", "cliente123");
        String cliente2 = token("cliente2", "cliente123");

        String json = registrar(cliente1, cuerpo("cliente1", 2)).andExpect(status().isCreated())
                .andExpect(jsonPath("$.total").value(5000.00))
                .andExpect(jsonPath("$.estado").value("REGISTRADO"))
                .andReturn().getResponse().getContentAsString();
        long id = mapper.readTree(json).get("id").asLong();

        mvc.perform(get("/pedidos/" + id).header("Authorization", "Bearer " + cliente2))
                .andExpect(status().isForbidden());
        mvc.perform(get("/pedidos/mis-pedidos").header("Authorization", "Bearer " + cliente2))
                .andExpect(jsonPath("$.length()").value(0));
        mvc.perform(get("/pedidos").header("Authorization", "Bearer " + cliente1))
                .andExpect(status().isForbidden());
        mvc.perform(get("/pedidos").header("Authorization", "Bearer " + token("admin", "admin123")))
                .andExpect(status().isOk());
        registrar(cliente1, cuerpo("cliente2", 1)).andExpect(status().isForbidden());
    }

    @Test
    void rechazaDatosInvalidosYStockInsuficiente() throws Exception {
        when(catalogo.consultarDisponibilidad(any(), anyInt()))
                .thenReturn(new DisponibilidadProducto(3L, "Teclado", new BigDecimal("180.00"), 0, 1, false));
        String token = token("cliente1", "cliente123");
        registrar(token, cuerpo("cliente1", 0)).andExpect(status().isBadRequest());
        registrar(token, cuerpo("cliente1", 1)).andExpect(status().isConflict())
                .andExpect(jsonPath("$.codigo").value("STOCK_INSUFICIENTE"));
    }

    private ResultActions registrar(String token, String cuerpo) throws Exception {
        return mvc.perform(post("/pedidos").header("Authorization", "Bearer " + token)
                .contentType(MediaType.APPLICATION_JSON).content(cuerpo));
    }

    private ResultActions login(String usuario, String clave) throws Exception {
        return mvc.perform(post("/auth/login").contentType(MediaType.APPLICATION_JSON)
                .content("{\"username\":\"" + usuario + "\",\"password\":\"" + clave + "\"}"));
    }

    private String token(String usuario, String clave) throws Exception {
        return mapper.readTree(login(usuario, clave).andReturn().getResponse().getContentAsString())
                .get("token").asText();
    }

    private String cuerpo(String cliente, int cantidad) {
        return "{\"cliente\":\"" + cliente + "\",\"productoId\":1,\"cantidad\":" + cantidad + "}";
    }
}
