package br.com.lemais.domain;

import lombok.Getter;

import java.math.BigDecimal;

/**
 * Cada categoria define as próprias regras de empréstimo:
 *
 *   Categoria | Prazo   | Multa/dia | Pode renovar?
 *   COMUM     | 14 dias | R$ 0,50   | sim
 *   DIDATICO  |  7 dias | R$ 1,00   | sim
 *   RARO      |  3 dias | R$ 3,00   | não
 */
@Getter
public enum CategoriaLivro {

    COMUM(14, new BigDecimal("0.50"), true),
    DIDATICO(7, new BigDecimal("1.00"), true),
    RARO(3, new BigDecimal("3.00"), false);

    private final int prazoDias;
    private final BigDecimal multaPorDia;
    private final boolean renovavel;

    CategoriaLivro(int prazoDias, BigDecimal multaPorDia, boolean renovavel) {
        this.prazoDias = prazoDias;
        this.multaPorDia = multaPorDia;
        this.renovavel = renovavel;
    }
}
