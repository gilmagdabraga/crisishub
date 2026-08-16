package br.com.crisishub.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

public record RegistrarImpactoCanalRequest(

    @NotNull
    Long canalId,

    @NotNull
    @Min(0)
    Long volumetria

) {
}