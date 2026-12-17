package es.dam.torneos.web;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.httpBasic;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.jayway.jsonpath.JsonPath;
import es.dam.torneos.pokeapi.PokeApiService;
import es.dam.torneos.service.DatosDePrueba;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

/** T10: lo que ve un participante con el enlace (combates, equipos y la página), sin login. */
@SpringBootTest(properties = {
        "app.admin.usuario=admin",
        "app.admin.password=clave-de-test"
})
@AutoConfigureMockMvc
@AutoConfigureTestDatabase
class TorneoPublicoApiTest {

    private static final String CREAR_TORNEO = """
            {"nombre": "Liga Otoño DAM",
             "jugadores": [
               {"nombre": "Ana",  "equipo": [{"nombre": "garchomp", "ataques": ["earthquake", "outrage"]}]},
               {"nombre": "Luis", "equipo": [{"nombre": "corviknight", "ataques": ["brave-bird", "roost"]}]}
             ]}
            """;

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private PokeApiService pokeApi;

    @Test
    void elParticipanteVeCombatesYEquiposSinLogin_yNoPuedeModificarNada() throws Exception {
        DatosDePrueba.preparar(pokeApi);

        String torneo = mockMvc.perform(post("/api/admin/torneos")
                        .with(httpBasic("admin", "clave-de-test"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(CREAR_TORNEO))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        String codigo = JsonPath.read(torneo, "$.codigoPublico");
        long anaId = ((Number) JsonPath.read(torneo, "$.jugadores[0].id")).longValue();
        long garchompId = ((Number) JsonPath.read(torneo, "$.jugadores[0].equipo[0].id")).longValue();
        long combateId = ((Number) JsonPath.read(torneo, "$.combates[0].id")).longValue();

        // Antes de jugar: combate pendiente, sin detalle
        mockMvc.perform(get("/api/torneo/" + codigo + "/combates"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].estado").value("PENDIENTE"))
                .andExpect(jsonPath("$[0].pokemon.length()").value(0));

        // El administrador registra el resultado con detalle
        String resultado = """
                {"ganadorId": %d, "turnos": 5, "pokemon": [
                  {"pokemonEquipoId": %d, "ataques": ["earthquake", "outrage"]}]}
                """.formatted(anaId, garchompId);
        mockMvc.perform(post("/api/admin/combates/" + combateId + "/resultado")
                        .with(httpBasic("admin", "clave-de-test"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(resultado))
                .andExpect(status().isOk());

        mockMvc.perform(get("/api/torneo/" + codigo + "/combates"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].estado").value("FINALIZADO"))
                .andExpect(jsonPath("$[0].ganador").value("Ana"))
                .andExpect(jsonPath("$[0].turnos").value(5))
                .andExpect(jsonPath("$[0].pokemon[0].jugador").value("Ana"))
                .andExpect(jsonPath("$[0].pokemon[0].pokemon").value("garchomp"))
                .andExpect(jsonPath("$[0].pokemon[0].ataques.length()").value(2));

        mockMvc.perform(get("/api/torneo/" + codigo + "/equipos"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].jugador").value("Ana"))
                .andExpect(jsonPath("$[0].pokemon[0].nombre").value("garchomp"))
                .andExpect(jsonPath("$[0].pokemon[0].ataques.length()").value(2));

        // Solo lectura
        mockMvc.perform(post("/api/torneo/" + codigo + "/combates"))
                .andExpect(status().isUnauthorized());
        mockMvc.perform(post("/api/torneo/" + codigo + "/equipos"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void codigoInexistenteDevuelve404() throws Exception {
        mockMvc.perform(get("/api/torneo/noexiste/combates"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.error").exists());
        mockMvc.perform(get("/api/torneo/noexiste/equipos"))
                .andExpect(status().isNotFound());
    }

    @Test
    void laPaginaEsPublica_peroLaAdministracionSigueProtegida() throws Exception {
        mockMvc.perform(get("/index.html")).andExpect(status().isOk());
        mockMvc.perform(get("/app.js")).andExpect(status().isOk());
        mockMvc.perform(get("/estilos.css")).andExpect(status().isOk());
        mockMvc.perform(get("/api/admin/torneos")).andExpect(status().isUnauthorized());
    }
}
