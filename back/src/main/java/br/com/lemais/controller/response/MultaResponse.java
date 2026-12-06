package br.com.lemais.controller.response;

import br.com.lemais.domain.StatusMulta;

import java.math.BigDecimal;
import java.time.LocalDate;

public record MultaResponse(
        Long id,
        Long emprestimoId,
        Long usuarioId,
        String usuarioNome,
        String livroTitulo,
        BigDecimal valor,
        LocalDate dataGeracao,
        LocalDate dataPagamento,
        StatusMulta status
) {
}
