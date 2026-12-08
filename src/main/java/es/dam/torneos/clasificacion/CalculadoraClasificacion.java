package es.dam.torneos.clasificacion;

import es.dam.torneos.dto.ClasificacionDto;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;

/**
 * Calcula la clasificación de una liguilla. Es lógica pura (sin Spring ni base de datos),
 * por eso se puede probar con tests unitarios.
 *
 * Reglas:
 *  1. Victoria = 3 puntos, derrota = 0 (no hay empates en un combate Pokémon).
 *  2. Si varios jugadores empatan a puntos, queda por delante quien más combates haya ganado
 *     contra los demás jugadores empatados (enfrentamiento directo).
 *  3. Si aun así siguen empatados (p. ej. A gana a B, B a C y C a A), se ordenan por nombre.
 *
 * Las posiciones son siempre 1, 2, 3... sin repetir.
 */
public final class CalculadoraClasificacion {

    public static final int PUNTOS_VICTORIA = 3;

    /** Un combate ya jugado. */
    public record ResultadoPartido(Long jugador1Id, Long jugador2Id, Long ganadorId) {
    }

    private CalculadoraClasificacion() {
    }

    /**
     * @param jugadores id -> nombre de todos los jugadores del torneo (también los que no han jugado)
     * @param partidos  solo los combates ya finalizados
     */
    public static List<ClasificacionDto.Fila> calcular(Map<Long, String> jugadores,
                                                       List<ResultadoPartido> partidos) {
        Map<Long, Integer> ganados = new HashMap<>();
        Map<Long, Integer> perdidos = new HashMap<>();
        for (Long id : jugadores.keySet()) {
            ganados.put(id, 0);
            perdidos.put(id, 0);
        }
        for (ResultadoPartido p : partidos) {
            Long perdedor = p.ganadorId().equals(p.jugador1Id()) ? p.jugador2Id() : p.jugador1Id();
            ganados.merge(p.ganadorId(), 1, Integer::sum);
            perdidos.merge(perdedor, 1, Integer::sum);
        }

        // Grupos de jugadores con los mismos puntos, del grupo con más puntos al que menos
        Map<Integer, List<Long>> grupos = new TreeMap<>(Comparator.reverseOrder());
        for (Long id : jugadores.keySet()) {
            int puntos = ganados.get(id) * PUNTOS_VICTORIA;
            grupos.computeIfAbsent(puntos, k -> new ArrayList<>()).add(id);
        }

        List<ClasificacionDto.Fila> filas = new ArrayList<>();
        int posicion = 1;
        for (List<Long> grupo : grupos.values()) {
            for (Long id : ordenarGrupo(grupo, jugadores, partidos)) {
                int g = ganados.get(id);
                int p = perdidos.get(id);
                filas.add(new ClasificacionDto.Fila(posicion++, jugadores.get(id), g + p, g, p,
                        g * PUNTOS_VICTORIA));
            }
        }
        return filas;
    }

    /** Desempata un grupo con los mismos puntos: enfrentamientos directos y, si no, nombre. */
    private static List<Long> ordenarGrupo(List<Long> grupo, Map<Long, String> jugadores,
                                           List<ResultadoPartido> partidos) {
        if (grupo.size() == 1) {
            return grupo;
        }

        Set<Long> miembros = new HashSet<>(grupo);
        Map<Long, Integer> victoriasDirectas = new HashMap<>();
        for (Long id : grupo) {
            victoriasDirectas.put(id, 0);
        }
        for (ResultadoPartido p : partidos) {
            if (miembros.contains(p.jugador1Id()) && miembros.contains(p.jugador2Id())) {
                victoriasDirectas.merge(p.ganadorId(), 1, Integer::sum);
            }
        }

        List<Long> ordenado = new ArrayList<>(grupo);
        ordenado.sort(Comparator
                .<Long, Integer>comparing(victoriasDirectas::get).reversed()
                .thenComparing(id -> jugadores.get(id).toLowerCase(Locale.ROOT)));
        return ordenado;
    }
}
