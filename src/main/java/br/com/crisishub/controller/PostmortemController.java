package br.com.crisishub.controller;

import br.com.crisishub.dto.AtualizarIndicadoresExperienciaRequest;
import br.com.crisishub.dto.AtualizarIndicadoresIniciaisRequest;
import br.com.crisishub.dto.PostmortemResponse;
import br.com.crisishub.dto.RegistrarImpactoCanalRequest;
import br.com.crisishub.model.ImpactoCanal;
import br.com.crisishub.service.PostmortemService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/postmortems")
public class PostmortemController {

    private final PostmortemService postmortemService;

    public PostmortemController(
        PostmortemService postmortemService
    ) {
        this.postmortemService =
            postmortemService;
    }

    @PostMapping("/incidente/{incidenteId}")
    @ResponseStatus(HttpStatus.CREATED)
    public PostmortemResponse criar(
        @PathVariable Long incidenteId
    ) {

        return postmortemService
            .criarPostmortem(
                incidenteId
            );
    }

    @PatchMapping("/{id}/iniciar")
    public PostmortemResponse iniciarElaboracao(
        @PathVariable Long id
    ) {

        return postmortemService
            .iniciarElaboracao(id);
    }

    @PatchMapping("/{id}/indicadores-iniciais")
    public PostmortemResponse atualizarIndicadoresIniciais(
        @PathVariable Long id,
        @Valid
        @RequestBody
        AtualizarIndicadoresIniciaisRequest request
    ) {

        return postmortemService
            .atualizarIndicadoresIniciais(
                id,
                request.dr(),
                request.cr()
            );
    }

    @PostMapping("/{id}/impactos")
    @ResponseStatus(HttpStatus.CREATED)
    public ImpactoCanal registrarImpacto(
        @PathVariable Long id,
        @Valid
        @RequestBody
        RegistrarImpactoCanalRequest request
    ) {

        return postmortemService
            .registrarImpactoCanal(
                id,
                request.canalId(),
                request.volumetria(),
                request.valorConsolidado()
            );
    }

    @PatchMapping("/{id}/indicadores-experiencia")
    public PostmortemResponse atualizarIndicadoresExperiencia(
        @PathVariable Long id,
        @Valid
        @RequestBody
        AtualizarIndicadoresExperienciaRequest request
    ) {

        return postmortemService
            .atualizarIndicadoresExperiencia(
                id,
                request.ir(),
                request.nps()
            );
    }

    @PatchMapping("/{id}/finalizar")
    public PostmortemResponse finalizar(
        @PathVariable Long id
    ) {

        return postmortemService
            .finalizarPostmortem(id);
    }

    @GetMapping("/{id}")
    public PostmortemResponse buscarPorId(
        @PathVariable Long id
    ) {

        return postmortemService
            .buscarPorId(id);
    }
}