package es.dam.torneos.web;

import es.dam.torneos.dto.TorneoDto;
import es.dam.torneos.dto.TorneoRequest;
import es.dam.torneos.service.TorneoService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

/** Endpoints de administrador para crear y consultar torneos. */
@RestController
@RequestMapping("/api/admin/torneos")
public class TorneoAdminController {

    private final TorneoService torneoService;

    public TorneoAdminController(TorneoService torneoService) {
        this.torneoService = torneoService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public TorneoDto crear(@RequestBody TorneoRequest peticion) {
        return torneoService.crear(peticion);
    }

    @GetMapping("/{id}")
    public TorneoDto obtener(@PathVariable Long id) {
        return torneoService.obtener(id);
    }
}
