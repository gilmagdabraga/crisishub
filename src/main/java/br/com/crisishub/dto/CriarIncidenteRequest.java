package br.com.crisishub.dto;

import br.com.crisishub.model.enums.Severidade;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDateTime;
import java.util.Set;

public record CriarIncidenteRequest(

    @NotBlank
    String titulo,

    String descricao,

    @NotNull
    Severidade severidade,

    @NotNull
    LocalDateTime dataHoraInicio,

    @NotBlank
    String identificadorOperador,

    @NotEmpty
    Set<Long> produtoIds,

    Set<Long> fatoIAIds
) {
}