package com.fiorella.jobtrack.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record TecnologiaRequest(
        @NotBlank(message = "El nombre es obligatorio") @Size(max = 50) String nombre) {
}
