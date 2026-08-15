package br.com.crisishub.dto;

import br.com.crisishub.model.Incidente;
import br.com.crisishub.model.enums.Severidade;
import br.com.crisishub.model.enums.StatusIncidente;

import java.time.LocalDateTime;
import java.util.Set;
import java.util.stream.Collectors;

public record IncidenteResponse(

    Long id,
    String titulo,
    String descricao,
    Severidade severidade,
    StatusIncidente status,
    LocalDateTime dataHoraInicio,
    LocalDateTime dataHoraTermino,
    Set<Long> produtoIds,
    Set<Long> fatoIAIds

) {

    public static IncidenteResponse from(Incidente incidente) {

        Set<Long> produtoIds =
            incidente.getProdutos()
                .stream()
                .map(produto -> produto.getId())
                .collect(Collectors.toSet());

        Set<Long> fatoIAIds =
            incidente.getFatosIA()
                .stream()
                .map(fato -> fato.getId())
                .collect(Collectors.toSet());

        return new IncidenteResponse(
            incidente.getId(),
            incidente.getTitulo(),
            incidente.getDescricao(),
            incidente.getSeveridade(),
            incidente.getStatus(),
            incidente.getDataHoraInicio(),
            incidente.getDataHoraTermino(),
            produtoIds,
            fatoIAIds
        );
    }
}