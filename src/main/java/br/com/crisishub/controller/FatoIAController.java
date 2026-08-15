package br.com.crisishub.controller;

import br.com.crisishub.model.FatoIA;
import br.com.crisishub.service.FatoIAService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/fatos-ia")
public class FatoIAController {

    private final FatoIAService fatoIAService;

    public FatoIAController(
        FatoIAService fatoIAService
    ) {
        this.fatoIAService = fatoIAService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public FatoIA cadastrar(
        @RequestParam String tema,
        @RequestParam String conteudo
    ) {

        return fatoIAService.cadastrar(
            tema,
            conteudo
        );
    }

    @GetMapping
    public List<FatoIA> buscar(
        @RequestParam(
            required = false
        )
        String tema
    ) {

        return fatoIAService.buscarPorTema(
            tema
        );
    }

    @GetMapping("/{id}")
    public FatoIA buscarPorId(
        @PathVariable Long id
    ) {

        return fatoIAService.buscarPorId(
            id
        );
    }

    @PatchMapping("/{id}/conteudo")
    public FatoIA atualizarConteudo(
        @PathVariable Long id,
        @RequestParam String conteudo
    ) {

        return fatoIAService.atualizarConteudo(
            id,
            conteudo
        );
    }

    @PatchMapping("/{id}/inativar")
    public FatoIA inativar(
        @PathVariable Long id
    ) {

        return fatoIAService.inativar(id);
    }

    @PatchMapping("/{id}/reativar")
    public FatoIA reativar(
        @PathVariable Long id
    ) {

        return fatoIAService.reativar(id);
    }
}