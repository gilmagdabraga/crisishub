package br.com.crisishub.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;

public record AtualizarIndicadoresIniciaisRequest(

    @NotNull
    @DecimalMin("0.0")
    BigDecimal dr,

    @NotNull
    @DecimalMin("0.0")
    BigDecimal cr

) {
}