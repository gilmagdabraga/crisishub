package br.com.crisishub.service.strategy;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class ImpactoBPOStrategyTest {

    private final ImpactoBPOStrategy strategy =
        new ImpactoBPOStrategy();

    @Test
    void deveCalcularImpactoDoCanalBPO() {

        BigDecimal resultado =
            strategy.calcularImpacto(
                245L,
                new BigDecimal("10.00")
            );

        assertEquals(
            new BigDecimal("2450.00"),
            resultado
        );
    }

    @Test
    void naoDeveAceitarVolumetriaNegativa() {

        assertThrows(
            IllegalArgumentException.class,
            () ->
                strategy.calcularImpacto(
                    -1L,
                    new BigDecimal("10.00")
                )
        );
    }

    @Test
    void naoDeveAceitarCustoNegativo() {

        assertThrows(
            IllegalArgumentException.class,
            () ->
                strategy.calcularImpacto(
                    10L,
                    new BigDecimal("-1.00")
                )
        );
    }
}