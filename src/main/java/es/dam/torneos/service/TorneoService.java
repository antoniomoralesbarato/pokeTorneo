package es.dam.torneos.service;

import es.dam.torneos.dto.TorneoDto;
import es.dam.torneos.dto.TorneoRequest;
import es.dam.torneos.error.RecursoNoEncontradoException;
import es.dam.torneos.error.ReglaNegocioException;
import es.dam.torneos.formato.GeneradorEmparejamientos;
import es.dam.torneos.model.Combate;
import es.dam.torneos.model.Equipo;
import es.dam.torneos.model.FormatoTorneo;
import es.dam.torneos.model.Jugador;
import es.dam.torneos.model.PokemonEquipo;
import es.dam.torneos.model.Torneo;
import es.dam.torneos.pokeapi.PokeApiService;
import es.dam.torneos.pokeapi.PokemonInfo;
import es.dam.torneos.repository.TorneoRepository;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Crea torneos con sus jugadores y equipos, y genera los combates según el formato. */
@Service
public class TorneoService {

    private static final int MAX_POKEMON_POR_EQUIPO = 6;
    private static final int MAX_ATAQUES_POR_POKEMON = 4;

    private final TorneoRepository torneoRepository;
    private final GeneradorEmparejamientos generador;
    private final PokeApiService pokeApi;

    public TorneoService(TorneoRepository torneoRepository,
                         GeneradorEmparejamientos generador,
                         PokeApiService pokeApi) {
        this.torneoRepository = torneoRepository;
        this.generador = generador;
        this.pokeApi = pokeApi;
    }

    @Transactional
    public TorneoDto crear(TorneoRequest req) {
        if (req == null || req.nombre() == null || req.nombre().isBlank()) {
            throw new ReglaNegocioException("El torneo necesita un nombre");
        }
        if (req.jugadores() == null || req.jugadores().size() < 2) {
            throw new ReglaNegocioException("Un torneo necesita al menos 2 jugadores");
        }

        FormatoTorneo formato = req.formato() == null ? FormatoTorneo.LIGUILLA : req.formato();
        Torneo torneo = new Torneo(req.nombre().trim(), formato);

        Set<String> nombresVistos = new HashSet<>();
        for (TorneoRequest.JugadorRequest jr : req.jugadores()) {
            if (jr == null || jr.nombre() == null || jr.nombre().isBlank()) {
                throw new ReglaNegocioException("Todos los jugadores necesitan un nombre");
            }
            String nombre = jr.nombre().trim();
            if (!nombresVistos.add(nombre.toLowerCase(Locale.ROOT))) {
                throw new ReglaNegocioException("Jugador repetido: " + nombre);
            }
            Jugador jugador = new Jugador(nombre);
            jugador.setEquipo(construirEquipo(nombre, jr.equipo()));
            torneo.addJugador(jugador);
        }

        // Primero se guardan jugadores y equipos (así ya tienen id) y después los combates.
        torneoRepository.saveAndFlush(torneo);
        generador.generar(torneo);
        torneoRepository.saveAndFlush(torneo);

        return aDto(torneo);
    }

    @Transactional(readOnly = true)
    public TorneoDto obtener(Long id) {
        Torneo torneo = torneoRepository.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("No existe el torneo " + id));
        return aDto(torneo);
    }

    private Equipo construirEquipo(String jugador, List<TorneoRequest.PokemonRequest> pokemon) {
        if (pokemon == null || pokemon.isEmpty()) {
            throw new ReglaNegocioException(jugador + " necesita al menos 1 Pokémon en su equipo");
        }
        if (pokemon.size() > MAX_POKEMON_POR_EQUIPO) {
            throw new ReglaNegocioException(
                    "El equipo de " + jugador + " no puede tener más de " + MAX_POKEMON_POR_EQUIPO + " Pokémon");
        }

        Equipo equipo = new Equipo();
        Set<String> pokemonVistos = new HashSet<>();

        for (TorneoRequest.PokemonRequest pr : pokemon) {
            if (pr == null || pr.nombre() == null || pr.nombre().isBlank()) {
                throw new ReglaNegocioException("Hay un Pokémon sin nombre en el equipo de " + jugador);
            }

            List<String> ataques = pr.ataques() == null ? List.of()
                    : pr.ataques().stream().map(a -> a.trim().toLowerCase(Locale.ROOT)).toList();
            if (ataques.size() > MAX_ATAQUES_POR_POKEMON) {
                throw new ReglaNegocioException("Un Pokémon no puede llevar más de 4 ataques");
            }
            if (ataques.stream().distinct().count() != ataques.size()) {
                throw new ReglaNegocioException("Un Pokémon no puede llevar el mismo ataque dos veces");
            }

            // Comprueba en la PokéAPI que el Pokémon existe y que puede aprender esos ataques.
            PokemonInfo info = pokeApi.obtenerPokemon(pr.nombre());
            if (!pokemonVistos.add(info.nombre())) {
                throw new ReglaNegocioException(
                        "Pokémon repetido en el equipo de " + jugador + ": " + info.nombre());
            }
            for (String ataque : ataques) {
                if (!info.ataques().contains(ataque)) {
                    throw new ReglaNegocioException(
                            info.nombre() + " no puede aprender el ataque '" + ataque + "'");
                }
            }

            String habilidad = null;
            if (pr.habilidad() != null && !pr.habilidad().isBlank()) {
                habilidad = pr.habilidad().trim().toLowerCase(Locale.ROOT);
                if (!info.habilidades().contains(habilidad)) {
                    throw new ReglaNegocioException(
                            info.nombre() + " no tiene la habilidad '" + habilidad + "'");
                }
            }
            String objeto = (pr.objeto() == null || pr.objeto().isBlank()) ? null : pr.objeto().trim();

            equipo.addPokemon(new PokemonEquipo(info.nombre(), objeto, habilidad, ataques));
        }
        return equipo;
    }

    private TorneoDto aDto(Torneo t) {
        List<TorneoDto.JugadorDto> jugadores = t.getJugadores().stream()
                .sorted(Comparator.comparing(Jugador::getId))
                .map(j -> new TorneoDto.JugadorDto(
                        j.getId(),
                        j.getNombre(),
                        j.getEquipo() == null ? List.of() : j.getEquipo().getPokemon().stream()
                                .sorted(Comparator.comparing(PokemonEquipo::getId))
                                .map(p -> new TorneoDto.PokemonDto(
                                        p.getId(), p.getNombre(), p.getObjeto(), p.getHabilidad(),
                                        List.copyOf(p.getAtaques())))
                                .toList()))
                .toList();

        List<TorneoDto.CombateDto> combates = t.getCombates().stream()
                .sorted(Comparator.comparingInt(Combate::getRonda).thenComparing(Combate::getId))
                .map(c -> new TorneoDto.CombateDto(
                        c.getId(),
                        c.getRonda(),
                        c.getJugador1().getId(),
                        c.getJugador1().getNombre(),
                        c.getJugador2().getId(),
                        c.getJugador2().getNombre(),
                        c.getEstado().name(),
                        c.getGanador() == null ? null : c.getGanador().getId()))
                .toList();

        return new TorneoDto(t.getId(), t.getNombre(), t.getFormato().name(),
                t.getCodigoPublico(), jugadores, combates);
    }
}
