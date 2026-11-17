package es.dam.torneos.pokeapi;

import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

/**
 * Consulta la PokéAPI (REST + JSON) para obtener tipos, habilidades y ataques de un Pokémon.
 * Guarda en memoria los Pokémon ya consultados para no repetir llamadas.
 */
@Service
public class PokeApiService {

    private final RestClient restClient;
    private final Map<String, PokemonInfo> cache = new ConcurrentHashMap<>();

    public PokeApiService(RestClient.Builder builder,
                          @Value("${pokeapi.url:https://pokeapi.co/api/v2}") String baseUrl) {
        this.restClient = builder.baseUrl(baseUrl).build();
    }

    /**
     * @param nombre nombre del Pokémon, p. ej. "garchomp" o "Mr Mime" (se normaliza)
     * @throws IllegalArgumentException     si el nombre está vacío
     * @throws PokemonNoEncontradoException si la PokéAPI no lo conoce
     * @throws PokeApiNoDisponibleException si no se pudo contactar con la PokéAPI
     */
    public PokemonInfo obtenerPokemon(String nombre) {
        String clave = normalizar(nombre);

        PokemonInfo enCache = cache.get(clave);
        if (enCache != null) {
            return enCache;
        }

        PokeApiRespuesta respuesta;
        try {
            respuesta = restClient.get()
                    .uri("/pokemon/{nombre}", clave)
                    .retrieve()
                    .body(PokeApiRespuesta.class);
        } catch (HttpClientErrorException.NotFound e) {
            throw new PokemonNoEncontradoException(clave);
        } catch (RestClientException e) {
            throw new PokeApiNoDisponibleException("No se pudo consultar la PokéAPI: " + e.getMessage(), e);
        }

        if (respuesta == null || respuesta.name() == null) {
            throw new PokeApiNoDisponibleException("La PokéAPI devolvió una respuesta vacía para '" + clave + "'");
        }

        PokemonInfo info = convertir(respuesta);
        cache.put(clave, info);
        return info;
    }

    static String normalizar(String nombre) {
        if (nombre == null || nombre.isBlank()) {
            throw new IllegalArgumentException("El nombre del Pokémon no puede estar vacío");
        }
        return nombre.trim().toLowerCase(Locale.ROOT).replace(' ', '-');
    }

    private PokemonInfo convertir(PokeApiRespuesta r) {
        List<String> tipos = r.types() == null ? List.of()
                : r.types().stream().map(t -> t.type().name()).toList();
        List<String> habilidades = r.abilities() == null ? List.of()
                : r.abilities().stream().map(h -> h.ability().name()).toList();
        List<String> ataques = r.moves() == null ? List.of()
                : r.moves().stream().map(m -> m.move().name()).sorted().toList();
        String sprite = r.sprites() == null ? null : r.sprites().frontDefault();

        return new PokemonInfo(r.id(), r.name(), tipos, habilidades, ataques, sprite);
    }
}
