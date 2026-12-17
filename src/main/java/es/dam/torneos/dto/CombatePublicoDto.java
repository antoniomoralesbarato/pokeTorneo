package es.dam.torneos.dto;

import java.util.List;

/** Combate tal y como lo ven los participantes: nombres y números, sin ids internos. */
public record CombatePublicoDto(
        int ronda,
        String jugador1,
        String jugador2,
        String estado,
        String ganador,
        Integer turnos,
        List<PokemonUsado> pokemon) {

    /** Un Pokémon que participó en el combate y los ataques que usó. */
    public record PokemonUsado(String jugador, String pokemon, List<String> ataques) {
    }
}
