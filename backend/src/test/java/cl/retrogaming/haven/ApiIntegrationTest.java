package cl.retrogaming.haven;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.http.Cookie;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.test.web.servlet.MockMvc;
import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * Pruebas de integración contra la API real (Spring + JPA + H2 en memoria + seguridad JWT).
 * Cada prueba usa usuarios y productos distintos para no depender del orden de ejecución.
 */
@SpringBootTest(properties = {
    "spring.datasource.url=jdbc:h2:mem:integration;DB_CLOSE_DELAY=-1",
    "app.jwt-secret=integration-secret-longer-than-thirty-two-bytes",
    "ADMIN_PASSWORD=integration-password"
}) @AutoConfigureMockMvc
class ApiIntegrationTest {
    @Autowired MockMvc mvc;
    @Autowired ObjectMapper mapper;

    String login(String username, String password) throws Exception {
        String json = mvc.perform(post("/api/auth/login").contentType("application/json")
            .content(mapper.writeValueAsString(Map.of("username", username, "password", password))))
            .andExpect(status().isOk()).andReturn().getResponse().getContentAsString();
        return mapper.readTree(json).path("accessToken").asText();
    }

    MockHttpServletResponse registrar(String username) throws Exception {
        String body = "{\"username\":\"" + username + "\",\"email\":\"" + username + "@example.cl\",\"password\":\"password123\",\"name\":\"Cliente\",\"role\":\"admin\"}";
        return mvc.perform(post("/api/auth/register").contentType("application/json").content(body))
            .andExpect(status().isOk()).andReturn().getResponse();
    }

    String token(MockHttpServletResponse sesion) throws Exception {
        return mapper.readTree(sesion.getContentAsString()).path("accessToken").asText();
    }

    String bearer(String token) { return "Bearer " + token; }

    @Test void rolesCrudOrdersAndRefresh() throws Exception {
        mvc.perform(get("/api/products")).andExpect(status().isOk()).andExpect(jsonPath("$[0].nombre").exists())
            .andExpect(jsonPath("$[0].categoryId").exists()).andExpect(jsonPath("$[0].precio_nuevo").exists());
        mvc.perform(post("/api/products").contentType("application/json").content("{}"))
            .andExpect(status().isUnauthorized());
        String admin = login("admin", "integration-password");
        var registered = registrar("comprador");
        JsonNode session = mapper.readTree(registered.getContentAsString());
        assertThat(session.path("user").path("role").asText()).isEqualTo("cliente"); // el registro ignora "role":"admin"
        assertThat(session.path("user").has("password")).isFalse();
        String client = session.path("accessToken").asText();
        mvc.perform(post("/api/products").header("Authorization", bearer(client)).contentType("application/json")
            .content("{\"nombre\":\"Intruso\",\"categoryId\":\"cat-aventura\",\"stock\":1,\"precio_nuevo\":1}"))
            .andExpect(status().isForbidden());
        mvc.perform(get("/api/users").header("Authorization", bearer(client))).andExpect(status().isForbidden());
        var created = mvc.perform(post("/api/products").header("Authorization", bearer(admin)).contentType("application/json")
            .content("{\"nombre\":\"Juego de prueba\",\"categoryId\":\"cat-aventura\",\"stock\":3,\"precio_nuevo\":900,\"plataformas\":[\"PC\"]}"))
            .andExpect(status().isCreated()).andExpect(jsonPath("$.plataformas[0]").value("PC")).andReturn().getResponse();
        String id = mapper.readTree(created.getContentAsString()).path("id").asText();
        // El navegador dice unitPrice 1, pero el servidor cobra el precio real (900 x 2).
        String order = "{\"id\":\"pedido-unico\",\"lines\":[{\"productId\":\"" + id + "\",\"quantity\":2,\"unitPrice\":1}],\"delivery\":{\"type\":\"retiro\"}}";
        mvc.perform(post("/api/orders").header("Authorization", bearer(client)).contentType("application/json").content(order))
            .andExpect(status().isCreated()).andExpect(jsonPath("$.total").value(1800)).andExpect(jsonPath("$.lines[0].unitPrice").value(900));
        mvc.perform(post("/api/orders").header("Authorization", bearer(client)).contentType("application/json").content(order))
            .andExpect(status().isOk());
        mvc.perform(get("/api/products/" + id)).andExpect(jsonPath("$.stock").value(1));
        mvc.perform(get("/api/orders/pedido-unico").header("Authorization", bearer(admin))).andExpect(status().isOk());
        mvc.perform(delete("/api/products/" + id).header("Authorization", bearer(admin))).andExpect(status().isConflict());
        mvc.perform(post("/api/auth/refresh").cookie(registered.getCookies())).andExpect(status().isOk());
        assertThat(registered.getHeader("Set-Cookie")).contains("HttpOnly", "SameSite=Strict");
    }

    @Test void stockInsuficienteNoDescuentaNada() throws Exception {
        String client = token(registrar("sinstock"));
        // Producto 13 (FIFA 21) tiene stock 2 en los datos iniciales.
        String order = "{\"id\":\"pedido-sin-stock\",\"lines\":[{\"productId\":\"13\",\"quantity\":5}],\"delivery\":{\"type\":\"despacho\"}}";
        mvc.perform(post("/api/orders").header("Authorization", bearer(client)).contentType("application/json").content(order))
            .andExpect(status().isConflict()).andExpect(jsonPath("$.detail").exists());
        mvc.perform(get("/api/products/13")).andExpect(jsonPath("$.stock").value(2));
    }

    @Test void despachoSumaCostoYClienteNoVePedidoAjeno() throws Exception {
        String duena = token(registrar("duena"));
        String otro = token(registrar("curioso"));
        String order = "{\"id\":\"pedido-privado\",\"lines\":[{\"productId\":\"7\",\"quantity\":1}],\"delivery\":{\"type\":\"despacho\"}}";
        mvc.perform(post("/api/orders").header("Authorization", bearer(duena)).contentType("application/json").content(order))
            .andExpect(status().isCreated()).andExpect(jsonPath("$.total").value(499 + 2990))
            .andExpect(jsonPath("$.delivery.label").value("Despacho a domicilio"));
        mvc.perform(get("/api/orders/pedido-privado").header("Authorization", bearer(otro))).andExpect(status().isForbidden());
        mvc.perform(get("/api/orders").header("Authorization", bearer(otro))).andExpect(jsonPath("$.length()").value(0));
    }

    @Test void reglasDeCategoriasYValidaciones() throws Exception {
        String admin = login("admin", "integration-password");
        mvc.perform(delete("/api/categories/cat-rpg").header("Authorization", bearer(admin)))
            .andExpect(status().isConflict()).andExpect(jsonPath("$.detail").exists());
        mvc.perform(post("/api/products").header("Authorization", bearer(admin)).contentType("application/json")
            .content("{\"nombre\":\"\",\"categoryId\":\"cat-rpg\",\"stock\":-1,\"precio_nuevo\":10}"))
            .andExpect(status().isBadRequest());
        mvc.perform(post("/api/products").header("Authorization", bearer(admin)).contentType("application/json")
            .content("{\"nombre\":\"Huérfano\",\"categoryId\":\"cat-no-existe\",\"stock\":1,\"precio_nuevo\":10}"))
            .andExpect(status().isBadRequest());
        var categoria = mvc.perform(post("/api/categories").header("Authorization", bearer(admin)).contentType("application/json")
            .content("{\"nombre\":\"Terror Retro\",\"descripcion\":\"Survival horror\"}"))
            .andExpect(status().isCreated()).andExpect(jsonPath("$.slug").value("terror-retro")).andReturn().getResponse();
        String id = mapper.readTree(categoria.getContentAsString()).path("id").asText();
        mvc.perform(delete("/api/categories/" + id).header("Authorization", bearer(admin))).andExpect(status().isNoContent());
        mvc.perform(get("/api/categories/" + id)).andExpect(status().isNotFound());
    }

    @Test void siempreQuedaUnAdministrador() throws Exception {
        String admin = login("admin", "integration-password");
        mvc.perform(delete("/api/users/u-admin").header("Authorization", bearer(admin))).andExpect(status().isConflict());
        mvc.perform(put("/api/users/u-admin").header("Authorization", bearer(admin)).contentType("application/json")
            .content("{\"role\":\"cliente\"}")).andExpect(status().isConflict());
    }

    @Test void refreshRotaYLogoutRevoca() throws Exception {
        var sesion = registrar("rotacion");
        Cookie[] original = sesion.getCookies();
        mvc.perform(post("/api/auth/refresh").cookie(original)).andExpect(status().isOk());
        // El refresh ya usado quedó invalidado por la rotación.
        mvc.perform(post("/api/auth/refresh").cookie(original)).andExpect(status().isUnauthorized());
        String acceso = login("rotacion", "password123");
        mvc.perform(get("/api/auth/me").header("Authorization", bearer(acceso))).andExpect(status().isOk())
            .andExpect(jsonPath("$.username").value("rotacion"));
        mvc.perform(post("/api/auth/logout").header("Authorization", bearer(acceso))).andExpect(status().isNoContent());
        mvc.perform(get("/api/auth/me").header("Authorization", bearer(acceso))).andExpect(status().isUnauthorized());
    }

    @Test void invitadoCompraSinIniciarSesion() throws Exception {
        String order = "{\"id\":\"pedido-invitado\",\"customer\":{\"name\":\"Ana\",\"lastName\":\"Pérez\",\"email\":\"ana@example.cl\"},"
            + "\"lines\":[{\"productId\":\"5\",\"quantity\":1}],\"delivery\":{\"type\":\"retiro\"}}";
        mvc.perform(post("/api/orders").contentType("application/json").content(order))
            .andExpect(status().isCreated()).andExpect(jsonPath("$.customer.email").value("ana@example.cl"));
        // La boleta se puede consultar por id sin sesión, pero el listado sigue siendo privado.
        mvc.perform(get("/api/orders/pedido-invitado")).andExpect(status().isOk());
        mvc.perform(get("/api/orders")).andExpect(status().isUnauthorized());
        String cliente = token(registrar("noinvitado"));
        mvc.perform(get("/api/orders").header("Authorization", bearer(cliente))).andExpect(jsonPath("$.length()").value(0));
    }

    @Test void cambioDeClaveDesdePerfilSinReenviarCorreo() throws Exception {
        String acceso = token(registrar("cambioclave"));
        mvc.perform(put("/api/auth/me").header("Authorization", bearer(acceso)).contentType("application/json")
            .content("{\"password\":\"nuevaClave456\"}")).andExpect(status().isOk());
        login("cambioclave", "nuevaClave456");
    }
}
