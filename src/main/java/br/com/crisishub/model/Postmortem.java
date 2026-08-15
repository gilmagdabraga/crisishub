package br.com.crisishub.model;

import br.com.crisishub.model.enums.StatusPostmortem;
import jakarta.persistence.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Collections;
import java.util.HashSet;
import java.util.Set;

@Entity
@Table(
    name = "tb_postmortem",
    indexes = {
        @Index(
            name = "idx_postmortem_status",
            columnList = "status"
        )
    }
)
public class Postmortem extends EntidadeBase {

    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(
        name = "incidente_id",
        nullable = false,
        unique = true
    )
    private Incidente incidente;

    @Enumerated(EnumType.STRING)
    @Column(
        nullable = false,
        length = 30
    )
    private StatusPostmortem status;

    @Column(
        name = "demand_rate",
        precision = 10,
        scale = 2
    )
    private BigDecimal dr;

    @Column(
        name = "conversion_rate",
        precision = 10,
        scale = 2
    )
    private BigDecimal cr;

    @Column(
        name = "issue_resolution",
        precision = 10,
        scale = 2
    )
    private BigDecimal ir;

    @Column(
        name = "nps",
        precision = 10,
        scale = 2
    )
    private BigDecimal nps;

    @OneToMany(
        mappedBy = "postmortem",
        cascade = CascadeType.ALL,
        orphanRemoval = true,
        fetch = FetchType.LAZY
    )
    private Set<ImpactoCanal> impactos = new HashSet<>();

    @Column(
        name = "custo_total",
        nullable = false,
        precision = 15,
        scale = 2
    )
    private BigDecimal custoTotal = BigDecimal.ZERO;

    @Column(name = "data_disponibilidade_dados")
    private LocalDateTime dataDisponibilidadeDados;

    @Column(name = "data_ultima_atualizacao_indicadores")
    private LocalDateTime dataUltimaAtualizacaoIndicadores;

    @Column(length = 2000)
    private String observacoes;

    // Construtor vazio exigido pelo JPA
    protected Postmortem() {
    }

    // Construtor utilizado pela aplicação
    public Postmortem(
        Incidente incidente,
        LocalDateTime dataDisponibilidadeDados
    ) {
        if (incidente == null) {
            throw new IllegalArgumentException(
                "O incidente é obrigatório para criação do postmortem."
            );
        }

        if (dataDisponibilidadeDados == null) {
            throw new IllegalArgumentException(
                "A data de disponibilidade dos dados é obrigatória."
            );
        }

        this.incidente = incidente;
        this.dataDisponibilidadeDados = dataDisponibilidadeDados;
        this.status = StatusPostmortem.AGUARDANDO_DADOS;
        this.custoTotal = BigDecimal.ZERO;
    }

    public Incidente getIncidente() {
        return incidente;
    }

    public StatusPostmortem getStatus() {
        return status;
    }

    public BigDecimal getDr() {
        return dr;
    }

    public BigDecimal getCr() {
        return cr;
    }

    public BigDecimal getIr() {
        return ir;
    }

    public BigDecimal getNps() {
        return nps;
    }

    public BigDecimal getCustoTotal() {
        return custoTotal;
    }

    public LocalDateTime getDataDisponibilidadeDados() {
        return dataDisponibilidadeDados;
    }

    public LocalDateTime getDataUltimaAtualizacaoIndicadores() {
        return dataUltimaAtualizacaoIndicadores;
    }

    public String getObservacoes() {
        return observacoes;
    }

    public Set<ImpactoCanal> getImpactos() {
        return Collections.unmodifiableSet(impactos);
    }

    public void iniciarElaboracao() {
        this.status = StatusPostmortem.EM_ELABORACAO;
    }

    public void atualizarIndicadoresIniciais(
        BigDecimal dr,
        BigDecimal cr
    ) {
        validarIndicadorNaoNegativo(dr, "DR");
        validarIndicadorNaoNegativo(cr, "CR");

        this.dr = dr;
        this.cr = cr;
    }

    public void atualizarIndicadoresExperiencia(
        BigDecimal ir,
        BigDecimal nps
    ) {
        validarIndicadorNaoNegativo(ir, "IR");
        validarIndicadorNaoNegativo(nps, "NPS");

        this.ir = ir;
        this.nps = nps;
        this.dataUltimaAtualizacaoIndicadores = LocalDateTime.now();
        this.status = StatusPostmortem.AGUARDANDO_INDICADORES;
    }

    public void adicionarImpacto(ImpactoCanal impactoCanal) {

        if (impactoCanal == null) {
            throw new IllegalArgumentException(
                "O impacto do canal não pode ser nulo."
            );
        }

        impactos.add(impactoCanal);
        recalcularCustoTotal();
    }

    public void removerImpacto(ImpactoCanal impactoCanal) {

        if (impactoCanal == null) {
            return;
        }

        impactos.remove(impactoCanal);
        recalcularCustoTotal();
    }

    public void recalcularCustoTotal() {

        this.custoTotal = impactos.stream()
            .map(ImpactoCanal::getValorConsolidadoCanal)
            .reduce(
                BigDecimal.ZERO,
                BigDecimal::add
            );
    }

    public void atualizarObservacoes(String observacoes) {
        this.observacoes = observacoes;
    }

    public void finalizar() {

        if (impactos.isEmpty()) {
            throw new IllegalStateException(
                "O postmortem não pode ser finalizado sem impactos registrados."
            );
        }

        if (dr == null || cr == null) {
            throw new IllegalStateException(
                "DR e CR precisam estar preenchidos antes da finalização."
            );
        }

        if (ir == null || nps == null) {
            throw new IllegalStateException(
                "IR e NPS precisam estar preenchidos antes da finalização."
            );
        }

        recalcularCustoTotal();

        this.status = StatusPostmortem.FINALIZADO;
    }

    private void validarIndicadorNaoNegativo(
        BigDecimal indicador,
        String nomeIndicador
    ) {
        if (indicador == null) {
            throw new IllegalArgumentException(
                nomeIndicador + " não pode ser nulo."
            );
        }

        if (indicador.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException(
                nomeIndicador + " não pode ser negativo."
            );
        }
    }
}