package br.com.crisishub.service;

import br.com.crisishub.dto.IncidenteResponse;
import br.com.crisishub.model.FatoIA;
import br.com.crisishub.model.Incidente;
import br.com.crisishub.model.Produto;
import br.com.crisishub.model.enums.Severidade;
import br.com.crisishub.repository.FatoIARepository;
import br.com.crisishub.repository.IncidenteRepository;
import br.com.crisishub.repository.ProdutoRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Set;

@Service
public class IncidenteService {

    private final IncidenteRepository incidenteRepository;
    private final ProdutoRepository produtoRepository;
    private final FatoIARepository fatoIARepository;
    private final OperadorHashService operadorHashService;

    public IncidenteService(
        IncidenteRepository incidenteRepository,
        ProdutoRepository produtoRepository,
        FatoIARepository fatoIARepository,
        OperadorHashService operadorHashService
    ) {
        this.incidenteRepository = incidenteRepository;
        this.produtoRepository = produtoRepository;
        this.fatoIARepository = fatoIARepository;
        this.operadorHashService = operadorHashService;
    }

    @Transactional
    public IncidenteResponse abrirIncidente(
        String titulo,
        String descricao,
        Severidade severidade,
        LocalDateTime dataHoraInicio,
        String identificadorOperador,
        Set<Long> produtoIds,
        Set<Long> fatoIAIds
    ) {

        if (produtoIds == null || produtoIds.isEmpty()) {
            throw new IllegalArgumentException(
                "O incidente deve possuir pelo menos um produto afetado."
            );
        }

        String operadorHash =
            operadorHashService.gerarHash(
                identificadorOperador
            );

        Incidente incidente =
            new Incidente(
                titulo,
                descricao,
                severidade,
                dataHoraInicio,
                operadorHash
            );

        List<Produto> produtos =
            produtoRepository.findAllById(
                produtoIds
            );

        if (produtos.size() != produtoIds.size()) {
            throw new IllegalArgumentException(
                "Um ou mais produtos informados não existem."
            );
        }

        for (Produto produto : produtos) {

            if (!produto.isAtivo()) {
                throw new IllegalArgumentException(
                    "Não é possível associar produto inativo ao incidente."
                );
            }

            incidente.adicionarProduto(
                produto
            );
        }

        if (
            fatoIAIds != null
            && !fatoIAIds.isEmpty()
        ) {

            List<FatoIA> fatos =
                fatoIARepository.findAllById(
                    fatoIAIds
                );

            if (fatos.size() != fatoIAIds.size()) {
                throw new IllegalArgumentException(
                    "Um ou mais Fatos de IA informados não existem."
                );
            }

            for (FatoIA fato : fatos) {
                incidente.adicionarFatoIA(
                    fato
                );
            }
        }

        if (
            severidade == Severidade.P1
            || severidade == Severidade.P2
        ) {
            incidente.iniciarContingencia();
        }

        Incidente incidenteSalvo =
            incidenteRepository.save(
                incidente
            );

        return IncidenteResponse.from(
            incidenteSalvo
        );
    }

    @Transactional
    public IncidenteResponse normalizarIncidente(
        Long incidenteId,
        LocalDateTime dataHoraTermino
    ) {

        Incidente incidente =
            buscarPorId(
                incidenteId
            );

        incidente.normalizar(
            dataHoraTermino
        );

        Incidente incidenteSalvo =
            incidenteRepository.save(
                incidente
            );

        return IncidenteResponse.from(
            incidenteSalvo
        );
    }

    @Transactional
    public IncidenteResponse inativarIncidente(
        Long incidenteId
    ) {

        Incidente incidente =
            buscarPorId(
                incidenteId
            );

        incidente.inativar();

        Incidente incidenteSalvo =
            incidenteRepository.save(
                incidente
            );

        return IncidenteResponse.from(
            incidenteSalvo
        );
    }

    @Transactional(readOnly = true)
    public Incidente buscarPorId(
        Long incidenteId
    ) {

        return incidenteRepository
            .findById(incidenteId)
            .orElseThrow(
                () -> new IllegalArgumentException(
                    "Incidente não encontrado."
                )
            );
    }

    @Transactional(readOnly = true)
    public IncidenteResponse buscarPorIdResponse(
        Long incidenteId
    ) {

        Incidente incidente =
            incidenteRepository
                .findById(incidenteId)
                .orElseThrow(
                    () -> new IllegalArgumentException(
                        "Incidente não encontrado."
                    )
                );

        return IncidenteResponse.from(
            incidente
        );
    }

    @Transactional(readOnly = true)
    public List<IncidenteResponse> listarTodosResponse() {

        return incidenteRepository
            .findAllByOrderByDataHoraInicioDesc()
            .stream()
            .map(IncidenteResponse::from)
            .toList();
    }
}