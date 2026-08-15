package br.com.crisishub.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;

public record RegistrarImpactoCanalRequest(

    @NotNull
    Long canalId,

    @NotNull
    @Min(0)
    Long volumetria,

    @NotNull
    @DecimalMin("0.0")
    BigDecimal valorConsolidado

) {
}