package br.com.crisishub.service;

import br.com.crisishub.dto.PostmortemResponse;
import br.com.crisishub.model.CanalAtendimento;
import br.com.crisishub.model.ImpactoCanal;
import br.com.crisishub.model.Incidente;
import br.com.crisishub.model.Postmortem;
import br.com.crisishub.model.enums.StatusIncidente;
import br.com.crisishub.repository.CanalAtendimentoRepository;
import br.com.crisishub.repository.ImpactoCanalRepository;
import br.com.crisishub.repository.PostmortemRepository;
import br.com.crisishub.service.strategy.ImpactoCanalStrategy;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Service
public class PostmortemService {

    private final PostmortemRepository postmortemRepository;
    private final ImpactoCanalRepository impactoCanalRepository;
    private final CanalAtendimentoRepository canalAtendimentoRepository;
    private final IncidenteService incidenteService;
    private final CalculadoraDiaUtilService calculadoraDiaUtilService;
    private final ImpactoCanalStrategyFactory strategyFactory;

    public PostmortemService(
        PostmortemRepository postmortemRepository,
        ImpactoCanalRepository impactoCanalRepository,
        CanalAtendimentoRepository canalAtendimentoRepository,
        IncidenteService incidenteService,
        CalculadoraDiaUtilService calculadoraDiaUtilService,
        ImpactoCanalStrategyFactory strategyFactory
    ) {
        this.postmortemRepository =
            postmortemRepository;

        this.impactoCanalRepository =
            impactoCanalRepository;

        this.canalAtendimentoRepository =
            canalAtendimentoRepository;

        this.incidenteService =
            incidenteService;

        this.calculadoraDiaUtilService =
            calculadoraDiaUtilService;

        this.strategyFactory =
            strategyFactory;
    }

    @Transactional
    public PostmortemResponse criarPostmortem(
        Long incidenteId
    ) {

        Incidente incidente =
            incidenteService.buscarPorId(
                incidenteId
            );

        if (
            incidente.getStatus()
            != StatusIncidente.NORMALIZADO
        ) {
            throw new IllegalStateException(
                "O postmortem só pode ser criado para um incidente normalizado."
            );
        }

        if (
            postmortemRepository
                .findByIncidenteId(incidenteId)
                .isPresent()
        ) {
            throw new IllegalStateException(
                "Já existe um postmortem para este incidente."
            );
        }

        LocalDateTime disponibilidade =
            calculadoraDiaUtilService
                .calcularDisponibilidadeDados(
                    incidente.getDataHoraTermino()
                );

        Postmortem postmortem =
            new Postmortem(
                incidente,
                disponibilidade
            );

        Postmortem salvo =
            postmortemRepository.save(
                postmortem
            );

        return PostmortemResponse.from(
            salvo
        );
    }

    @Transactional
    public PostmortemResponse iniciarElaboracao(
        Long postmortemId
    ) {

        Postmortem postmortem =
            buscarEntidadePorId(
                postmortemId
            );

        LocalDateTime agora =
            LocalDateTime.now();

        if (
            agora.isBefore(
                postmortem
                    .getDataDisponibilidadeDados()
            )
        ) {
            throw new IllegalStateException(
                "Os dados ainda não estão disponíveis. Aguarde o D+1 útil."
            );
        }

        postmortem.iniciarElaboracao();

        Postmortem salvo =
            postmortemRepository.save(
                postmortem
            );

        return PostmortemResponse.from(
            salvo
        );
    }

    @Transactional
    public PostmortemResponse atualizarIndicadoresIniciais(
        Long postmortemId,
        BigDecimal dr,
        BigDecimal cr
    ) {

        Postmortem postmortem =
            buscarEntidadePorId(
                postmortemId
            );

        postmortem
            .atualizarIndicadoresIniciais(
                dr,
                cr
            );

        Postmortem salvo =
            postmortemRepository.save(
                postmortem
            );

        return PostmortemResponse.from(
            salvo
        );
    }

    @Transactional
    public ImpactoCanal registrarImpactoCanal(
        Long postmortemId,
        Long canalId,
        Long volumetria
    ) {

        Postmortem postmortem =
            buscarEntidadePorId(
                postmortemId
            );

        CanalAtendimento canal =
            canalAtendimentoRepository
                .findById(canalId)
                .orElseThrow(
                    () ->
                        new IllegalArgumentException(
                            "Canal de atendimento não encontrado."
                        )
                );

        if (!canal.isAtivo()) {
            throw new IllegalStateException(
                "Não é possível registrar impacto para um canal inativo."
            );
        }

        if (
            impactoCanalRepository
                .existsByPostmortemIdAndCanalId(
                    postmortemId,
                    canalId
                )
        ) {
            throw new IllegalStateException(
                "Este canal já possui impacto registrado neste postmortem."
            );
        }

        ImpactoCanalStrategy strategy =
            strategyFactory.obterStrategy(
                canal.getTipoCanal()
            );

        BigDecimal valorCalculado =
            strategy.calcularImpacto(
                volumetria,
                canal.getCustoUnitario()
            );

        ImpactoCanal impacto =
            new ImpactoCanal(
                postmortem,
                canal,
                volumetria,
                valorCalculado
            );

        postmortem.adicionarImpacto(
            impacto
        );

        impactoCanalRepository.save(
            impacto
        );

        postmortemRepository.save(
            postmortem
        );

        return impacto;
    }

    @Transactional
    public PostmortemResponse atualizarIndicadoresExperiencia(
        Long postmortemId,
        BigDecimal ir,
        BigDecimal nps
    ) {

        Postmortem postmortem =
            buscarEntidadePorId(
                postmortemId
            );

        postmortem
            .atualizarIndicadoresExperiencia(
                ir,
                nps
            );

        Postmortem salvo =
            postmortemRepository.save(
                postmortem
            );

        return PostmortemResponse.from(
            salvo
        );
    }

    @Transactional
    public PostmortemResponse finalizarPostmortem(
        Long postmortemId
    ) {

        Postmortem postmortem =
            buscarEntidadePorId(
                postmortemId
            );

        postmortem.finalizar();

        Postmortem salvo =
            postmortemRepository.save(
                postmortem
            );

        return PostmortemResponse.from(
            salvo
        );
    }

    @Transactional(readOnly = true)
    public PostmortemResponse buscarPorId(
        Long postmortemId
    ) {

        Postmortem postmortem =
            buscarEntidadePorId(
                postmortemId
            );

        return PostmortemResponse.from(
            postmortem
        );
    }

    @Transactional(readOnly = true)
    public Postmortem buscarEntidadePorId(
        Long postmortemId
    ) {

        return postmortemRepository
            .findById(postmortemId)
            .orElseThrow(
                () ->
                    new IllegalArgumentException(
                        "Postmortem não encontrado."
                    )
            );
    }
}