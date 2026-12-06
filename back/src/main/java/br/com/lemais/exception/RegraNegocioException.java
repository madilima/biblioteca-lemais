package br.com.lemais.exception;

/**
 * A requisição está bem formada, mas uma regra da biblioteca impede a operação
 * (ex.: emprestar um livro indisponível). Vira HTTP 422.
 */
public class RegraNegocioException extends RuntimeException {

    public RegraNegocioException(String mensagem) {
        super(mensagem);
    }
}
