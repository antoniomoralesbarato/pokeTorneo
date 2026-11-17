package es.dam.torneos.web;

import es.dam.torneos.pokeapi.PokeApiService;
import es.dam.torneos.pokeapi.PokemonInfo;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/** Endpoint de administrador para consultar un Pokémon (lo usará la app JavaFX al armar equipos). */
@RestController
@RequestMapping("/api/admin/pokemon")
public class PokemonController {

    private final PokeApiService pokeApi;

    public PokemonController(PokeApiService pokeApi) {
        this.pokeApi = pokeApi;
    }

    @GetMapping("/{nombre}")
    public PokemonInfo obtener(@PathVariable String nombre) {
        return pokeApi.obtenerPokemon(nombre);
    }
}
