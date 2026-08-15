package br.com.crisishub.service.strategy;

import br.com.crisishub.model.enums.TipoCanalAtendimento;
import org.springframework.stereotype.Component;

@Component
public class ImpactoAutomatizadoStrategy
        extends ImpactoCanalBaseStrategy {

    @Override
    public TipoCanalAtendimento getTipoCanal() {
        return TipoCanalAtendimento.AUTOMATIZADO;
    }
}