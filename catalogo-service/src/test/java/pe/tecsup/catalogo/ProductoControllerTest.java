package pe.tecsup.catalogo;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class ProductoControllerTest {

    @Autowired
    private MockMvc mvc;

    @Test
    void listaLosTresProductos() throws Exception {
        mvc.perform(get("/productos")).andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(3))
                .andExpect(jsonPath("$[2].nombre").value("Teclado mecánico"));
    }

    @Test
    void productoInexistenteDevuelve404() throws Exception {
        mvc.perform(get("/productos/99")).andExpect(status().isNotFound())
                .andExpect(jsonPath("$.codigo").value("PRODUCTO_NO_ENCONTRADO"));
    }

    @Test
    void informaDisponibilidadSegunStock() throws Exception {
        mvc.perform(get("/productos/1/disponibilidad?cantidad=5")).andExpect(jsonPath("$.disponible").value(true));
        mvc.perform(get("/productos/1/disponibilidad?cantidad=6")).andExpect(jsonPath("$.disponible").value(false));
        mvc.perform(get("/productos/3/disponibilidad?cantidad=1")).andExpect(jsonPath("$.disponible").value(false));
    }

    @Test
    void cantidadInvalidaDevuelve400() throws Exception {
        mvc.perform(get("/productos/1/disponibilidad?cantidad=0")).andExpect(status().isBadRequest());
        mvc.perform(get("/productos/1/disponibilidad")).andExpect(status().isBadRequest());
    }
}
