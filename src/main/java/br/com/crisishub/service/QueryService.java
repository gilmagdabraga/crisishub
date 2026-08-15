package br.com.crisishub.service;

import br.com.crisishub.model.Incidente;
import br.com.crisishub.service.query.GeradorQuery;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class QueryService {

    private final IncidenteService incidenteService;
    private final GeradorQuery geradorQuery;

    public QueryService(
        IncidenteService incidenteService,
        GeradorQuery geradorQuery
    ) {
        this.incidenteService =
            incidenteService;

        this.geradorQuery =
            geradorQuery;
    }

    @Transactional(readOnly = true)
    public String gerarQuery(
        Long incidenteId
    ) {

        Incidente incidente =
            incidenteService
                .buscarPorId(incidenteId);

        return geradorQuery
            .gerar(incidente);
    }
}