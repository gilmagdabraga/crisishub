package br.com.crisishub.dto;

import br.com.crisishub.model.Postmortem;
import br.com.crisishub.model.enums.StatusPostmortem;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record PostmortemResponse(

    Long id,
    Long incidenteId,
    StatusPostmortem status,
    BigDecimal dr,
    BigDecimal cr,
    BigDecimal ir,
    BigDecimal nps,
    BigDecimal custoTotal,
    LocalDateTime dataDisponibilidadeDados,
    LocalDateTime dataUltimaAtualizacaoIndicadores,
    String observacoes

) {

    public static PostmortemResponse from(
        Postmortem postmortem
    ) {

        return new PostmortemResponse(
            postmortem.getId(),
            postmortem.getIncidente().getId(),
            postmortem.getStatus(),
            postmortem.getDr(),
            postmortem.getCr(),
            postmortem.getIr(),
            postmortem.getNps(),
            postmortem.getCustoTotal(),
            postmortem.getDataDisponibilidadeDados(),
            postmortem.getDataUltimaAtualizacaoIndicadores(),
            postmortem.getObservacoes()
        );
    }
}
