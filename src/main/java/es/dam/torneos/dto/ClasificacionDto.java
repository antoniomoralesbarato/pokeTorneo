package es.dam.torneos.dto;

import java.util.List;

/** Lo que ven los participantes con el enlace público: solo nombres y números, sin ids internos. */
public record ClasificacionDto(
        String torneo,
        String codigo,
        String formato,
        int combatesTotales,
        int combatesJugados,
        boolean finalizado,
        List<Fila> clasificacion) {

    public record Fila(int posicion, String jugador, int jugados, int ganados, int perdidos, int puntos) {
    }
}
