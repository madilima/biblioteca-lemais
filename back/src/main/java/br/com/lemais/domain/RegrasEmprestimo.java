package br.com.lemais.domain;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * Decide se um usuário pode pegar um novo livro emprestado.
 *
 * Devolve a lista de impedimentos (vazia = pode emprestar) em vez de lançar
 * exceção, para ser usada em dois lugares: ao registrar o empréstimo e na
 * tela de situação do usuário, que mostra todos os motivos de uma vez.
 */
public final class RegrasEmprestimo {

    public static final int LIMITE_EMPRESTIMOS_EM_ABERTO = 3;

    private RegrasEmprestimo() {
    }

    public static List<String> impedimentos(Usuario usuario,
                                            List<Emprestimo> emprestimosEmAberto,
                                            boolean possuiMultaPendente,
                                            LocalDate hoje) {
        List<String> impedimentos = new ArrayList<>();

        if (!usuario.isAtivo()) {
            impedimentos.add("O usuário está inativo");
        }

        if (possuiMultaPendente) {
            impedimentos.add("O usuário possui multa pendente de pagamento");
        }

        boolean possuiAtraso = emprestimosEmAberto.stream().anyMatch(emprestimo -> emprestimo.isAtrasado(hoje));
        if (possuiAtraso) {
            impedimentos.add("O usuário possui livro com devolução em atraso");
        }

        if (emprestimosEmAberto.size() >= LIMITE_EMPRESTIMOS_EM_ABERTO) {
            impedimentos.add("O usuário já possui " + LIMITE_EMPRESTIMOS_EM_ABERTO
                    + " empréstimos em aberto, que é o limite permitido");
        }

        return impedimentos;
    }
}
