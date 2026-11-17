package es.dam.torneos.pokeapi;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.requestTo;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withResourceNotFound;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withServerError;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withSuccess;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.web.client.RestClient;

/** Test unitario: simula la PokéAPI con MockRestServiceServer, así que no usa internet. */
class PokeApiServiceTest {

    private static final String BASE = "https://pokeapi.test/api/v2";

    private static final String JSON_GARCHOMP = """
            {
              "id": 445,
              "name": "garchomp",
              "types": [
                {"slot": 1, "type": {"name": "dragon", "url": "x"}},
                {"slot": 2, "type": {"name": "ground", "url": "x"}}
              ],
              "abilities": [
                {"ability": {"name": "sand-veil"}, "is_hidden": false},
                {"ability": {"name": "rough-skin"}, "is_hidden": true}
              ],
              "moves": [
                {"move": {"name": "outrage"}},
                {"move": {"name": "earthquake"}},
                {"move": {"name": "dragon-claw"}}
              ],
              "sprites": {"front_default": "https://img.test/445.png", "back_default": "x"},
              "campo_desconocido": 123
            }
            """;

    private MockRestServiceServer servidor;
    private PokeApiService servicio;

    @BeforeEach
    void preparar() {
        RestClient.Builder builder = RestClient.builder();
        servidor = MockRestServiceServer.bindTo(builder).build();
        servicio = new PokeApiService(builder, BASE);
    }

    @Test
    void garchompDevuelveSusTiposYAtaques() {
        servidor.expect(requestTo(BASE + "/pokemon/garchomp"))
                .andRespond(withSuccess(JSON_GARCHOMP, MediaType.APPLICATION_JSON));

        PokemonInfo p = servicio.obtenerPokemon("garchomp");

        assertThat(p.id()).isEqualTo(445);
        assertThat(p.nombre()).isEqualTo("garchomp");
        assertThat(p.tipos()).containsExactly("dragon", "ground");
        assertThat(p.habilidades()).containsExactly("sand-veil", "rough-skin");
        assertThat(p.ataques()).containsExactly("dragon-claw", "earthquake", "outrage");
        assertThat(p.sprite()).isEqualTo("https://img.test/445.png");
        servidor.verify();
    }

    @Test
    void normalizaElNombreAntesDeConsultar() {
        servidor.expect(requestTo(BASE + "/pokemon/garchomp"))
                .andRespond(withSuccess(JSON_GARCHOMP, MediaType.APPLICATION_JSON));

        assertThat(servicio.obtenerPokemon("  Garchomp ").nombre()).isEqualTo("garchomp");
        servidor.verify();
    }

    @Test
    void losEspaciosSeConvierteEnGuiones() {
        servidor.expect(requestTo(BASE + "/pokemon/mr-mime"))
                .andRespond(withSuccess(JSON_GARCHOMP, MediaType.APPLICATION_JSON));

        servicio.obtenerPokemon("Mr Mime");
        servidor.verify();
    }

    @Test
    void laSegundaConsultaSale_DeLaCache_SinLlamarOtraVezALaApi() {
        // Solo se espera UNA petición: una segunda llamada a la API haría fallar el test.
        servidor.expect(requestTo(BASE + "/pokemon/garchomp"))
                .andRespond(withSuccess(JSON_GARCHOMP, MediaType.APPLICATION_JSON));

        PokemonInfo primera = servicio.obtenerPokemon("garchomp");
        PokemonInfo segunda = servicio.obtenerPokemon("GARCHOMP");

        assertThat(segunda).isSameAs(primera);
        servidor.verify();
    }

    @Test
    void unPokemonQueNoExisteLanzaPokemonNoEncontrado() {
        servidor.expect(requestTo(BASE + "/pokemon/noexiste"))
                .andRespond(withResourceNotFound());

        assertThatThrownBy(() -> servicio.obtenerPokemon("noexiste"))
                .isInstanceOf(PokemonNoEncontradoException.class)
                .hasMessageContaining("noexiste");
    }

    @Test
    void siLaApiFallaLanzaPokeApiNoDisponible() {
        servidor.expect(requestTo(BASE + "/pokemon/garchomp"))
                .andRespond(withServerError());

        assertThatThrownBy(() -> servicio.obtenerPokemon("garchomp"))
                .isInstanceOf(PokeApiNoDisponibleException.class);
    }

    @Test
    void unNombreVacioLanzaError() {
        assertThatThrownBy(() -> servicio.obtenerPokemon("  "))
                .isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> servicio.obtenerPokemon(null))
                .isInstanceOf(IllegalArgumentException.class);
    }
}
