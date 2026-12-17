package es.dam.torneos.dto;

import java.util.List;

/** Equipo de un participante, visible públicamente. */
public record EquipoPublicoDto(String jugador, List<PokemonDeEquipo> pokemon) {

    public record PokemonDeEquipo(String nombre, String objeto, String habilidad, List<String> ataques) {
    }
}
