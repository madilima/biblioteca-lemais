package br.com.lemais.mapper;

import br.com.lemais.controller.response.MultaResponse;
import br.com.lemais.domain.Emprestimo;
import br.com.lemais.domain.Multa;

public final class MultaMapper {

    private MultaMapper() {
    }

    public static MultaResponse toResponse(Multa multa) {
        Emprestimo emprestimo = multa.getEmprestimo();
        return new MultaResponse(
                multa.getId(),
                emprestimo.getId(),
                emprestimo.getUsuario().getId(),
                emprestimo.getUsuario().getNome(),
                emprestimo.getLivro().getTitulo(),
                multa.getValor(),
                multa.getDataGeracao(),
                multa.getDataPagamento(),
                multa.getStatus());
    }
}
