package br.com.crisishub.service.strategy;

import java.math.BigDecimal;

public abstract class ImpactoCanalBaseStrategy
        implements ImpactoCanalStrategy {

    @Override
    public BigDecimal processarValor(
        Long volumetria,
        BigDecimal valorConsolidado
    ) {

        validarVolumetria(volumetria);
        validarValorConsolidado(valorConsolidado);

        return valorConsolidado;
    }

    protected void validarVolumetria(Long volumetria) {

        if (volumetria == null) {
            throw new IllegalArgumentException(
                "A volumetria é obrigatória."
            );
        }

        if (volumetria < 0) {
            throw new IllegalArgumentException(
                "A volumetria não pode ser negativa."
            );
        }
    }

    protected void validarValorConsolidado(
        BigDecimal valorConsolidado
    ) {

        if (valorConsolidado == null) {
            throw new IllegalArgumentException(
                "O valor consolidado é obrigatório."
            );
        }

        if (
            valorConsolidado.compareTo(
                BigDecimal.ZERO
            ) < 0
        ) {
            throw new IllegalArgumentException(
                "O valor consolidado não pode ser negativo."
            );
        }
    }
}