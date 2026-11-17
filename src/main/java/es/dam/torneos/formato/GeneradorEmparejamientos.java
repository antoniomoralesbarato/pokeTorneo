package es.dam.torneos.formato;

import es.dam.torneos.model.Combate;
import es.dam.torneos.model.FormatoTorneo;
import es.dam.torneos.model.Torneo;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import org.springframework.stereotype.Service;

/** Elige la estrategia según el formato del torneo y le añade los combates generados. */
@Service
public class GeneradorEmparejamientos {

    private final Map<FormatoTorneo, FormatoStrategy> estrategias = new EnumMap<>(FormatoTorneo.class);

    /** Spring inyecta aquí todas las estrategias que existan (hoy solo la liguilla). */
    public GeneradorEmparejamientos(List<FormatoStrategy> lista) {
        for (FormatoStrategy estrategia : lista) {
            estrategias.put(estrategia.formato(), estrategia);
        }
    }

    /**
     * Genera los combates del torneo y los añade a él (todavía sin guardar en la base de datos).
     *
     * @throws IllegalStateException    si el torneo ya tiene combates o su formato no está soportado
     * @throws IllegalArgumentException si no hay jugadores suficientes
     */
    public List<Combate> generar(Torneo torneo) {
        if (!torneo.getCombates().isEmpty()) {
            throw new IllegalStateException("El torneo ya tiene los combates generados");
        }
        FormatoStrategy estrategia = estrategias.get(torneo.getFormato());
        if (estrategia == null) {
            throw new IllegalStateException("Formato no soportado: " + torneo.getFormato());
        }
        List<Combate> combates = estrategia.generarCombates(torneo.getJugadores());
        combates.forEach(torneo::addCombate);
        return combates;
    }
}
