package br.com.lemais.domain;

import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class RegrasEmprestimoTest {

    private static final LocalDate HOJE = LocalDate.of(2026, 11, 10);

    private final Usuario usuario = new Usuario("Ana Souza", "ana@email.com");

    @Test
    void usuarioAtivoESemPendenciasPodeEmprestar() {
        List<String> impedimentos = RegrasEmprestimo.impedimentos(usuario, List.of(emprestimoEmDia()), false, HOJE);

        assertThat(impedimentos).isEmpty();
    }

    @Test
    void usuarioInativoNaoPodeEmprestar() {
        usuario.inativar();

        List<String> impedimentos = RegrasEmprestimo.impedimentos(usuario, List.of(), false, HOJE);

        assertThat(impedimentos).containsExactly("O usuário está inativo");
    }

    @Test
    void usuarioComMultaPendenteNaoPodeEmprestar() {
        List<String> impedimentos = RegrasEmprestimo.impedimentos(usuario, List.of(), true, HOJE);

        assertThat(impedimentos).containsExactly("O usuário possui multa pendente de pagamento");
    }

    @Test
    void usuarioComLivroAtrasadoNaoPodeEmprestar() {
        Emprestimo atrasado = new Emprestimo(novoLivro(CategoriaLivro.RARO), usuario, HOJE.minusDays(10));

        List<String> impedimentos = RegrasEmprestimo.impedimentos(usuario, List.of(atrasado), false, HOJE);

        assertThat(impedimentos).containsExactly("O usuário possui livro com devolução em atraso");
    }

    @Test
    void usuarioNoLimiteDeEmprestimosNaoPodeEmprestar() {
        List<Emprestimo> tresEmprestimos = List.of(emprestimoEmDia(), emprestimoEmDia(), emprestimoEmDia());

        List<String> impedimentos = RegrasEmprestimo.impedimentos(usuario, tresEmprestimos, false, HOJE);

        assertThat(impedimentos).singleElement().asString().contains("limite");
    }

    @Test
    void deveListarTodosOsImpedimentosDeUmaVez() {
        usuario.inativar();
        Emprestimo atrasado = new Emprestimo(novoLivro(CategoriaLivro.RARO), usuario, HOJE.minusDays(10));

        List<String> impedimentos = RegrasEmprestimo.impedimentos(usuario, List.of(atrasado), true, HOJE);

        assertThat(impedimentos).hasSize(3);
    }

    private Emprestimo emprestimoEmDia() {
        return new Emprestimo(novoLivro(CategoriaLivro.COMUM), usuario, HOJE);
    }

    private static Livro novoLivro(CategoriaLivro categoria) {
        return new Livro("Livro de teste", "Autor", "9788535902771", categoria);
    }
}
