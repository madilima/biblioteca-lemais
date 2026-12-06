package br.com.lemais.mapper;

import br.com.lemais.controller.response.EmprestimoResponse;
import br.com.lemais.domain.Emprestimo;

import java.math.BigDecimal;
import java.time.LocalDate;

public final class EmprestimoMapper {

    private EmprestimoMapper() {
    }

    /**
     * Situação e dias de atraso dependem de "hoje". A multa chega pronta porque,
     * para empréstimos concluídos, ela vem da tabela de multas.
     */
    public static EmprestimoResponse toResponse(Emprestimo emprestimo, LocalDate hoje, BigDecimal multa) {
        return new EmprestimoResponse(
                emprestimo.getId(),
                emprestimo.getLivro().getId(),
                emprestimo.getLivro().getTitulo(),
                emprestimo.getUsuario().getId(),
                emprestimo.getUsuario().getNome(),
                emprestimo.getDataRetirada(),
                emprestimo.getDataPrevistaDevolucao(),
                emprestimo.getDataDevolucao(),
                emprestimo.getRenovacoes(),
                emprestimo.getStatus(),
                emprestimo.situacao(hoje),
                emprestimo.diasDeAtraso(hoje),
                multa);
    }
}
