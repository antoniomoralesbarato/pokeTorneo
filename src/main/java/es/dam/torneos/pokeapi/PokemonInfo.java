package es.dam.torneos.pokeapi;

import java.util.List;

/**
 * Datos de un Pokémon que usa la aplicación (ya simplificados a partir del JSON de la PokéAPI).
 *
 * @param id          número de la Pokédex (garchomp = 445)
 * @param nombre      nombre en minúsculas, tal y como lo usa la PokéAPI
 * @param tipos       p. ej. ["dragon", "ground"]
 * @param habilidades p. ej. ["sand-veil", "rough-skin"]
 * @param ataques     todos los ataques que puede aprender, ordenados alfabéticamente
 * @param sprite      URL de la imagen frontal (puede ser null)
 */
public record PokemonInfo(
        int id,
        String nombre,
        List<String> tipos,
        List<String> habilidades,
        List<String> ataques,
        String sprite) {
}
