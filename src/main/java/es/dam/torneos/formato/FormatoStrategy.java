package es.dam.torneos.formato;

import es.dam.torneos.model.Combate;
import es.dam.torneos.model.FormatoTorneo;
import es.dam.torneos.model.Jugador;
import java.util.List;

/**
 * Patrón Strategy: cada formato de torneo (liguilla, eliminación, suizo...) es una clase
 * que sabe generar los combates a partir de los jugadores. Añadir un formato nuevo
 * es crear otra clase que implemente esta interfaz, sin tocar el resto del código.
 */
public interface FormatoStrategy {

    /** Formato del que se encarga esta estrategia. */
    FormatoTorneo formato();

    /**
     * Genera los combates del torneo (sin guardarlos).
     *
     * @throws IllegalArgumentException si hay menos de 2 jugadores
     */
    List<Combate> generarCombates(List<Jugador> jugadores);
}
