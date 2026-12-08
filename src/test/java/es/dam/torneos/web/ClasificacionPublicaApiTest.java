package es.dam.torneos.web;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.httpBasic;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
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

/** Lo que haría un participante con el enlace (sin login), comprobado por HTTP. */
@SpringBootTest(properties = {
        "app.admin.usuario=admin",
        "app.admin.password=clave-de-test"
})
@AutoConfigureMockMvc
@AutoConfigureTestDatabase
class ClasificacionPublicaApiTest {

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
    void elParticipanteVeLaClasificacionActualizadaSinLogin_yNoPuedeModificarNada() throws Exception {
        DatosDePrueba.preparar(pokeApi);

        // El administrador crea el torneo
        String torneo = mockMvc.perform(post("/api/admin/torneos")
                        .with(httpBasic("admin", "clave-de-test"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(CREAR_TORNEO))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        String codigo = JsonPath.read(torneo, "$.codigoPublico");
        long anaId = ((Number) JsonPath.read(torneo, "$.jugadores[0].id")).longValue();
        long combateId = ((Number) JsonPath.read(torneo, "$.combates[0].id")).longValue();

        // Antes de jugar: todos a cero (sin login)
        mockMvc.perform(get("/api/torneo/" + codigo + "/clasificacion"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.combatesJugados").value(0))
                .andExpect(jsonPath("$.clasificacion[0].puntos").value(0));

        // El administrador registra que gana Ana
        mockMvc.perform(post("/api/admin/combates/" + combateId + "/resultado")
                        .with(httpBasic("admin", "clave-de-test"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"ganadorId\": " + anaId + ", \"turnos\": 5}"))
                .andExpect(status().isOk());

        // El participante recarga: Ana primera con 3 puntos
        mockMvc.perform(get("/api/torneo/" + codigo + "/clasificacion"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.torneo").value("Liga Otoño DAM"))
                .andExpect(jsonPath("$.finalizado").value(true))
                .andExpect(jsonPath("$.clasificacion[0].posicion").value(1))
                .andExpect(jsonPath("$.clasificacion[0].jugador").value("Ana"))
                .andExpect(jsonPath("$.clasificacion[0].puntos").value(3))
                .andExpect(jsonPath("$.clasificacion[1].jugador").value("Luis"))
                .andExpect(jsonPath("$.clasificacion[1].puntos").value(0));

        // Con el enlace público no se puede modificar nada
        mockMvc.perform(post("/api/torneo/" + codigo + "/clasificacion"))
                .andExpect(status().isUnauthorized());
        mockMvc.perform(put("/api/torneo/" + codigo + "/clasificacion"))
                .andExpect(status().isUnauthorized());
        mockMvc.perform(delete("/api/torneo/" + codigo + "/clasificacion"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void unCodigoInexistenteDevuelve404ConMensaje() throws Exception {
        mockMvc.perform(get("/api/torneo/noexiste/clasificacion"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.error").exists());
    }
}
