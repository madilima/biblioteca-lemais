package br.com.lemais.controller.response;

import java.math.BigDecimal;
import java.util.List;

/**
 * "Extrato" do usuário: o que ele tem em mãos, o que deve e se pode pegar
 * outro livro (com os motivos, quando não pode).
 */
public record UsuarioSituacaoResponse(
        UsuarioResponse usuario,
        boolean podeEmprestar,
        List<String> impedimentos,
        List<EmprestimoResponse> emprestimosEmAberto,
        List<MultaResponse> multasPendentes,
        // Soma das multas já geradas e ainda não pagas.
        BigDecimal totalMultasPendentes,
        // Quanto seria cobrado se todos os livros em atraso fossem devolvidos hoje.
        BigDecimal multaPrevista
) {
}
