package br.com.crisishub.service.strategy;

import java.math.BigDecimal;

public abstract class ImpactoCanalBaseStrategy
        implements ImpactoCanalStrategy {

    @Override
    public BigDecimal calcularImpacto(
        Long volumetria,
        BigDecimal custoUnitario
    ) {

        validarVolumetria(volumetria);
        validarCustoUnitario(custoUnitario);

        return custoUnitario.multiply(
            BigDecimal.valueOf(volumetria)
        );
    }

    protected void validarVolumetria(
        Long volumetria
    ) {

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

    protected void validarCustoUnitario(
        BigDecimal custoUnitario
    ) {

        if (custoUnitario == null) {
            throw new IllegalArgumentException(
                "O custo unitário é obrigatório."
            );
        }

        if (
            custoUnitario.compareTo(
                BigDecimal.ZERO
            ) < 0
        ) {
            throw new IllegalArgumentException(
                "O custo unitário não pode ser negativo."
            );
        }
    }
}