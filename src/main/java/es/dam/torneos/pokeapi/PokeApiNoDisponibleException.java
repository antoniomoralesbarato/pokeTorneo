package es.dam.torneos.pokeapi;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

/** No se pudo hablar con la PokéAPI (sin internet, caída, error 5xx, JSON raro...). */
@ResponseStatus(HttpStatus.BAD_GATEWAY)
public class PokeApiNoDisponibleException extends RuntimeException {

    public PokeApiNoDisponibleException(String mensaje, Throwable causa) {
        super(mensaje, causa);
    }

    public PokeApiNoDisponibleException(String mensaje) {
        super(mensaje);
    }
}
