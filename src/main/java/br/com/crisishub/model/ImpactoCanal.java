package br.com.crisishub.model;

import jakarta.persistence.*;

import java.math.BigDecimal;

@Entity
@Table(
    name = "tb_impacto_canal",
    uniqueConstraints = {
        @UniqueConstraint(
            name = "uk_postmortem_canal",
            columnNames = {"postmortem_id", "canal_id"}
        )
    },
    indexes = {
        @Index(
            name = "idx_impacto_postmortem",
            columnList = "postmortem_id"
        ),
        @Index(
            name = "idx_impacto_canal",
            columnList = "canal_id"
        )
    }
)
public class ImpactoCanal extends EntidadeBase {

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(
        name = "postmortem_id",
        nullable = false
    )
    private Postmortem postmortem;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(
        name = "canal_id",
        nullable = false
    )
    private CanalAtendimento canal;

    @Column(nullable = false)
    private Long volumetria;

    @Column(
        name = "valor_consolidado_canal",
        nullable = false,
        precision = 15,
        scale = 2
    )
    private BigDecimal valorConsolidadoCanal;

    // Construtor vazio exigido pelo JPA
    protected ImpactoCanal() {
    }

    // Construtor utilizado pela aplicação
    public ImpactoCanal(
        Postmortem postmortem,
        CanalAtendimento canal,
        Long volumetria,
        BigDecimal valorConsolidadoCanal
    ) {
        validarPostmortem(postmortem);
        validarCanal(canal);
        validarVolumetria(volumetria);
        validarValorConsolidado(valorConsolidadoCanal);

        this.postmortem = postmortem;
        this.canal = canal;
        this.volumetria = volumetria;
        this.valorConsolidadoCanal = valorConsolidadoCanal;
    }

    public Postmortem getPostmortem() {
        return postmortem;
    }

    public CanalAtendimento getCanal() {
        return canal;
    }

    public Long getVolumetria() {
        return volumetria;
    }

    public BigDecimal getValorConsolidadoCanal() {
        return valorConsolidadoCanal;
    }

    public void atualizarImpacto(
        Long novaVolumetria,
        BigDecimal novoValorConsolidado
    ) {
        validarVolumetria(novaVolumetria);
        validarValorConsolidado(novoValorConsolidado);

        this.volumetria = novaVolumetria;
        this.valorConsolidadoCanal = novoValorConsolidado;
    }

    private void validarPostmortem(Postmortem postmortem) {
        if (postmortem == null) {
            throw new IllegalArgumentException(
                "O postmortem é obrigatório."
            );
        }
    }

    private void validarCanal(CanalAtendimento canal) {
        if (canal == null) {
            throw new IllegalArgumentException(
                "O canal de atendimento é obrigatório."
            );
        }
    }

    private void validarVolumetria(Long volumetria) {
        if (volumetria == null) {
            throw new IllegalArgumentException(
                "A volumetria do canal é obrigatória."
            );
        }

        if (volumetria < 0) {
            throw new IllegalArgumentException(
                "A volumetria não pode ser negativa."
            );
        }
    }

    private void validarValorConsolidado(BigDecimal valor) {
        if (valor == null) {
            throw new IllegalArgumentException(
                "O valor consolidado do canal é obrigatório."
            );
        }

        if (valor.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException(
                "O valor consolidado do canal não pode ser negativo."
            );
        }
    }
}