package es.dam.torneos.dto;

public record ResultadoCombateDto(
        Long combateId,
        String estado,
        Long ganadorId,
        String ganador,
        Integer turnos,
        int pokemonRegistrados) {
}
