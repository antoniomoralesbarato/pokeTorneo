package es.dam.torneos.web;

import es.dam.torneos.dto.ClasificacionDto;
import es.dam.torneos.service.ClasificacionService;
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

    public TorneoPublicoController(ClasificacionService clasificacionService) {
        this.clasificacionService = clasificacionService;
    }

    @GetMapping("/{codigo}/clasificacion")
    public ClasificacionDto clasificacion(@PathVariable String codigo) {
        return clasificacionService.obtener(codigo);
    }
}
