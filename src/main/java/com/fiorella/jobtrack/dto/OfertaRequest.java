package com.fiorella.jobtrack.dto;

import com.fiorella.jobtrack.model.EstadoOferta;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;
import java.time.LocalDate;
import java.util.Set;

public record OfertaRequest(
        @NotBlank(message = "El título es obligatorio") @Size(max = 150) String titulo,
        @PositiveOrZero Integer salarioMin,
        @PositiveOrZero Integer salarioMax,
        LocalDate fechaPublicacion,
        EstadoOferta estado,
        @NotNull(message = "La empresa es obligatoria") Long empresaId,
        Set<Long> tecnologiaIds) {
}
