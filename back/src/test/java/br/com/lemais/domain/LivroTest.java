package br.com.lemais.domain;

import br.com.lemais.exception.RegraNegocioException;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class LivroTest {

    @Test
    void livroNovoComecaDisponivelComDadosNormalizados() {
        Livro livro = new Livro("  Dom Casmurro ", " Machado de Assis ", "853590277x", CategoriaLivro.COMUM);

        assertThat(livro.getTitulo()).isEqualTo("Dom Casmurro");
        assertThat(livro.getAutor()).isEqualTo("Machado de Assis");
        assertThat(livro.getIsbn()).isEqualTo("853590277X");
        assertThat(livro.isDisponivel()).isTrue();
    }

    @Test
    void livroDisponivelPodeMudarTodosOsDadosEFicarInativo() {
        Livro livro = novoLivro();

        livro.alterar("Dom Casmurro (ed. revisada)", "Machado de Assis", CategoriaLivro.RARO, StatusLivro.INATIVO);

        assertThat(livro.getTitulo()).isEqualTo("Dom Casmurro (ed. revisada)");
        assertThat(livro.getCategoria()).isEqualTo(CategoriaLivro.RARO);
        assertThat(livro.getStatus()).isEqualTo(StatusLivro.INATIVO);
    }

    @Test
    void naoDeveMarcarComoEmprestadoManualmente() {
        Livro livro = novoLivro();

        assertThatThrownBy(() -> livro.alterar("Dom Casmurro", "Machado de Assis",
                CategoriaLivro.COMUM, StatusLivro.EMPRESTADO))
                .isInstanceOf(RegraNegocioException.class)
                .hasMessageContaining("EMPRESTADO");
    }

    @Test
    void livroEmprestadoSoPodeCorrigirTituloEAutor() {
        Livro livro = novoLivro();
        new Emprestimo(livro, new Usuario("Ana", "ana@email.com"), LocalDate.of(2026, 11, 10));

        livro.alterar("Dom Casmurro - 2ª ed.", "Machado de Assis", CategoriaLivro.COMUM, StatusLivro.EMPRESTADO);
        assertThat(livro.getTitulo()).isEqualTo("Dom Casmurro - 2ª ed.");

        assertThatThrownBy(() -> livro.alterar("Dom Casmurro", "Machado de Assis",
                CategoriaLivro.DIDATICO, StatusLivro.EMPRESTADO))
                .isInstanceOf(RegraNegocioException.class)
                .hasMessageContaining("está emprestado");
    }

    private static Livro novoLivro() {
        return new Livro("Dom Casmurro", "Machado de Assis", "9788535902771", CategoriaLivro.COMUM);
    }
}
