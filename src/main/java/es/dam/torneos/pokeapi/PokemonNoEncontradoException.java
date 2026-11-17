package es.dam.torneos.pokeapi;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

/** La PokéAPI no conoce ese Pokémon (responde 404). */
@ResponseStatus(HttpStatus.NOT_FOUND)
public class PokemonNoEncontradoException extends RuntimeException {

    public PokemonNoEncontradoException(String nombre) {
        super("No existe ningún Pokémon llamado '" + nombre + "'");
    }
}
