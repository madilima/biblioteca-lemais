package br.com.lemais.controller.response;

import br.com.lemais.domain.SituacaoEmprestimo;
import br.com.lemais.domain.StatusEmprestimo;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * status   -> gravado no banco (EM_ABERTO / CONCLUIDO);
 * situacao -> calculada na hora (EM_DIA / EM_ATRASO);
 * multa    -> em aberto: quanto pagaria se devolvesse hoje; concluído: multa gerada na devolução.
 */
public record EmprestimoResponse(
        Long id,
        Long livroId,
        String livroTitulo,
        Long usuarioId,
        String usuarioNome,
        LocalDate dataRetirada,
        LocalDate dataPrevistaDevolucao,
        LocalDate dataDevolucao,
        int renovacoes,
        StatusEmprestimo status,
        SituacaoEmprestimo situacao,
        long diasAtraso,
        BigDecimal multa
) {
}
