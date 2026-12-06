package br.com.lemais.domain;

import br.com.lemais.exception.RegraNegocioException;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Version;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

/**
 * Livro do acervo.
 *
 * Não há setters públicos: o estado só muda pelos métodos abaixo, que aplicam
 * as regras de negócio. Assim é impossível, por exemplo, marcar um livro como
 * EMPRESTADO sem existir um empréstimo.
 */
@Entity
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED) // exigido pelo JPA
public class Livro {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String titulo;
    private String autor;
    private String isbn;

    @Enumerated(EnumType.STRING)
    private CategoriaLivro categoria;

    @Enumerated(EnumType.STRING)
    private StatusLivro status;

    // Incrementada pelo Hibernate a cada UPDATE. Se duas transações alterarem o
    // mesmo livro ao mesmo tempo, a segunda falha em vez de sobrescrever a primeira.
    @Version
    private Long versao;

    public Livro(String titulo, String autor, String isbn, CategoriaLivro categoria) {
        this.titulo = titulo.trim();
        this.autor = autor.trim();
        this.isbn = isbn.trim().toUpperCase();
        this.categoria = categoria;
        this.status = StatusLivro.DISPONIVEL;
    }

    public boolean isDisponivel() {
        return status == StatusLivro.DISPONIVEL;
    }

    public boolean isEmprestado() {
        return status == StatusLivro.EMPRESTADO;
    }

    /**
     * Livro emprestado: só título e autor podem ser corrigidos (mudar a categoria
     * mudaria o prazo e a multa de um empréstimo em andamento).
     * Livro não emprestado: o status não pode virar EMPRESTADO "na mão".
     */
    public void alterar(String titulo, String autor, CategoriaLivro categoria, StatusLivro status) {
        if (isEmprestado() && (categoria != this.categoria || status != this.status)) {
            throw new RegraNegocioException(
                    "O livro está emprestado: categoria e status só podem ser alterados depois da devolução");
        }
        if (!isEmprestado() && status == StatusLivro.EMPRESTADO) {
            throw new RegraNegocioException(
                    "O status EMPRESTADO é definido automaticamente ao registrar um empréstimo");
        }

        this.titulo = titulo.trim();
        this.autor = autor.trim();
        this.categoria = categoria;
        this.status = status;
    }

    // Visibilidade de pacote: só o Emprestimo (mesmo pacote) empresta e devolve o livro.
    void emprestar() {
        if (!isDisponivel()) {
            throw new RegraNegocioException(
                    "O livro \"" + titulo + "\" não está disponível para empréstimo (status atual: " + status + ")");
        }
        this.status = StatusLivro.EMPRESTADO;
    }

    void devolver() {
        this.status = StatusLivro.DISPONIVEL;
    }
}
