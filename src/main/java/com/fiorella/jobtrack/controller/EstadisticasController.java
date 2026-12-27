package com.fiorella.jobtrack.controller;

import com.fiorella.jobtrack.dto.EmpresaConteo;
import com.fiorella.jobtrack.dto.EstadisticasResumen;
import com.fiorella.jobtrack.dto.TecnologiaDemanda;
import com.fiorella.jobtrack.dto.TecnologiaSalario;
import com.fiorella.jobtrack.service.EstadisticasService;
import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/estadisticas")
public class EstadisticasController {

    private final EstadisticasService service;

    public EstadisticasController(EstadisticasService service) {
        this.service = service;
    }

    @GetMapping("/resumen")
    public EstadisticasResumen resumen() {
        return service.resumen();
    }

    @GetMapping("/tecnologias/demanda")
    public List<TecnologiaDemanda> demanda(@RequestParam(defaultValue = "5") int limite) {
        return service.tecnologiasMasDemandadas(limite);
    }

    @GetMapping("/tecnologias/salario")
    public List<TecnologiaSalario> salario() {
        return service.salarioPorTecnologia();
    }

    @GetMapping("/empresas/ofertas")
    public List<EmpresaConteo> ofertasPorEmpresa() {
        return service.ofertasPorEmpresa();
    }
}
