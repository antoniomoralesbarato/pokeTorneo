package es.dam.torneos.dto;

import java.util.List;

/** Respuesta con el torneo completo y los identificadores que necesita el cliente. */
public record TorneoDto(
        Long id,
        String nombre,
        String formato,
        String codigoPublico,
        List<JugadorDto> jugadores,
        List<CombateDto> combates) {

    public record JugadorDto(Long id, String nombre, List<PokemonDto> equipo) {
    }

    public record PokemonDto(Long id, String nombre, String objeto, String habilidad, List<String> ataques) {
    }

    public record CombateDto(
            Long id,
            int ronda,
            Long jugador1Id,
            String jugador1,
            Long jugador2Id,
            String jugador2,
            String estado,
            Long ganadorId) {
    }
}
