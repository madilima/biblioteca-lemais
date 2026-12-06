package br.com.lemais.domain;

import br.com.lemais.exception.RegraNegocioException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.time.LocalDate;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/**
 * Testes unitários das regras de empréstimo: não sobem o Spring nem o banco.
 * A data de "hoje" é fixa para o resultado não depender do dia da execução.
 */
class EmprestimoTest {

    private static final LocalDate HOJE = LocalDate.of(2026, 11, 10);

    @Test
    void deveDefinirOPrazoPelaCategoriaEMarcarOLivroComoEmprestado() {
        Livro livro = novoLivro(CategoriaLivro.DIDATICO);

        Emprestimo emprestimo = new Emprestimo(livro, novoUsuario(), HOJE);

        assertThat(emprestimo.getDataRetirada()).isEqualTo(HOJE);
        assertThat(emprestimo.getDataPrevistaDevolucao()).isEqualTo(HOJE.plusDays(7));
        assertThat(emprestimo.isEmAberto()).isTrue();
        assertThat(livro.getStatus()).isEqualTo(StatusLivro.EMPRESTADO);
    }

    @Test
    void naoDeveEmprestarUmLivroQueNaoEstaDisponivel() {
        Livro livro = novoLivro(CategoriaLivro.COMUM);
        new Emprestimo(livro, novoUsuario(), HOJE);

        assertThatThrownBy(() -> new Emprestimo(livro, novoUsuario(), HOJE))
                .isInstanceOf(RegraNegocioException.class)
                .hasMessageContaining("não está disponível");
    }

    @Test
    void naoDeveCobrarMultaNoDiaPrevisto() {
        Emprestimo emprestimo = novoEmprestimo(CategoriaLivro.RARO);
        LocalDate diaPrevisto = emprestimo.getDataPrevistaDevolucao();

        assertThat(emprestimo.calcularMulta(diaPrevisto)).isEqualByComparingTo("0");
        assertThat(emprestimo.isAtrasado(diaPrevisto)).isFalse();
        assertThat(emprestimo.situacao(diaPrevisto)).isEqualTo(SituacaoEmprestimo.EM_DIA);
    }

    @ParameterizedTest
    @CsvSource({"COMUM, 2.50", "DIDATICO, 5.00", "RARO, 15.00"})
    void deveCobrarMultaPorDiaDeAtrasoConformeACategoria(CategoriaLivro categoria, String multaEsperada) {
        Emprestimo emprestimo = novoEmprestimo(categoria);
        LocalDate cincoDiasDepois = emprestimo.getDataPrevistaDevolucao().plusDays(5);

        assertThat(emprestimo.calcularMulta(cincoDiasDepois)).isEqualByComparingTo(multaEsperada);
        assertThat(emprestimo.diasDeAtraso(cincoDiasDepois)).isEqualTo(5);
        assertThat(emprestimo.situacao(cincoDiasDepois)).isEqualTo(SituacaoEmprestimo.EM_ATRASO);
    }

    @Test
    void deveLimitarAMultaEmTrintaDiasDeAtraso() {
        Emprestimo emprestimo = novoEmprestimo(CategoriaLivro.COMUM);

        // 45 dias de atraso, mas só 30 são cobrados: 30 x R$ 0,50.
        LocalDate muitoDepois = emprestimo.getDataPrevistaDevolucao().plusDays(45);

        assertThat(emprestimo.calcularMulta(muitoDepois)).isEqualByComparingTo("15.00");
    }

    @Test
    void devolverNoPrazoNaoGeraMultaELiberaOLivro() {
        Livro livro = novoLivro(CategoriaLivro.COMUM);
        Emprestimo emprestimo = new Emprestimo(livro, novoUsuario(), HOJE);

        Optional<Multa> multa = emprestimo.devolver(HOJE.plusDays(3));

        assertThat(multa).isEmpty();
        assertThat(emprestimo.getStatus()).isEqualTo(StatusEmprestimo.CONCLUIDO);
        assertThat(emprestimo.getDataDevolucao()).isEqualTo(HOJE.plusDays(3));
        assertThat(livro.getStatus()).isEqualTo(StatusLivro.DISPONIVEL);
    }

    @Test
    void devolverComAtrasoGeraMultaPendente() {
        Emprestimo emprestimo = novoEmprestimo(CategoriaLivro.RARO);
        LocalDate devolucao = emprestimo.getDataPrevistaDevolucao().plusDays(2);

        Multa multa = emprestimo.devolver(devolucao).orElseThrow();

        assertThat(multa.getValor()).isEqualByComparingTo("6.00");
        assertThat(multa.isPendente()).isTrue();
        assertThat(multa.getDataGeracao()).isEqualTo(devolucao);
        // Depois da devolução, o atraso fica "congelado" na data em que o livro voltou.
        assertThat(emprestimo.diasDeAtraso(devolucao.plusDays(10))).isEqualTo(2);
        assertThat(emprestimo.isAtrasado(devolucao.plusDays(10))).isFalse();
    }

    @Test
    void naoDeveDevolverDuasVezes() {
        Emprestimo emprestimo = novoEmprestimo(CategoriaLivro.COMUM);
        emprestimo.devolver(HOJE);

        assertThatThrownBy(() -> emprestimo.devolver(HOJE))
                .isInstanceOf(RegraNegocioException.class)
                .hasMessage("Este empréstimo já foi devolvido");
    }

    @Test
    void renovarEstendeOPrazoPorMaisUmPeriodoDaCategoria() {
        Emprestimo emprestimo = novoEmprestimo(CategoriaLivro.COMUM);

        emprestimo.renovar(HOJE.plusDays(10));

        assertThat(emprestimo.getDataPrevistaDevolucao()).isEqualTo(HOJE.plusDays(28));
        assertThat(emprestimo.getRenovacoes()).isEqualTo(1);
    }

    @Test
    void naoDeveRenovarAlemDoLimite() {
        Emprestimo emprestimo = novoEmprestimo(CategoriaLivro.DIDATICO);
        emprestimo.renovar(HOJE);

        assertThatThrownBy(() -> emprestimo.renovar(HOJE))
                .isInstanceOf(RegraNegocioException.class)
                .hasMessageContaining("limite");
    }

    @Test
    void naoDeveRenovarUmEmprestimoAtrasado() {
        Emprestimo emprestimo = novoEmprestimo(CategoriaLivro.COMUM);
        LocalDate atrasado = emprestimo.getDataPrevistaDevolucao().plusDays(1);

        assertThatThrownBy(() -> emprestimo.renovar(atrasado))
                .isInstanceOf(RegraNegocioException.class)
                .hasMessageContaining("atraso");
    }

    @Test
    void naoDeveRenovarLivroRaro() {
        Emprestimo emprestimo = novoEmprestimo(CategoriaLivro.RARO);

        assertThatThrownBy(() -> emprestimo.renovar(HOJE))
                .isInstanceOf(RegraNegocioException.class)
                .hasMessageContaining("RARO");
    }

    @Test
    void multaSoPodeSerPagaUmaVez() {
        Emprestimo emprestimo = novoEmprestimo(CategoriaLivro.RARO);
        Multa multa = emprestimo.devolver(HOJE.plusDays(10)).orElseThrow();

        multa.pagar(HOJE.plusDays(11));

        assertThat(multa.getStatus()).isEqualTo(StatusMulta.PAGA);
        assertThat(multa.getDataPagamento()).isEqualTo(HOJE.plusDays(11));
        assertThatThrownBy(() -> multa.pagar(HOJE.plusDays(12)))
                .isInstanceOf(RegraNegocioException.class)
                .hasMessage("Esta multa já foi paga");
    }

    private static Emprestimo novoEmprestimo(CategoriaLivro categoria) {
        return new Emprestimo(novoLivro(categoria), novoUsuario(), HOJE);
    }

    private static Livro novoLivro(CategoriaLivro categoria) {
        return new Livro("Dom Casmurro", "Machado de Assis", "9788535902771", categoria);
    }

    private static Usuario novoUsuario() {
        return new Usuario("Ana Souza", "ana@email.com");
    }
}
