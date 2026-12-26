package com.fiorella.jobtrack.dto;

import com.fiorella.jobtrack.model.EstadoOferta;
import com.fiorella.jobtrack.model.Oferta;
import java.time.LocalDate;
import java.util.Comparator;
import java.util.List;

public record OfertaResponse(
        Long id,
        String titulo,
        Integer salarioMin,
        Integer salarioMax,
        LocalDate fechaPublicacion,
        EstadoOferta estado,
        EmpresaResponse empresa,
        List<TecnologiaResponse> tecnologias) {

    public static OfertaResponse desde(Oferta o) {
        List<TecnologiaResponse> techs = o.getTecnologias().stream()
                .map(TecnologiaResponse::desde)
                .sorted(Comparator.comparing(TecnologiaResponse::nombre))
                .toList();
        return new OfertaResponse(o.getId(), o.getTitulo(), o.getSalarioMin(), o.getSalarioMax(),
                o.getFechaPublicacion(), o.getEstado(), EmpresaResponse.desde(o.getEmpresa()), techs);
    }
}
