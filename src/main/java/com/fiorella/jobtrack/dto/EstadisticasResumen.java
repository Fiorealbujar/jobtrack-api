package com.fiorella.jobtrack.dto;

import com.fiorella.jobtrack.model.EstadoOferta;
import java.util.Map;

public record EstadisticasResumen(
        long totalOfertas,
        long totalEmpresas,
        long totalTecnologias,
        Double salarioMedio,
        Map<EstadoOferta, Long> ofertasPorEstado) {
}
