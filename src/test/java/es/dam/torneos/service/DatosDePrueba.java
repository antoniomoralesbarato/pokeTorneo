package es.dam.torneos.service;

import static org.mockito.Mockito.when;

import es.dam.torneos.dto.TorneoRequest;
import es.dam.torneos.pokeapi.PokeApiService;
import es.dam.torneos.pokeapi.PokemonInfo;
import java.util.List;

/** Datos y ayudas comunes a los tests: así no hace falta internet ni la PokéAPI real. */
public final class DatosDePrueba {

    public static final PokemonInfo GARCHOMP = new PokemonInfo(445, "garchomp",
            List.of("dragon", "ground"),
            List.of("sand-veil", "rough-skin"),
            List.of("dragon-claw", "earthquake", "outrage", "stone-edge", "swords-dance"),
            null);

    public static final PokemonInfo CORVIKNIGHT = new PokemonInfo(823, "corviknight",
            List.of("flying", "steel"),
            List.of("pressure", "unnerve", "mirror-armor"),
            List.of("body-press", "brave-bird", "iron-defense", "roost", "u-turn"),
            null);

    public static final PokemonInfo PIKACHU = new PokemonInfo(25, "pikachu",
            List.of("electric"),
            List.of("static", "lightning-rod"),
            List.of("iron-tail", "quick-attack", "surf", "thunderbolt", "volt-tackle"),
            null);

    private DatosDePrueba() {
    }

    /** Configura el servicio simulado de la PokéAPI con los tres Pokémon de prueba. */
    public static void preparar(PokeApiService pokeApi) {
        when(pokeApi.obtenerPokemon("garchomp")).thenReturn(GARCHOMP);
        when(pokeApi.obtenerPokemon("corviknight")).thenReturn(CORVIKNIGHT);
        when(pokeApi.obtenerPokemon("pikachu")).thenReturn(PIKACHU);
    }

    public static TorneoRequest.PokemonRequest pokemon(String nombre, String... ataques) {
        return new TorneoRequest.PokemonRequest(nombre, null, null, List.of(ataques));
    }

    public static TorneoRequest.JugadorRequest jugador(String nombre, TorneoRequest.PokemonRequest... equipo) {
        return new TorneoRequest.JugadorRequest(nombre, List.of(equipo));
    }

    public static TorneoRequest torneo(String nombre, TorneoRequest.JugadorRequest... jugadores) {
        return new TorneoRequest(nombre, null, List.of(jugadores));
    }
}
