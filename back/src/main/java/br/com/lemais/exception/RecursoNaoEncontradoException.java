package br.com.lemais.exception;

/** O recurso pedido (livro, usuário, empréstimo, multa) não existe. Vira HTTP 404. */
public class RecursoNaoEncontradoException extends RuntimeException {

    public RecursoNaoEncontradoException(String mensagem) {
        super(mensagem);
    }
}
