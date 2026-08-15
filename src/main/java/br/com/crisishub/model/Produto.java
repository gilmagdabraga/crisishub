package br.com.crisishub.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.CollectionTable;
import jakarta.persistence.ElementCollection;
import java.util.Collections;
import java.util.HashSet;
import java.util.Set;

@Entity
@Table(name = "tb_produto")
public class Produto extends EntidadeBase {

    @Column(nullable = false, length = 100)
    private String nome;

    @Column(nullable = false, unique = true, length = 50)
    private String codigo;

    @Column(nullable = false)
    private boolean ativo = true;

    @ElementCollection(fetch = FetchType.LAZY)
@CollectionTable(
    name = "tb_produto_tag",
    joinColumns = @JoinColumn(name = "produto_id")
)
@Column(
    name = "tag",
    nullable = false,
    length = 100
)
private Set<String> tags = new HashSet<>();

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "bu_id", nullable = false)
    private Bu bu;

    // Construtor vazio exigido pelo JPA
    protected Produto() {
    }

    // Construtor utilizado pela aplicação
    public Produto(String nome, String codigo, Bu bu) {
        this.nome = nome;
        this.codigo = codigo;
        this.bu = bu;
        this.ativo = true;
    }

    public String getNome() {
        return nome;
    }

    public void setNome(String nome) {
        this.nome = nome;
    }

    public String getCodigo() {
        return codigo;
    }

    public void setCodigo(String codigo) {
        this.codigo = codigo;
    }

    public boolean isAtivo() {
        return ativo;
    }

    public void ativar() {
        this.ativo = true;
    }

    public void inativar() {
        this.ativo = false;
    }

    public Bu getBu() {
        return bu;
    }

    public void setBu(Bu bu) {
        this.bu = bu;
    }

    public Set<String> getTags() {
    return Collections.unmodifiableSet(tags);
}

public void adicionarTag(String tag) {

    if (tag == null || tag.isBlank()) {
        throw new IllegalArgumentException(
            "A tag do produto não pode ser vazia."
        );
    }

    tags.add(
        tag.trim().toLowerCase()
    );
}

public void removerTag(String tag) {

    if (tag == null) {
        return;
    }

    tags.remove(
        tag.trim().toLowerCase()
    );
}
}