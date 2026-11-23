package cl.cocinacapital.catalogo;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest(properties={"spring.datasource.url=jdbc:h2:mem:catalogotest","CATALOGO_CLAVE=solo-prueba"})
@AutoConfigureMockMvc
class CatalogoTest {
    @Autowired MockMvc cliente;
    @Autowired ObjectMapper json;
    private ObjectNode primero() throws Exception {
        var result = cliente.perform(get("/api/locales")).andExpect(status().isOk()).andReturn();
        return (ObjectNode) json.readTree(result.getResponse().getContentAsByteArray()).get(0);
    }

    @Test void cicloCompleto() throws Exception {
        var ruta = "/api/locales";
        var ficha = primero().put("nombre","Local de prueba").toString();
        cliente.perform(post(ruta).contentType("application/json").content(ficha)).andExpect(status().isUnauthorized());
        cliente.perform(post(ruta).header("Authorization","Bearer solo-prueba").contentType("application/json").content(ficha))
            .andExpect(status().isCreated());
        var listado = cliente.perform(get(ruta)).andReturn().getResponse().getContentAsByteArray();
        var locales = json.readTree(listado);
        var creado = locales.get(locales.size()-1);
        org.junit.jupiter.api.Assertions.assertEquals("Local de prueba", creado.get("nombre").asText());
        var recurso = ruta + "/" + creado.get("id").asInt();
        cliente.perform(put(recurso).header("Authorization","Bearer solo-prueba").contentType("application/json")
            .content(((ObjectNode)creado).put("nombre","Editado").toString())).andExpect(status().isNoContent());
        cliente.perform(get(ruta)).andExpect(jsonPath("$[?(@.nombre == 'Editado')]").isNotEmpty());
        cliente.perform(delete(recurso).header("Authorization","Bearer solo-prueba")).andExpect(status().isNoContent());
        cliente.perform(delete(recurso).header("Authorization","Bearer solo-prueba")).andExpect(status().isNotFound());
    }
}
