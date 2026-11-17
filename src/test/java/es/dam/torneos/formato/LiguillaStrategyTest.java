package es.dam.torneos.formato;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import es.dam.torneos.model.Combate;
import es.dam.torneos.model.Jugador;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;
import org.junit.jupiter.api.Test;

/** Test unitario puro: no usa Spring ni base de datos. */
class LiguillaStrategyTest {

    private final LiguillaStrategy liguilla = new LiguillaStrategy();

    private List<Jugador> jugadores(int n) {
        List<Jugador> lista = new ArrayList<>();
        for (int i = 1; i <= n; i++) {
            lista.add(new Jugador("J" + i));
        }
        return lista;
    }

    private String pareja(Combate c) {
        String a = c.getJugador1().getNombre();
        String b = c.getJugador2().getNombre();
        return a.compareTo(b) < 0 ? a + "-" + b : b + "-" + a;
    }

    @Test
    void cuatroJugadoresGeneranSeisCombatesSinRepetidos() {
        List<Combate> combates = liguilla.generarCombates(jugadores(4));

        assertThat(combates).hasSize(6);
        Set<String> parejas = new HashSet<>();
        combates.forEach(c -> parejas.add(pareja(c)));
        assertThat(parejas).hasSize(6);
    }

    @Test
    void cuatroJugadoresSeReparteEnTresRondasDeDosCombates() {
        List<Combate> combates = liguilla.generarCombates(jugadores(4));

        Map<Integer, Long> porRonda = combates.stream()
                .collect(Collectors.groupingBy(Combate::getRonda, Collectors.counting()));
        assertThat(porRonda).containsOnlyKeys(1, 2, 3);
        assertThat(porRonda.values()).containsOnly(2L);
    }

    @Test
    void ningunJugadorJuegaDosVecesEnLaMismaRonda() {
        List<Combate> combates = liguilla.generarCombates(jugadores(6));

        Map<Integer, List<Combate>> porRonda = combates.stream()
                .collect(Collectors.groupingBy(Combate::getRonda));
        porRonda.forEach((ronda, lista) -> {
            List<String> nombres = new ArrayList<>();
            lista.forEach(c -> {
                nombres.add(c.getJugador1().getNombre());
                nombres.add(c.getJugador2().getNombre());
            });
            assertThat(nombres).doesNotHaveDuplicates();
        });
    }

    @Test
    void cadaJugadorJuegaContraTodosLosDemas() {
        int n = 5;
        List<Combate> combates = liguilla.generarCombates(jugadores(n));

        Map<String, Long> combatesPorJugador = new java.util.HashMap<>();
        combates.forEach(c -> {
            combatesPorJugador.merge(c.getJugador1().getNombre(), 1L, Long::sum);
            combatesPorJugador.merge(c.getJugador2().getNombre(), 1L, Long::sum);
        });
        assertThat(combatesPorJugador).hasSize(n);
        assertThat(combatesPorJugador.values()).containsOnly((long) (n - 1));
    }

    @Test
    void conNumeroImparDeJugadoresTambienFunciona() {
        List<Combate> combates = liguilla.generarCombates(jugadores(3));

        assertThat(combates).hasSize(3);
        assertThat(combates.stream().map(this::pareja).collect(Collectors.toSet())).hasSize(3);
    }

    @Test
    void ochoJugadoresGeneranVeintiochoCombates() {
        assertThat(liguilla.generarCombates(jugadores(8))).hasSize(28);
    }

    @Test
    void dosJugadoresGeneranUnCombate() {
        assertThat(liguilla.generarCombates(jugadores(2))).hasSize(1);
    }

    @Test
    void conMenosDeDosJugadoresLanzaError() {
        assertThatThrownBy(() -> liguilla.generarCombates(jugadores(1)))
                .isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> liguilla.generarCombates(List.of()))
                .isInstanceOf(IllegalArgumentException.class);
    }
}
