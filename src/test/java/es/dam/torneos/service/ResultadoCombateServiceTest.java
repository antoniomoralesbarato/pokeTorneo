package es.dam.torneos.service;

import static es.dam.torneos.service.DatosDePrueba.jugador;
import static es.dam.torneos.service.DatosDePrueba.pokemon;
import static es.dam.torneos.service.DatosDePrueba.torneo;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import es.dam.torneos.dto.ResultadoCombateDto;
import es.dam.torneos.dto.ResultadoCombateRequest;
import es.dam.torneos.dto.ResultadoCombateRequest.PokemonUsado;
import es.dam.torneos.dto.TorneoDto;
import es.dam.torneos.error.ConflictoException;
import es.dam.torneos.error.RecursoNoEncontradoException;
import es.dam.torneos.error.ReglaNegocioException;
import es.dam.torneos.formato.GeneradorEmparejamientos;
import es.dam.torneos.formato.LiguillaStrategy;
import es.dam.torneos.model.Combate;
import es.dam.torneos.model.EstadoCombate;
import es.dam.torneos.pokeapi.PokeApiService;
import es.dam.torneos.repository.CombateRepository;
import jakarta.persistence.EntityManager;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

/** Usa H2 en memoria y una PokéAPI simulada: no necesita MySQL ni internet. */
@DataJpaTest
@Import({TorneoService.class, ResultadoCombateService.class,
        GeneradorEmparejamientos.class, LiguillaStrategy.class})
class ResultadoCombateServiceTest {

    @MockitoBean
    private PokeApiService pokeApi;

    @Autowired
    private TorneoService torneoService;

    @Autowired
    private ResultadoCombateService servicio;

    @Autowired
    private CombateRepository combateRepository;

    @Autowired
    private EntityManager em;

    private Long anaId;
    private Long garchompId;
    private Long corviknightId;
    private Long combateId;

    @BeforeEach
    void preparar() {
        DatosDePrueba.preparar(pokeApi);
        TorneoDto t = torneoService.crear(torneo("Liga Otoño DAM",
                jugador("Ana", pokemon("garchomp", "earthquake", "outrage")),
                jugador("Luis", pokemon("corviknight", "brave-bird", "roost"))));
        anaId = t.jugadores().get(0).id();
        garchompId = t.jugadores().get(0).equipo().get(0).id();
        corviknightId = t.jugadores().get(1).equipo().get(0).id();
        combateId = t.combates().get(0).id();
    }

    @Test
    void unResultadoValidoSeGuarda() {
        ResultadoCombateDto r = servicio.registrar(combateId, new ResultadoCombateRequest(anaId, 5, List.of(
                new PokemonUsado(garchompId, List.of("earthquake")),
                new PokemonUsado(corviknightId, List.of("brave-bird")))));

        assertThat(r.estado()).isEqualTo("FINALIZADO");
        assertThat(r.ganadorId()).isEqualTo(anaId);
        assertThat(r.turnos()).isEqualTo(5);
        assertThat(r.pokemonRegistrados()).isEqualTo(2);

        em.flush();
        em.clear();
        Combate c = combateRepository.findById(combateId).orElseThrow();
        assertThat(c.getEstado()).isEqualTo(EstadoCombate.FINALIZADO);
        assertThat(c.getGanador().getId()).isEqualTo(anaId);
        assertThat(c.getTurnos()).isEqualTo(5);
        assertThat(c.getDetalle()).hasSize(2);
    }

    @Test
    void sePuedeRegistrarSinDetalleDePokemon() {
        ResultadoCombateDto r = servicio.registrar(combateId, new ResultadoCombateRequest(anaId, 3, null));

        assertThat(r.estado()).isEqualTo("FINALIZADO");
        assertThat(r.pokemonRegistrados()).isZero();
    }

    @Test
    void cincoAtaquesSeRechazanYElCombateNoCambia() {
        Combate antes = combateRepository.findById(combateId).orElseThrow();

        assertThatThrownBy(() -> servicio.registrar(combateId, new ResultadoCombateRequest(anaId, 5, List.of(
                new PokemonUsado(garchompId,
                        List.of("earthquake", "outrage", "stone-edge", "swords-dance", "dragon-claw"))))))
                .isInstanceOf(ReglaNegocioException.class)
                .hasMessageContaining("4 ataques");

        assertThat(antes.getEstado()).isEqualTo(EstadoCombate.PENDIENTE);
        assertThat(antes.getGanador()).isNull();
        assertThat(antes.getTurnos()).isNull();
        assertThat(antes.getDetalle()).isEmpty();
    }

    @Test
    void elGanadorDebeSerUnoDeLosDosJugadores() {
        assertThatThrownBy(() -> servicio.registrar(combateId, new ResultadoCombateRequest(999999L, 5, null)))
                .isInstanceOf(ReglaNegocioException.class)
                .hasMessageContaining("ganador");
    }

    @Test
    void losTurnosDebenSerMayoresQueCero() {
        assertThatThrownBy(() -> servicio.registrar(combateId, new ResultadoCombateRequest(anaId, 0, null)))
                .isInstanceOf(ReglaNegocioException.class)
                .hasMessageContaining("turnos");
        assertThatThrownBy(() -> servicio.registrar(combateId, new ResultadoCombateRequest(anaId, null, null)))
                .isInstanceOf(ReglaNegocioException.class);
    }

    @Test
    void unAtaqueQueElPokemonNoLlevaSeRechaza() {
        // garchomp puede aprender stone-edge, pero Ana no lo lleva en su equipo
        assertThatThrownBy(() -> servicio.registrar(combateId, new ResultadoCombateRequest(anaId, 5, List.of(
                new PokemonUsado(garchompId, List.of("stone-edge"))))))
                .isInstanceOf(ReglaNegocioException.class)
                .hasMessageContaining("stone-edge");
    }

    @Test
    void unPokemonQueNoEsDeLosJugadoresDelCombateSeRechaza() {
        TorneoDto t = torneoService.crear(torneo("Copa",
                jugador("Ana", pokemon("garchomp", "earthquake")),
                jugador("Luis", pokemon("corviknight", "roost")),
                jugador("Marta", pokemon("pikachu", "thunderbolt"))));
        Long martaId = t.jugadores().get(2).id();
        Long pikachuId = t.jugadores().get(2).equipo().get(0).id();
        TorneoDto.CombateDto sinMarta = t.combates().stream()
                .filter(c -> !c.jugador1Id().equals(martaId) && !c.jugador2Id().equals(martaId))
                .findFirst().orElseThrow();

        assertThatThrownBy(() -> servicio.registrar(sinMarta.id(), new ResultadoCombateRequest(
                sinMarta.jugador1Id(), 4, List.of(new PokemonUsado(pikachuId, List.of("thunderbolt"))))))
                .isInstanceOf(ReglaNegocioException.class)
                .hasMessageContaining("no pertenece");
    }

    @Test
    void unCombateYaFinalizadoNoSePuedeRegistrarDeNuevo() {
        servicio.registrar(combateId, new ResultadoCombateRequest(anaId, 5, null));

        assertThatThrownBy(() -> servicio.registrar(combateId, new ResultadoCombateRequest(anaId, 6, null)))
                .isInstanceOf(ConflictoException.class);
    }

    @Test
    void unCombateQueNoExisteDaError() {
        assertThatThrownBy(() -> servicio.registrar(999999L, new ResultadoCombateRequest(anaId, 5, null)))
                .isInstanceOf(RecursoNoEncontradoException.class);
    }
}
