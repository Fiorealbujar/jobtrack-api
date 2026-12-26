package com.fiorella.jobtrack.dto;

import com.fiorella.jobtrack.model.Empresa;

public record EmpresaResponse(Long id, String nombre, String ciudad, String web) {

    public static EmpresaResponse desde(Empresa e) {
        return new EmpresaResponse(e.getId(), e.getNombre(), e.getCiudad(), e.getWeb());
    }
}