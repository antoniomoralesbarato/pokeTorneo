package es.dam.torneos.service;

import es.dam.torneos.dto.CombatePublicoDto;
import es.dam.torneos.dto.EquipoPublicoDto;
import es.dam.torneos.error.RecursoNoEncontradoException;
import es.dam.torneos.model.Combate;
import es.dam.torneos.model.Jugador;
import es.dam.torneos.model.PokemonCombate;
import es.dam.torneos.model.PokemonEquipo;
import es.dam.torneos.model.Torneo;
import es.dam.torneos.repository.TorneoRepository;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Datos de solo lectura que ven los participantes con el enlace del torneo. */
@Service
public class TorneoPublicoService {

    private final TorneoRepository torneoRepository;

    public TorneoPublicoService(TorneoRepository torneoRepository) {
        this.torneoRepository = torneoRepository;
    }

    /** Todos los combates del torneo, ordenados por ronda, con el detalle de los ya jugados. */
    @Transactional(readOnly = true)
    public List<CombatePublicoDto> combates(String codigo) {
        Torneo torneo = buscar(codigo);
        return torneo.getCombates().stream()
                .sorted(Comparator.comparingInt(Combate::getRonda).thenComparing(Combate::getId))
                .map(this::aDto)
                .toList();
    }

    /** Los equipos de todos los participantes. */
    @Transactional(readOnly = true)
    public List<EquipoPublicoDto> equipos(String codigo) {
        Torneo torneo = buscar(codigo);
        return torneo.getJugadores().stream()
                .sorted(Comparator.comparing(Jugador::getId))
                .map(j -> new EquipoPublicoDto(
                        j.getNombre(),
                        j.getEquipo() == null
                                ? List.<EquipoPublicoDto.PokemonDeEquipo>of()
                                : j.getEquipo().getPokemon().stream()
                                        .sorted(Comparator.comparing(PokemonEquipo::getId))
                                        .map(p -> new EquipoPublicoDto.PokemonDeEquipo(
                                                p.getNombre(), p.getObjeto(), p.getHabilidad(),
                                                List.copyOf(p.getAtaques())))
                                        .toList()))
                .toList();
    }

    private CombatePublicoDto aDto(Combate c) {
        List<CombatePublicoDto.PokemonUsado> usados = c.getDetalle().stream()
                .sorted(Comparator.comparing(PokemonCombate::getId))
                .map(pc -> new CombatePublicoDto.PokemonUsado(
                        pc.getPokemonEquipo().getEquipo().getJugador().getNombre(),
                        pc.getPokemonEquipo().getNombre(),
                        List.copyOf(pc.getAtaques())))
                .toList();

        return new CombatePublicoDto(
                c.getRonda(),
                c.getJugador1().getNombre(),
                c.getJugador2().getNombre(),
                c.getEstado().name(),
                c.getGanador() == null ? null : c.getGanador().getNombre(),
                c.getTurnos(),
                usados);
    }

    private Torneo buscar(String codigo) {
        String normalizado = codigo == null ? "" : codigo.trim().toLowerCase(Locale.ROOT);
        return torneoRepository.findByCodigoPublico(normalizado)
                .orElseThrow(() -> new RecursoNoEncontradoException(
                        "No existe ningún torneo con el código " + normalizado));
    }
}
