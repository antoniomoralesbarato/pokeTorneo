package es.dam.torneos.service;

import static es.dam.torneos.service.DatosDePrueba.jugador;
import static es.dam.torneos.service.DatosDePrueba.pokemon;
import static es.dam.torneos.service.DatosDePrueba.torneo;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import es.dam.torneos.dto.ClasificacionDto;
import es.dam.torneos.dto.ResultadoCombateRequest;
import es.dam.torneos.dto.TorneoDto;
import es.dam.torneos.error.RecursoNoEncontradoException;
import es.dam.torneos.formato.GeneradorEmparejamientos;
import es.dam.torneos.formato.LiguillaStrategy;
import es.dam.torneos.pokeapi.PokeApiService;
import jakarta.persistence.EntityManager;
import java.util.Locale;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

/** Usa H2 en memoria y una PokéAPI simulada: no necesita MySQL ni internet. */
@DataJpaTest
@Import({TorneoService.class, ResultadoCombateService.class, ClasificacionService.class,
        GeneradorEmparejamientos.class, LiguillaStrategy.class})
class ClasificacionServiceTest {

    @MockitoBean
    private PokeApiService pokeApi;

    @Autowired
    private TorneoService torneoService;

    @Autowired
    private ResultadoCombateService resultadoService;

    @Autowired
    private ClasificacionService servicio;

    @Autowired
    private EntityManager em;

    private TorneoDto torneo;
    private Long anaId;

    @BeforeEach
    void preparar() {
        DatosDePrueba.preparar(pokeApi);
        torneo = torneoService.crear(torneo("Liga Otoño DAM",
                jugador("Ana", pokemon("garchomp", "earthquake")),
                jugador("Luis", pokemon("corviknight", "roost"))));
        anaId = torneo.jugadores().get(0).id();
    }

    @Test
    void antesDeJugarTodosTienenCeroPuntos() {
        ClasificacionDto c = servicio.obtener(torneo.codigoPublico());

        assertThat(c.torneo()).isEqualTo("Liga Otoño DAM");
        assertThat(c.combatesTotales()).isEqualTo(1);
        assertThat(c.combatesJugados()).isZero();
        assertThat(c.finalizado()).isFalse();
        assertThat(c.clasificacion()).hasSize(2);
        assertThat(c.clasificacion()).allSatisfy(f -> assertThat(f.puntos()).isZero());
    }

    @Test
    void trasGanarAnaApareceLaPrimeraConTresPuntos() {
        resultadoService.registrar(torneo.combates().get(0).id(),
                new ResultadoCombateRequest(anaId, 5, null));
        em.flush();
        em.clear();

        ClasificacionDto c = servicio.obtener(torneo.codigoPublico());

        assertThat(c.combatesJugados()).isEqualTo(1);
        assertThat(c.finalizado()).isTrue();
        assertThat(c.clasificacion().get(0))
                .isEqualTo(new ClasificacionDto.Fila(1, "Ana", 1, 1, 0, 3));
        assertThat(c.clasificacion().get(1))
                .isEqualTo(new ClasificacionDto.Fila(2, "Luis", 1, 0, 1, 0));
    }

    @Test
    void elCodigoSeAceptaEnMayusculasYConEspacios() {
        ClasificacionDto c = servicio.obtener("  " + torneo.codigoPublico().toUpperCase(Locale.ROOT) + " ");

        assertThat(c.codigo()).isEqualTo(torneo.codigoPublico());
    }

    @Test
    void unCodigoQueNoExisteDaError() {
        assertThatThrownBy(() -> servicio.obtener("noexiste"))
                .isInstanceOf(RecursoNoEncontradoException.class);
    }
}
