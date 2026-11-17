package es.dam.torneos.web;

import static org.hamcrest.Matchers.containsString;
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

/** Prueba de extremo a extremo por HTTP (como lo haría Postman), con H2 y PokéAPI simulada. */
@SpringBootTest(properties = {
        "app.admin.usuario=admin",
        "app.admin.password=clave-de-test"
})
@AutoConfigureMockMvc
@AutoConfigureTestDatabase
class ResultadoCombateApiTest {

    private static final String CREAR_TORNEO = """
            {"nombre": "Liga Otoño DAM",
             "jugadores": [
               {"nombre": "Ana",  "equipo": [{"nombre": "garchomp", "habilidad": "rough-skin",
                                              "ataques": ["earthquake", "outrage"]}]},
               {"nombre": "Luis", "equipo": [{"nombre": "corviknight", "ataques": ["brave-bird", "roost"]}]}
             ]}
            """;

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private PokeApiService pokeApi;

    private static long numero(String json, String ruta) {
        return ((Number) JsonPath.read(json, ruta)).longValue();
    }

    @Test
    void sinIdentificarseNoSePuedeCrearUnTorneo() throws Exception {
        mockMvc.perform(post("/api/admin/torneos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(CREAR_TORNEO))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void flujoCompleto_resultadoInvalidoNoCambiaNada_yValidoSeGuarda() throws Exception {
        DatosDePrueba.preparar(pokeApi);

        // 1. El administrador crea el torneo (4 combates posibles con 2 jugadores = 1 combate)
        String torneo = mockMvc.perform(post("/api/admin/torneos")
                        .with(httpBasic("admin", "clave-de-test"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(CREAR_TORNEO))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.combates.length()").value(1))
                .andReturn().getResponse().getContentAsString();

        long torneoId = numero(torneo, "$.id");
        long anaId = numero(torneo, "$.jugadores[0].id");
        long garchompId = numero(torneo, "$.jugadores[0].equipo[0].id");
        long corviknightId = numero(torneo, "$.jugadores[1].equipo[0].id");
        long combateId = numero(torneo, "$.combates[0].id");

        // 2. Resultado con 5 ataques: 400 y el combate sigue pendiente
        String cincoAtaques = """
                {"ganadorId": %d, "turnos": 5, "pokemon": [
                  {"pokemonEquipoId": %d,
                   "ataques": ["earthquake","outrage","stone-edge","swords-dance","dragon-claw"]}]}
                """.formatted(anaId, garchompId);
        mockMvc.perform(post("/api/admin/combates/" + combateId + "/resultado")
                        .with(httpBasic("admin", "clave-de-test"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(cincoAtaques))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value(containsString("4 ataques")));

        mockMvc.perform(get("/api/admin/torneos/" + torneoId).with(httpBasic("admin", "clave-de-test")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.combates[0].estado").value("PENDIENTE"))
                .andExpect(jsonPath("$.combates[0].ganadorId").doesNotExist());

        // 3. Resultado válido: 200 y el combate queda finalizado
        String valido = """
                {"ganadorId": %d, "turnos": 5, "pokemon": [
                  {"pokemonEquipoId": %d, "ataques": ["earthquake", "outrage"]},
                  {"pokemonEquipoId": %d, "ataques": ["brave-bird"]}]}
                """.formatted(anaId, garchompId, corviknightId);
        mockMvc.perform(post("/api/admin/combates/" + combateId + "/resultado")
                        .with(httpBasic("admin", "clave-de-test"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(valido))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.estado").value("FINALIZADO"))
                .andExpect(jsonPath("$.ganador").value("Ana"))
                .andExpect(jsonPath("$.pokemonRegistrados").value(2));

        mockMvc.perform(get("/api/admin/torneos/" + torneoId).with(httpBasic("admin", "clave-de-test")))
                .andExpect(jsonPath("$.combates[0].estado").value("FINALIZADO"))
                .andExpect(jsonPath("$.combates[0].ganadorId").value(anaId));

        // 4. Registrarlo otra vez: 409
        mockMvc.perform(post("/api/admin/combates/" + combateId + "/resultado")
                        .with(httpBasic("admin", "clave-de-test"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(valido))
                .andExpect(status().isConflict());
    }
}
