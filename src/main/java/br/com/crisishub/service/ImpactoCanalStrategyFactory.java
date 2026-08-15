package br.com.crisishub.service;

import br.com.crisishub.model.enums.TipoCanalAtendimento;
import br.com.crisishub.service.strategy.ImpactoCanalStrategy;
import org.springframework.stereotype.Component;

import java.util.EnumMap;
import java.util.List;
import java.util.Map;

@Component
public class ImpactoCanalStrategyFactory {

    private final Map<
        TipoCanalAtendimento,
        ImpactoCanalStrategy
    > strategies;

    public ImpactoCanalStrategyFactory(
        List<ImpactoCanalStrategy> strategies
    ) {

        this.strategies =
            new EnumMap<>(
                TipoCanalAtendimento.class
            );

        for (
            ImpactoCanalStrategy strategy :
            strategies
        ) {

            this.strategies.put(
                strategy.getTipoCanal(),
                strategy
            );
        }
    }

    public ImpactoCanalStrategy obterStrategy(
        TipoCanalAtendimento tipoCanal
    ) {

        if (tipoCanal == null) {
            throw new IllegalArgumentException(
                "O tipo do canal é obrigatório."
            );
        }

        ImpactoCanalStrategy strategy =
            strategies.get(tipoCanal);

        if (strategy == null) {
            throw new IllegalArgumentException(
                "Não existe estratégia cadastrada para o canal: "
                    + tipoCanal
            );
        }

        return strategy;
    }
}