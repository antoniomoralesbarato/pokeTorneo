package es.dam.torneos.dto;

import java.util.List;

/**
 * Cuerpo de POST /api/admin/combates/{id}/resultado. Ejemplo:
 * {"ganadorId":1,"turnos":5,"pokemon":[
 *   {"pokemonEquipoId":10,"ataques":["earthquake","outrage"]},
 *   {"pokemonEquipoId":14,"ataques":["brave-bird"]}]}
 */
public record ResultadoCombateRequest(Long ganadorId, Integer turnos, List<PokemonUsado> pokemon) {

    public record PokemonUsado(Long pokemonEquipoId, List<String> ataques) {
    }
}
