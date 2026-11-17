package es.dam.torneos.service;

import es.dam.torneos.dto.ResultadoCombateDto;
import es.dam.torneos.dto.ResultadoCombateRequest;
import es.dam.torneos.error.ConflictoException;
import es.dam.torneos.error.RecursoNoEncontradoException;
import es.dam.torneos.error.ReglaNegocioException;
import es.dam.torneos.model.Combate;
import es.dam.torneos.model.EstadoCombate;
import es.dam.torneos.model.Jugador;
import es.dam.torneos.model.PokemonCombate;
import es.dam.torneos.model.PokemonEquipo;
import es.dam.torneos.repository.CombateRepository;
import es.dam.torneos.repository.PokemonEquipoRepository;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Registra el resultado de un combate. Primero se valida todo y solo después se modifica
 * nada: si alguna regla falla, el combate queda exactamente como estaba.
 */
@Service
public class ResultadoCombateService {

    private static final int MAX_ATAQUES_POR_POKEMON = 4;

    private final CombateRepository combateRepository;
    private final PokemonEquipoRepository pokemonEquipoRepository;

    public ResultadoCombateService(CombateRepository combateRepository,
                                   PokemonEquipoRepository pokemonEquipoRepository) {
        this.combateRepository = combateRepository;
        this.pokemonEquipoRepository = pokemonEquipoRepository;
    }

    @Transactional
    public ResultadoCombateDto registrar(Long combateId, ResultadoCombateRequest req) {
        Combate combate = combateRepository.findById(combateId)
                .orElseThrow(() -> new RecursoNoEncontradoException("No existe el combate " + combateId));

        if (combate.getEstado() == EstadoCombate.FINALIZADO) {
            throw new ConflictoException("El combate " + combateId + " ya tiene resultado registrado");
        }
        if (req == null || req.ganadorId() == null) {
            throw new ReglaNegocioException("Hay que indicar el ganador del combate");
        }

        Jugador jugador1 = combate.getJugador1();
        Jugador jugador2 = combate.getJugador2();
        Jugador ganador;
        if (req.ganadorId().equals(jugador1.getId())) {
            ganador = jugador1;
        } else if (req.ganadorId().equals(jugador2.getId())) {
            ganador = jugador2;
        } else {
            throw new ReglaNegocioException("El ganador debe ser uno de los dos jugadores del combate");
        }

        if (req.turnos() == null || req.turnos() < 1) {
            throw new ReglaNegocioException("Los turnos deben ser un número mayor que 0");
        }

        List<PokemonCombate> detalle = validarPokemonUsados(jugador1, jugador2, req.pokemon());

        // A partir de aquí todo es válido: ahora sí se modifica el combate.
        combate.setGanador(ganador);
        combate.setTurnos(req.turnos());
        combate.setEstado(EstadoCombate.FINALIZADO);
        detalle.forEach(combate::addDetalle);

        return new ResultadoCombateDto(combate.getId(), combate.getEstado().name(),
                ganador.getId(), ganador.getNombre(), combate.getTurnos(), detalle.size());
    }

    private List<PokemonCombate> validarPokemonUsados(Jugador jugador1, Jugador jugador2,
                                                      List<ResultadoCombateRequest.PokemonUsado> usados) {
        List<PokemonCombate> detalle = new ArrayList<>();
        if (usados == null) {
            return detalle;
        }

        Set<Long> yaIndicados = new HashSet<>();
        for (ResultadoCombateRequest.PokemonUsado usado : usados) {
            if (usado == null || usado.pokemonEquipoId() == null) {
                throw new ReglaNegocioException("Cada Pokémon usado necesita su pokemonEquipoId");
            }
            if (!yaIndicados.add(usado.pokemonEquipoId())) {
                throw new ReglaNegocioException("El Pokémon " + usado.pokemonEquipoId() + " está repetido");
            }

            List<String> ataques = usado.ataques() == null ? List.of()
                    : usado.ataques().stream().map(a -> a.trim().toLowerCase(Locale.ROOT)).toList();
            if (ataques.size() > MAX_ATAQUES_POR_POKEMON) {
                throw new ReglaNegocioException("Un Pokémon no puede llevar más de 4 ataques");
            }
            if (ataques.stream().distinct().count() != ataques.size()) {
                throw new ReglaNegocioException("Un Pokémon no puede usar el mismo ataque dos veces en la lista");
            }

            PokemonEquipo pokemon = pokemonEquipoRepository.findById(usado.pokemonEquipoId())
                    .orElseThrow(() -> new ReglaNegocioException(
                            "No existe el Pokémon de equipo " + usado.pokemonEquipoId()));

            Long duenoId = pokemon.getEquipo().getJugador().getId();
            if (!duenoId.equals(jugador1.getId()) && !duenoId.equals(jugador2.getId())) {
                throw new ReglaNegocioException("El Pokémon " + pokemon.getNombre()
                        + " no pertenece a ninguno de los jugadores de este combate");
            }

            for (String ataque : ataques) {
                if (!pokemon.getAtaques().contains(ataque)) {
                    throw new ReglaNegocioException(pokemon.getNombre()
                            + " no lleva el ataque '" + ataque + "' en su equipo");
                }
            }

            detalle.add(new PokemonCombate(pokemon, ataques));
        }
        return detalle;
    }
}
