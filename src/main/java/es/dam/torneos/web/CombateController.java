package es.dam.torneos.web;

import es.dam.torneos.dto.ResultadoCombateDto;
import es.dam.torneos.dto.ResultadoCombateRequest;
import es.dam.torneos.service.ResultadoCombateService;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/admin/combates")
public class CombateController {

    private final ResultadoCombateService resultadoService;

    public CombateController(ResultadoCombateService resultadoService) {
        this.resultadoService = resultadoService;
    }

    @PostMapping("/{id}/resultado")
    public ResultadoCombateDto registrar(@PathVariable Long id, @RequestBody ResultadoCombateRequest peticion) {
        return resultadoService.registrar(id, peticion);
    }
}
