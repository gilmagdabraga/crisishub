package br.com.crisishub.service.strategy;

import br.com.crisishub.model.enums.TipoCanalAtendimento;

import java.math.BigDecimal;

public interface ImpactoCanalStrategy {

    TipoCanalAtendimento getTipoCanal();

    BigDecimal processarValor(
        Long volumetria,
        BigDecimal valorConsolidado
    );
}