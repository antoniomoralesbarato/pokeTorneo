package es.dam.torneos.web;

import es.dam.torneos.dto.ClasificacionDto;
import es.dam.torneos.dto.CombatePublicoDto;
import es.dam.torneos.dto.EquipoPublicoDto;
import es.dam.torneos.service.ClasificacionService;
import es.dam.torneos.service.TorneoPublicoService;
import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Endpoints públicos de SOLO LECTURA para los participantes (no piden login).
 * SecurityConfig permite únicamente GET en /api/torneo/**; cualquier otro método exige administrador.
 */
@RestController
@RequestMapping("/api/torneo")
public class TorneoPublicoController {

    private final ClasificacionService clasificacionService;
    private final TorneoPublicoService torneoPublicoService;

    public TorneoPublicoController(ClasificacionService clasificacionService,
                                   TorneoPublicoService torneoPublicoService) {
        this.clasificacionService = clasificacionService;
        this.torneoPublicoService = torneoPublicoService;
    }

    @GetMapping("/{codigo}/clasificacion")
    public ClasificacionDto clasificacion(@PathVariable String codigo) {
        return clasificacionService.obtener(codigo);
    }

    @GetMapping("/{codigo}/combates")
    public List<CombatePublicoDto> combates(@PathVariable String codigo) {
        return torneoPublicoService.combates(codigo);
    }

    @GetMapping("/{codigo}/equipos")
    public List<EquipoPublicoDto> equipos(@PathVariable String codigo) {
        return torneoPublicoService.equipos(codigo);
    }
}
