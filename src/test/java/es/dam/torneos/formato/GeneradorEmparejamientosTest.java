package es.dam.torneos.formato;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import es.dam.torneos.model.FormatoTorneo;
import es.dam.torneos.model.Jugador;
import es.dam.torneos.model.Torneo;
import java.util.List;
import org.junit.jupiter.api.Test;

class GeneradorEmparejamientosTest {

    private final GeneradorEmparejamientos generador =
            new GeneradorEmparejamientos(List.of(new LiguillaStrategy()));

    private Torneo torneoCon(int jugadores) {
        Torneo torneo = new Torneo("Liga Otoño DAM", FormatoTorneo.LIGUILLA);
        for (int i = 1; i <= jugadores; i++) {
            torneo.addJugador(new Jugador("J" + i));
        }
        return torneo;
    }

    @Test
    void generaLosCombatesYLosAnadeAlTorneo() {
        Torneo torneo = torneoCon(4);

        generador.generar(torneo);

        assertThat(torneo.getCombates()).hasSize(6);
        assertThat(torneo.getCombates()).allSatisfy(c -> assertThat(c.getTorneo()).isSameAs(torneo));
    }

    @Test
    void noSePuedenGenerarDosVecesLosCombates() {
        Torneo torneo = torneoCon(4);
        generador.generar(torneo);

        assertThatThrownBy(() -> generador.generar(torneo))
                .isInstanceOf(IllegalStateException.class);
        assertThat(torneo.getCombates()).hasSize(6);
    }

    @Test
    void conUnSoloJugadorLanzaError() {
        assertThatThrownBy(() -> generador.generar(torneoCon(1)))
                .isInstanceOf(IllegalArgumentException.class);
    }
}
