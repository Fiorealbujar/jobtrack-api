package com.fiorella.jobtrack.dto;

import com.fiorella.jobtrack.model.Tecnologia;

public record TecnologiaResponse(Long id, String nombre) {

    public static TecnologiaResponse desde(Tecnologia t) {
        return new TecnologiaResponse(t.getId(), t.getNombre());
    }
}
