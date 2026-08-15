package br.com.crisishub.service.query;

import br.com.crisishub.model.Incidente;
import br.com.crisishub.model.Produto;
import org.springframework.stereotype.Component;

import java.time.format.DateTimeFormatter;
import java.util.LinkedHashSet;
import java.util.Set;
import java.util.stream.Collectors;

@Component
public class GeradorQueryDatabricks
        implements GeradorQuery {

    private static final DateTimeFormatter FORMATO_DATA =
        DateTimeFormatter.ofPattern(
            "yyyy-MM-dd HH:mm:ss"
        );

    @Override
    public String gerar(Incidente incidente) {

        validarIncidente(incidente);

        String produtos =
            montarListaProdutos(incidente);

        String tags =
            montarListaTags(incidente);

        String inicio =
            incidente
                .getDataHoraInicio()
                .format(FORMATO_DATA);

        String termino =
            incidente
                .getDataHoraTermino()
                .format(FORMATO_DATA);

        return """
            SELECT
                canal_atendimento,
                COUNT(*) AS total_entradas
            FROM chamados
            WHERE produto IN (%s)
              AND tag_atendimento IN (%s)
              AND data_criacao BETWEEN '%s' AND '%s'
            GROUP BY canal_atendimento;
            """
            .formatted(
                produtos,
                tags,
                inicio,
                termino
            )
            .strip();
    }

    private String montarListaProdutos(
        Incidente incidente
    ) {

        return incidente
            .getProdutos()
            .stream()
            .map(Produto::getCodigo)
            .map(this::protegerLiteralSql)
            .collect(
                Collectors.joining(", ")
            );
    }

    private String montarListaTags(
        Incidente incidente
    ) {

        Set<String> tags =
            incidente
                .getProdutos()
                .stream()
                .flatMap(
                    produto ->
                        produto
                            .getTags()
                            .stream()
                )
                .collect(
                    Collectors.toCollection(
                        LinkedHashSet::new
                    )
                );

        if (tags.isEmpty()) {
            throw new IllegalStateException(
                "Os produtos afetados não possuem tags cadastradas."
            );
        }

        return tags
            .stream()
            .map(this::protegerLiteralSql)
            .collect(
                Collectors.joining(", ")
            );
    }

    private String protegerLiteralSql(
        String valor
    ) {

        if (valor == null ||
            valor.isBlank()) {

            throw new IllegalArgumentException(
                "Valor inválido para geração da query."
            );
        }

        String valorSeguro =
            valor.replace(
                "'",
                "''"
            );

        return "'" + valorSeguro + "'";
    }

    private void validarIncidente(
        Incidente incidente
    ) {

        if (incidente == null) {
            throw new IllegalArgumentException(
                "O incidente é obrigatório."
            );
        }

        if (incidente.getProdutos().isEmpty()) {
            throw new IllegalStateException(
                "O incidente não possui produtos afetados."
            );
        }

        if (incidente.getDataHoraInicio() == null) {
            throw new IllegalStateException(
                "O incidente não possui data e hora de início."
            );
        }

        if (incidente.getDataHoraTermino() == null) {
            throw new IllegalStateException(
                "A query só pode ser gerada após a normalização do incidente."
            );
        }
    }
}