package br.com.crisishub.controller;

import br.com.crisishub.dto.CriarIncidenteRequest;
import br.com.crisishub.dto.IncidenteResponse;
import br.com.crisishub.dto.NormalizarIncidenteRequest;
import br.com.crisishub.service.IncidenteService;
import br.com.crisishub.service.QueryService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/incidentes")
public class IncidenteController {

    private final IncidenteService incidenteService;
    private final QueryService queryService;

    public IncidenteController(
        IncidenteService incidenteService,
        QueryService queryService
    ) {
        this.incidenteService = incidenteService;
        this.queryService = queryService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public IncidenteResponse criar(
        @Valid
        @RequestBody
        CriarIncidenteRequest request
    ) {

        return incidenteService.abrirIncidente(
            request.titulo(),
            request.descricao(),
            request.severidade(),
            request.dataHoraInicio(),
            request.identificadorOperador(),
            request.produtoIds(),
            request.fatoIAIds()
        );
    }

    @GetMapping
    public List<IncidenteResponse> listar() {

        return incidenteService
            .listarTodosResponse();
    }

    @GetMapping("/{id}")
    public IncidenteResponse buscarPorId(
        @PathVariable Long id
    ) {

        return incidenteService
            .buscarPorIdResponse(id);
    }

    @PatchMapping("/{id}/normalizar")
    public IncidenteResponse normalizar(
        @PathVariable Long id,
        @Valid
        @RequestBody
        NormalizarIncidenteRequest request
    ) {

        return incidenteService
            .normalizarIncidente(
                id,
                request.dataHoraTermino()
            );
    }

    @PatchMapping("/{id}/inativar")
    public IncidenteResponse inativar(
        @PathVariable Long id
    ) {

        return incidenteService
            .inativarIncidente(id);
    }

    @GetMapping("/{id}/query")
    public Map<String, String> gerarQuery(
        @PathVariable Long id
    ) {

        String query =
            queryService.gerarQuery(id);

        return Map.of(
            "query",
            query
        );
    }
}