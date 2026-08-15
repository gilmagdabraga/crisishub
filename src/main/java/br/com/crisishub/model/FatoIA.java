package br.com.crisishub.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Index;
import jakarta.persistence.Table;

@Entity
@Table(
    name = "tb_fato_ia",
    indexes = {
        @Index(name = "idx_fato_tema", columnList = "tema"),
        @Index(name = "idx_fato_ativo", columnList = "ativo")
    }
)
public class FatoIA extends EntidadeBase {

    @Column(nullable = false, length = 150)
    private String tema;

    @Column(nullable = false, length = 2000)
    private String conteudo;

    @Column(nullable = false)
    private boolean ativo = true;

    // Construtor vazio exigido pelo JPA
    protected FatoIA() {
    }

    // Construtor utilizado pela aplicação
    public FatoIA(String tema, String conteudo) {

        if (tema == null || tema.isBlank()) {
            throw new IllegalArgumentException(
                "O tema do Fato de IA é obrigatório."
            );
        }

        if (conteudo == null || conteudo.isBlank()) {
            throw new IllegalArgumentException(
                "O conteúdo do Fato de IA é obrigatório."
            );
        }

        this.tema = tema;
        this.conteudo = conteudo;
        this.ativo = true;
    }

    public String getTema() {
        return tema;
    }

    public void setTema(String tema) {

        if (tema == null || tema.isBlank()) {
            throw new IllegalArgumentException(
                "O tema do Fato de IA é obrigatório."
            );
        }

        this.tema = tema;
    }

    public String getConteudo() {
        return conteudo;
    }

    public void atualizarConteudo(String novoConteudo) {

        if (novoConteudo == null || novoConteudo.isBlank()) {
            throw new IllegalArgumentException(
                "O conteúdo do Fato de IA não pode ser vazio."
            );
        }

        this.conteudo = novoConteudo;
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
}