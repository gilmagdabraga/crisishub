package br.com.crisishub.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;

public record AtualizarIndicadoresExperienciaRequest(

    @NotNull
    @DecimalMin("0.0")
    BigDecimal ir,

    @NotNull
    @DecimalMin("0.0")
    BigDecimal nps

) {
}