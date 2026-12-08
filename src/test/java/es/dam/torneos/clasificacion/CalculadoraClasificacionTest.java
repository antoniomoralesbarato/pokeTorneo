package es.dam.torneos.clasificacion;

import static org.assertj.core.api.Assertions.assertThat;

import es.dam.torneos.clasificacion.CalculadoraClasificacion.ResultadoPartido;
import es.dam.torneos.dto.ClasificacionDto;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;

/** Test unitario puro: no usa Spring ni base de datos. */
class CalculadoraClasificacionTest {

    private Map<Long, String> jugadores(String... nombres) {
        Map<Long, String> mapa = new LinkedHashMap<>();
        long id = 1;
        for (String nombre : nombres) {
            mapa.put(id++, nombre);
        }
        return mapa;
    }

    /** Gana el jugador {@code ganador} un combate contra {@code perdedor}. */
    private ResultadoPartido gana(long ganador, long perdedor) {
        return new ResultadoPartido(ganador, perdedor, ganador);
    }

    private List<String> nombres(List<ClasificacionDto.Fila> filas) {
        return filas.stream().map(ClasificacionDto.Fila::jugador).toList();
    }

    @Test
    void sinCombatesJugadosTodosTienenCeroPuntosYSeOrdenanPorNombre() {
        var filas = CalculadoraClasificacion.calcular(jugadores("Luis", "Ana", "Marta"), List.of());

        assertThat(nombres(filas)).containsExactly("Ana", "Luis", "Marta");
        assertThat(filas).allSatisfy(f -> {
            assertThat(f.puntos()).isZero();
            assertThat(f.jugados()).isZero();
        });
    }

    @Test
    void ganarUnCombateDaTresPuntosYPrimerPuesto() {
        // Ana (1) gana a Luis (2)
        var filas = CalculadoraClasificacion.calcular(jugadores("Ana", "Luis"), List.of(gana(1, 2)));

        assertThat(filas.get(0)).isEqualTo(new ClasificacionDto.Fila(1, "Ana", 1, 1, 0, 3));
        assertThat(filas.get(1)).isEqualTo(new ClasificacionDto.Fila(2, "Luis", 1, 0, 1, 0));
    }

    @Test
    void ordenaPorPuntosDeMayorAMenor() {
        // Ana (1), Luis (2), Marta (3): Marta gana 2, Luis gana 1, Ana pierde las dos
        var filas = CalculadoraClasificacion.calcular(jugadores("Ana", "Luis", "Marta"),
                List.of(gana(3, 1), gana(3, 2), gana(2, 1)));

        assertThat(nombres(filas)).containsExactly("Marta", "Luis", "Ana");
        assertThat(filas).extracting(ClasificacionDto.Fila::puntos).containsExactly(6, 3, 0);
        assertThat(filas).extracting(ClasificacionDto.Fila::posicion).containsExactly(1, 2, 3);
    }

    @Test
    void anteUnEmpateAPuntosGanaElQueVencioAlOtroEnElEnfrentamientoDirecto() {
        // Zoe (1), Bea (2), Cid (3), Dan (4).
        // Zoe y Bea acaban con 2 victorias; Zoe ganó el combate entre ambas.
        // Por orden alfabético saldría Bea antes que Zoe: el desempate directo lo cambia.
        var filas = CalculadoraClasificacion.calcular(jugadores("Zoe", "Bea", "Cid", "Dan"), List.of(
                gana(1, 2), gana(1, 3), gana(4, 1),   // Zoe: 2 victorias, pierde con Dan
                gana(2, 3), gana(2, 4),               // Bea: 2 victorias, pierde con Zoe
                gana(3, 4)));                         // Cid: 1 victoria; Dan: 1 victoria

        assertThat(nombres(filas)).containsExactly("Zoe", "Bea", "Cid", "Dan");
        assertThat(filas).extracting(ClasificacionDto.Fila::puntos).containsExactly(6, 6, 3, 3);
    }

    @Test
    void siElEmpateNoSeResuelveSeOrdenaPorNombre() {
        // Ciclo: Ana gana a Luis, Luis gana a Marta, Marta gana a Ana -> todos 3 puntos
        var filas = CalculadoraClasificacion.calcular(jugadores("Marta", "Ana", "Luis"),
                List.of(gana(2, 3), gana(3, 1), gana(1, 2)));
        // ids: Marta=1, Ana=2, Luis=3 -> Ana>Luis, Luis>Marta, Marta>Ana

        assertThat(nombres(filas)).containsExactly("Ana", "Luis", "Marta");
        assertThat(filas).allSatisfy(f -> assertThat(f.puntos()).isEqualTo(3));
        assertThat(filas).extracting(ClasificacionDto.Fila::posicion).containsExactly(1, 2, 3);
    }

    @Test
    void cuentaBienJugadosGanadosYPerdidos() {
        var filas = CalculadoraClasificacion.calcular(jugadores("Ana", "Luis", "Marta"),
                List.of(gana(1, 2), gana(3, 1)));

        var ana = filas.stream().filter(f -> f.jugador().equals("Ana")).findFirst().orElseThrow();
        assertThat(ana.jugados()).isEqualTo(2);
        assertThat(ana.ganados()).isEqualTo(1);
        assertThat(ana.perdidos()).isEqualTo(1);
        assertThat(ana.puntos()).isEqualTo(3);
    }

    @Test
    void elGanadorSeIdentificaAunqueSeaElSegundoJugadorDelCombate() {
        // Combate Ana (1) vs Luis (2) ganado por Luis
        var filas = CalculadoraClasificacion.calcular(jugadores("Ana", "Luis"),
                List.of(new ResultadoPartido(1L, 2L, 2L)));

        assertThat(filas.get(0).jugador()).isEqualTo("Luis");
        assertThat(filas.get(0).puntos()).isEqualTo(3);
    }
}
