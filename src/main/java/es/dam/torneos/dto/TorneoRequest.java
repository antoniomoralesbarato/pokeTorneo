package es.dam.torneos.dto;

import es.dam.torneos.model.FormatoTorneo;
import java.util.List;

/**
 * Cuerpo de POST /api/admin/torneos. Ejemplo:
 * {"nombre":"Liga Otoño DAM","jugadores":[
 *   {"nombre":"Ana","equipo":[{"nombre":"garchomp","objeto":"Banda Elegida","habilidad":"rough-skin",
 *                              "ataques":["earthquake","outrage"]}]},
 *   {"nombre":"Luis","equipo":[{"nombre":"corviknight","ataques":["brave-bird","roost"]}]}]}
 */
public record TorneoRequest(String nombre, FormatoTorneo formato, List<JugadorRequest> jugadores) {

    public record JugadorRequest(String nombre, List<PokemonRequest> equipo) {
    }

    public record PokemonRequest(String nombre, String objeto, String habilidad, List<String> ataques) {
    }
}
