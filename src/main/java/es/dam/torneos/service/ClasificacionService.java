package es.dam.torneos.service;

import es.dam.torneos.clasificacion.CalculadoraClasificacion;
import es.dam.torneos.clasificacion.CalculadoraClasificacion.ResultadoPartido;
import es.dam.torneos.dto.ClasificacionDto;
import es.dam.torneos.error.RecursoNoEncontradoException;
import es.dam.torneos.model.Combate;
import es.dam.torneos.model.EstadoCombate;
import es.dam.torneos.model.Jugador;
import es.dam.torneos.model.Torneo;
import es.dam.torneos.repository.TorneoRepository;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Prepara la clasificación que ven los participantes a través del enlace público. */
@Service
public class ClasificacionService {

    private final TorneoRepository torneoRepository;

    public ClasificacionService(TorneoRepository torneoRepository) {
        this.torneoRepository = torneoRepository;
    }

    @Transactional(readOnly = true)
    public ClasificacionDto obtener(String codigo) {
        String codigoNormalizado = codigo == null ? "" : codigo.trim().toLowerCase(Locale.ROOT);
        Torneo torneo = torneoRepository.findByCodigoPublico(codigoNormalizado)
                .orElseThrow(() -> new RecursoNoEncontradoException(
                        "No existe ningún torneo con el código " + codigoNormalizado));

        Map<Long, String> jugadores = new LinkedHashMap<>();
        torneo.getJugadores().stream()
                .sorted(Comparator.comparing(Jugador::getId))
                .forEach(j -> jugadores.put(j.getId(), j.getNombre()));

        List<Combate> jugados = torneo.getCombates().stream()
                .filter(c -> c.getEstado() == EstadoCombate.FINALIZADO && c.getGanador() != null)
                .toList();
        List<ResultadoPartido> partidos = jugados.stream()
                .map(c -> new ResultadoPartido(
                        c.getJugador1().getId(), c.getJugador2().getId(), c.getGanador().getId()))
                .toList();

        int total = torneo.getCombates().size();
        return new ClasificacionDto(
                torneo.getNombre(),
                torneo.getCodigoPublico(),
                torneo.getFormato().name(),
                total,
                jugados.size(),
                total > 0 && jugados.size() == total,
                CalculadoraClasificacion.calcular(jugadores, partidos));
    }
}
