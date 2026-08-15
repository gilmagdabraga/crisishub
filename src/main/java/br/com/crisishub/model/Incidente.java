package br.com.crisishub.model;

import br.com.crisishub.model.enums.Severidade;
import br.com.crisishub.model.enums.StatusIncidente;
import jakarta.persistence.*;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.Collections;
import java.util.HashSet;
import java.util.Set;

@Entity
@Table(
    name = "tb_incidente",
    indexes = {
        @Index(name = "idx_incidente_status", columnList = "status"),
        @Index(name = "idx_incidente_inicio", columnList = "data_hora_inicio")
    }
)
public class Incidente extends EntidadeBase {

    @Column(nullable = false, length = 150)
    private String titulo;

    @Column(length = 1000)
    private String descricao;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 10)
    private Severidade severidade;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private StatusIncidente status;

    @Column(name = "data_hora_inicio", nullable = false)
    private LocalDateTime dataHoraInicio;

    @Column(name = "data_hora_termino")
    private LocalDateTime dataHoraTermino;

    @Column(
        name = "operador_responsavel_hash",
        nullable = false,
        length = 64
    )
    private String operadorResponsavelHash;

    @ManyToMany(fetch = FetchType.LAZY)
    @JoinTable(
        name = "tb_incidente_produto",
        joinColumns = @JoinColumn(name = "incidente_id"),
        inverseJoinColumns = @JoinColumn(name = "produto_id"),
        uniqueConstraints = {
            @UniqueConstraint(
                name = "uk_incidente_produto",
                columnNames = {"incidente_id", "produto_id"}
            )
        }
    )
    private Set<Produto> produtos = new HashSet<>();

@ManyToMany(fetch = FetchType.LAZY)
@JoinTable(
    name = "tb_incidente_fato_ia",
    joinColumns = @JoinColumn(name = "incidente_id"),
    inverseJoinColumns = @JoinColumn(name = "fato_ia_id"),
    uniqueConstraints = {
        @UniqueConstraint(
            name = "uk_incidente_fato_ia",
            columnNames = {"incidente_id", "fato_ia_id"}
        )
    }
)
private Set<FatoIA> fatosIA = new HashSet<>();

    // Construtor vazio exigido pelo JPA
    protected Incidente() {
    }

    // Construtor utilizado pela aplicação
    public Incidente(
        String titulo,
        String descricao,
        Severidade severidade,
        LocalDateTime dataHoraInicio,
        String operadorResponsavelHash
    ) {
        this.titulo = titulo;
        this.descricao = descricao;
        this.severidade = severidade;
        this.dataHoraInicio = dataHoraInicio;
        this.operadorResponsavelHash = operadorResponsavelHash;
        this.status = StatusIncidente.ABERTO;
    }

    public String getTitulo() {
        return titulo;
    }

    public void setTitulo(String titulo) {
        this.titulo = titulo;
    }

    public String getDescricao() {
        return descricao;
    }

    public void setDescricao(String descricao) {
        this.descricao = descricao;
    }

    public Severidade getSeveridade() {
        return severidade;
    }

    public void setSeveridade(Severidade severidade) {
        this.severidade = severidade;
    }

    public StatusIncidente getStatus() {
        return status;
    }

    public LocalDateTime getDataHoraInicio() {
        return dataHoraInicio;
    }

    public LocalDateTime getDataHoraTermino() {
        return dataHoraTermino;
    }

    public String getOperadorResponsavelHash() {
        return operadorResponsavelHash;
    }

    public Set<Produto> getProdutos() {
        return Collections.unmodifiableSet(produtos);
    }

    public void adicionarProduto(Produto produto) {
        if (produto == null) {
            throw new IllegalArgumentException(
                "O produto não pode ser nulo."
            );
        }

        produtos.add(produto);
    }

    public void removerProduto(Produto produto) {
        produtos.remove(produto);
    }

    public Set<FatoIA> getFatosIA() {
    return Collections.unmodifiableSet(fatosIA);
}

public void adicionarFatoIA(FatoIA fatoIA) {

    if (fatoIA == null) {
        throw new IllegalArgumentException(
            "O Fato de IA não pode ser nulo."
        );
    }

    if (!fatoIA.isAtivo()) {
        throw new IllegalArgumentException(
            "Não é possível associar um Fato de IA inativo ao incidente."
        );
    }

    fatosIA.add(fatoIA);
}

public void removerFatoIA(FatoIA fatoIA) {

    if (fatoIA == null) {
        return;
    }

    fatosIA.remove(fatoIA);
}

    public void iniciarContingencia() {
        this.status = StatusIncidente.EM_CONTINGENCIA;
    }

    public void normalizar(LocalDateTime dataHoraTermino) {

        if (dataHoraTermino == null) {
            throw new IllegalArgumentException(
                "A data e hora de término são obrigatórias."
            );
        }

        if (dataHoraTermino.isBefore(this.dataHoraInicio)) {
            throw new IllegalArgumentException(
                "A data e hora de término não podem ser anteriores ao início do incidente."
            );
        }

        this.dataHoraTermino = dataHoraTermino;
        this.status = StatusIncidente.NORMALIZADO;
    }

    public long calcularDuracaoEmMinutos() {

        if (dataHoraTermino == null) {
            throw new IllegalStateException(
                "O incidente ainda não foi normalizado."
            );
        }

        return Duration.between(
            dataHoraInicio,
            dataHoraTermino
        ).toMinutes();
    }

    public void inativar() {
        this.status = StatusIncidente.INATIVO;
    }
}