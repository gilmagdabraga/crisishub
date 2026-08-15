package br.com.crisishub.dto;

import jakarta.validation.constraints.NotNull;

import java.time.LocalDateTime;

public record NormalizarIncidenteRequest(

    @NotNull
    LocalDateTime dataHoraTermino

) {
}