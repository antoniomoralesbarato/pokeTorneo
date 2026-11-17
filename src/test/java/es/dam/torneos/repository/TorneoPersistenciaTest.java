package es.dam.torneos.repository;

import static org.assertj.core.api.Assertions.assertThat;

import es.dam.torneos.model.Combate;
import es.dam.torneos.model.Equipo;
import es.dam.torneos.model.EstadoCombate;
import es.dam.torneos.model.FormatoTorneo;
import es.dam.torneos.model.Jugador;
import es.dam.torneos.model.PokemonEquipo;
import es.dam.torneos.model.Torneo;
import jakarta.persistence.EntityManager;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;

/** Usa una base de datos H2 en memoria: no necesita MySQL. */
@DataJpaTest
class TorneoPersistenciaTest {

    @Autowired
    private TorneoRepository torneoRepository;

    @Autowired
    private CombateRepository combateRepository;

    @Autowired
    private EntityManager em;

    @Test
    void guardaYLeeUnTorneoConDosJugadores() {
        Torneo torneo = new Torneo("Liga Otoño DAM", FormatoTorneo.LIGUILLA);
        torneo.addJugador(new Jugador("Ana"));
        torneo.addJugador(new Jugador("Luis"));
        torneoRepository.save(torneo);

        em.flush();
        em.clear();

        Torneo leido = torneoRepository.findById(torneo.getId()).orElseThrow();
        assertThat(leido.getNombre()).isEqualTo("Liga Otoño DAM");
        assertThat(leido.getJugadores()).extracting(Jugador::getNombre)
                .containsExactlyInAnyOrder("Ana", "Luis");
        assertThat(leido.getCodigoPublico()).hasSize(8);
        assertThat(torneoRepository.findByCodigoPublico(leido.getCodigoPublico())).isPresent();
    }

    @Test
    void guardaEquipoConPokemonYAtaques() {
        Torneo torneo = new Torneo("Copa", FormatoTorneo.LIGUILLA);
        Jugador ana = new Jugador("Ana");
        torneo.addJugador(ana);
        Equipo equipo = new Equipo();
        equipo.addPokemon(new PokemonEquipo("garchomp", "Banda Elegida", "Piel Tosca",
                List.of("earthquake", "outrage", "stone-edge", "swords-dance")));
        ana.setEquipo(equipo);
        torneoRepository.save(torneo);

        em.flush();
        em.clear();

        Torneo leido = torneoRepository.findById(torneo.getId()).orElseThrow();
        PokemonEquipo p = leido.getJugadores().get(0).getEquipo().getPokemon().get(0);
        assertThat(p.getNombre()).isEqualTo("garchomp");
        assertThat(p.getAtaques()).hasSize(4).contains("earthquake");
    }

    @Test
    void guardaUnCombatePendienteEntreDosJugadores() {
        Torneo torneo = new Torneo("Liga", FormatoTorneo.LIGUILLA);
        Jugador ana = new Jugador("Ana");
        Jugador luis = new Jugador("Luis");
        torneo.addJugador(ana);
        torneo.addJugador(luis);
        torneo.addCombate(new Combate(1, ana, luis));
        torneoRepository.save(torneo);

        em.flush();
        em.clear();

        List<Combate> combates = combateRepository.findByTorneoIdOrderByRondaAscIdAsc(torneo.getId());
        assertThat(combates).hasSize(1);
        assertThat(combates.get(0).getEstado()).isEqualTo(EstadoCombate.PENDIENTE);
        assertThat(combates.get(0).getGanador()).isNull();
    }
}
