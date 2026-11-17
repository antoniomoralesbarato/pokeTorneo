package es.dam.torneos.service;

import static es.dam.torneos.service.DatosDePrueba.jugador;
import static es.dam.torneos.service.DatosDePrueba.pokemon;
import static es.dam.torneos.service.DatosDePrueba.torneo;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import es.dam.torneos.dto.TorneoDto;
import es.dam.torneos.error.ReglaNegocioException;
import es.dam.torneos.formato.GeneradorEmparejamientos;
import es.dam.torneos.formato.LiguillaStrategy;
import es.dam.torneos.pokeapi.PokeApiService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

/** Usa H2 en memoria y una PokéAPI simulada: no necesita MySQL ni internet. */
@DataJpaTest
@Import({TorneoService.class, GeneradorEmparejamientos.class, LiguillaStrategy.class})
class TorneoServiceTest {

    @MockitoBean
    private PokeApiService pokeApi;

    @Autowired
    private TorneoService servicio;

    @BeforeEach
    void preparar() {
        DatosDePrueba.preparar(pokeApi);
    }

    @Test
    void creaUnTorneoDeCuatroJugadoresConSeisCombates() {
        TorneoDto t = servicio.crear(torneo("Liga Otoño DAM",
                jugador("Ana", pokemon("garchomp", "earthquake", "outrage")),
                jugador("Luis", pokemon("corviknight", "brave-bird", "roost")),
                jugador("Marta", pokemon("pikachu", "thunderbolt")),
                jugador("Pepe", pokemon("garchomp", "dragon-claw"))));

        assertThat(t.id()).isNotNull();
        assertThat(t.codigoPublico()).hasSize(8);
        assertThat(t.jugadores()).hasSize(4);
        assertThat(t.combates()).hasSize(6);
        assertThat(t.combates()).allSatisfy(c -> assertThat(c.estado()).isEqualTo("PENDIENTE"));
        assertThat(t.jugadores().get(0).equipo().get(0).ataques()).containsExactly("earthquake", "outrage");
    }

    @Test
    void rechazaUnPokemonRepetidoEnElEquipo() {
        assertThatThrownBy(() -> servicio.crear(torneo("Liga",
                jugador("Ana", pokemon("garchomp", "earthquake"), pokemon("garchomp", "outrage")),
                jugador("Luis", pokemon("corviknight")))))
                .isInstanceOf(ReglaNegocioException.class)
                .hasMessageContaining("repetido");
    }

    @Test
    void rechazaUnPokemonConMasDeCuatroAtaques() {
        assertThatThrownBy(() -> servicio.crear(torneo("Liga",
                jugador("Ana", pokemon("garchomp", "earthquake", "outrage", "stone-edge", "swords-dance",
                        "dragon-claw")),
                jugador("Luis", pokemon("corviknight")))))
                .isInstanceOf(ReglaNegocioException.class)
                .hasMessageContaining("4 ataques");
    }

    @Test
    void rechazaUnAtaqueQueElPokemonNoPuedeAprender() {
        assertThatThrownBy(() -> servicio.crear(torneo("Liga",
                jugador("Ana", pokemon("garchomp", "thunderbolt")),
                jugador("Luis", pokemon("corviknight")))))
                .isInstanceOf(ReglaNegocioException.class)
                .hasMessageContaining("thunderbolt");
    }

    @Test
    void rechazaUnTorneoConUnSoloJugador() {
        assertThatThrownBy(() -> servicio.crear(torneo("Liga",
                jugador("Ana", pokemon("garchomp")))))
                .isInstanceOf(ReglaNegocioException.class)
                .hasMessageContaining("2 jugadores");
    }

    @Test
    void rechazaDosJugadoresConElMismoNombre() {
        assertThatThrownBy(() -> servicio.crear(torneo("Liga",
                jugador("Ana", pokemon("garchomp")),
                jugador("ana", pokemon("corviknight")))))
                .isInstanceOf(ReglaNegocioException.class)
                .hasMessageContaining("repetido");
    }
}
