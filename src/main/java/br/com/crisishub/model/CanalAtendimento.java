package br.com.crisishub.model;

import br.com.crisishub.model.enums.TipoCanalAtendimento;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Table;

import java.math.BigDecimal;

@Entity
@Table(name = "tb_canal_atendimento")
public class CanalAtendimento extends EntidadeBase {

    @Enumerated(EnumType.STRING)
    @Column(
        name = "tipo_canal",
        nullable = false,
        unique = true,
        length = 30
    )
    private TipoCanalAtendimento tipoCanal;

    @Column(
        name = "custo_unitario",
        nullable = false,
        precision = 10,
        scale = 2
    )
    private BigDecimal custoUnitario;

    @Column(nullable = false)
    private boolean ativo = true;

    // Construtor vazio exigido pelo JPA
    protected CanalAtendimento() {
    }

    // Construtor utilizado pela aplicação
    public CanalAtendimento(
        TipoCanalAtendimento tipoCanal,
        BigDecimal custoUnitario
    ) {
        validarTipoCanal(tipoCanal);
        validarCusto(custoUnitario);

        this.tipoCanal = tipoCanal;
        this.custoUnitario = custoUnitario;
        this.ativo = true;
    }

    public TipoCanalAtendimento getTipoCanal() {
        return tipoCanal;
    }

    public BigDecimal getCustoUnitario() {
        return custoUnitario;
    }

    public boolean isAtivo() {
        return ativo;
    }

    public void atualizarCustoUnitario(BigDecimal novoCusto) {
        validarCusto(novoCusto);
        this.custoUnitario = novoCusto;
    }

    public void ativar() {
        this.ativo = true;
    }

    public void inativar() {
        this.ativo = false;
    }

    private void validarTipoCanal(TipoCanalAtendimento tipoCanal) {
        if (tipoCanal == null) {
            throw new IllegalArgumentException(
                "O tipo do canal de atendimento é obrigatório."
            );
        }
    }

    private void validarCusto(BigDecimal custo) {
        if (custo == null) {
            throw new IllegalArgumentException(
                "O custo unitário do canal é obrigatório."
            );
        }

        if (custo.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException(
                "O custo unitário não pode ser negativo."
            );
        }
    }
}