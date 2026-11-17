package es.dam.torneos.security;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.httpBasic;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import es.dam.torneos.model.Administrador;
import es.dam.torneos.repository.AdministradorRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;

/** Usa H2 en memoria: no necesita MySQL. */
@SpringBootTest(properties = {
        "app.admin.usuario=admin",
        "app.admin.password=clave-de-test"
})
@AutoConfigureMockMvc
@AutoConfigureTestDatabase
class LoginAdministradorTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private AdministradorRepository repositorio;

    @Test
    void postSinIdentificarseDevuelve401() throws Exception {
        mockMvc.perform(post("/api/auth/login"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void loginConCredencialesCorrectasDevuelve200() throws Exception {
        mockMvc.perform(post("/api/auth/login").with(httpBasic("admin", "clave-de-test")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.usuario").value("admin"));
    }

    @Test
    void loginConContrasenaIncorrectaDevuelve401() throws Exception {
        mockMvc.perform(post("/api/auth/login").with(httpBasic("admin", "otra-clave")))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void laContrasenaSeGuardaCifradaConBCrypt() {
        Administrador admin = repositorio.findByUsuario("admin").orElseThrow();
        assertThat(admin.getPasswordHash()).isNotEqualTo("clave-de-test");
        assertThat(admin.getPasswordHash()).startsWith("$2");
    }

    @Test
    void saludEsPublico() throws Exception {
        mockMvc.perform(get("/api/salud"))
                .andExpect(status().isOk());
    }

    @Test
    void laLecturaPublicaDelTorneoNoPideLogin() throws Exception {
        // El endpoint todavía no existe (T07), pero no debe exigir autenticación: nunca 401.
        mockMvc.perform(get("/api/torneo/abc12345/clasificacion"))
                .andExpect(result -> assertThat(result.getResponse().getStatus()).isNotEqualTo(401));
    }
}
