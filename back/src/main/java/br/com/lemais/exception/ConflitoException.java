package br.com.lemais.exception;

/** O dado enviado conflita com um já existente (ISBN ou e-mail repetido). Vira HTTP 409. */
public class ConflitoException extends RuntimeException {

    public ConflitoException(String mensagem) {
        super(mensagem);
    }
}
