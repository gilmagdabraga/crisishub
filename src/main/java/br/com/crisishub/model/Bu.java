package br.com.crisishub.model;

import br.com.crisishub.model.enums.BuTipo;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Table;

@Entity
@Table(name = "tb_bu")
public class Bu extends EntidadeBase {

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, unique = true)
    private BuTipo nome;

    @Column(length = 500)
    private String descricao;

    // Construtor vazio exigido pelo JPA
    protected Bu() {
    }

    // Construtor utilizado pela aplicação
    public Bu(BuTipo nome, String descricao) {
        this.nome = nome;
        this.descricao = descricao;
    }

    public BuTipo getNome() {
        return nome;
    }

    public void setNome(BuTipo nome) {
        this.nome = nome;
    }

    public String getDescricao() {
        return descricao;
    }

    public void setDescricao(String descricao) {
        this.descricao = descricao;
    }
}