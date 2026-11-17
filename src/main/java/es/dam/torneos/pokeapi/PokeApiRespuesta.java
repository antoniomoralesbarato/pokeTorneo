package es.dam.torneos.pokeapi;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import java.util.List;

/**
 * Reflejo del JSON de GET https://pokeapi.co/api/v2/pokemon/{nombre}.
 * Solo se declaran los campos que nos interesan; el resto se ignora.
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public record PokeApiRespuesta(
        int id,
        String name,
        List<TipoSlot> types,
        List<HabilidadSlot> abilities,
        List<AtaqueSlot> moves,
        Sprites sprites) {

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record TipoSlot(Nombrado type) {
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record HabilidadSlot(Nombrado ability) {
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record AtaqueSlot(Nombrado move) {
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record Nombrado(String name) {
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record Sprites(@JsonProperty("front_default") String frontDefault) {
    }
}
