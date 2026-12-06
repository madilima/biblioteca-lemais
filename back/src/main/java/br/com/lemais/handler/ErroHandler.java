package br.com.lemais.handler;

import br.com.lemais.controller.response.ErroResponse;
import br.com.lemais.exception.ConflitoException;
import br.com.lemais.exception.RecursoNaoEncontradoException;
import br.com.lemais.exception.RegraNegocioException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.dao.OptimisticLockingFailureException;
import org.springframework.http.HttpStatus;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

import java.util.stream.Collectors;

/**
 * Converte as exceções da aplicação em respostas HTTP com um formato único:
 *   { "mensagem": "Livro não encontrado" }
 */
@RestControllerAdvice
public class ErroHandler {

    @ExceptionHandler(RecursoNaoEncontradoException.class)
    @ResponseStatus(HttpStatus.NOT_FOUND)
    public ErroResponse tratarNaoEncontrado(RecursoNaoEncontradoException e) {
        return new ErroResponse(e.getMessage());
    }

    @ExceptionHandler(RegraNegocioException.class)
    @ResponseStatus(HttpStatus.UNPROCESSABLE_CONTENT)
    public ErroResponse tratarRegraNegocio(RegraNegocioException e) {
        return new ErroResponse(e.getMessage());
    }

    @ExceptionHandler(ConflitoException.class)
    @ResponseStatus(HttpStatus.CONFLICT)
    public ErroResponse tratarConflito(ConflitoException e) {
        return new ErroResponse(e.getMessage());
    }

    /** Falhas do @Valid: junta as mensagens de todos os campos inválidos. */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public ErroResponse tratarCamposInvalidos(MethodArgumentNotValidException e) {
        String mensagem = e.getBindingResult().getFieldErrors().stream()
                .map(erro -> erro.getDefaultMessage())
                .sorted()
                .collect(Collectors.joining("; "));
        return new ErroResponse(mensagem);
    }

    /** JSON com sintaxe quebrada ou valor de enum que não existe (ex.: "categoria": "FICCAO"). */
    @ExceptionHandler(HttpMessageNotReadableException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public ErroResponse tratarCorpoInvalido() {
        return new ErroResponse("Corpo da requisição inválido. Confira o JSON e os valores enviados");
    }

    /** Parâmetro de URL com tipo errado, ex.: /livros/abc ou /livros?status=QUALQUER. */
    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public ErroResponse tratarParametroInvalido(MethodArgumentTypeMismatchException e) {
        return new ErroResponse("Valor inválido para o parâmetro '" + e.getName() + "': " + e.getValue());
    }

    /** Duas operações alteraram o mesmo registro ao mesmo tempo (ver @Version em Livro). */
    @ExceptionHandler(OptimisticLockingFailureException.class)
    @ResponseStatus(HttpStatus.CONFLICT)
    public ErroResponse tratarConcorrencia() {
        return new ErroResponse("O registro foi alterado por outra operação. Atualize a página e tente novamente");
    }

    /** Última barreira: uma restrição do banco (UNIQUE, FOREIGN KEY...) foi violada. */
    @ExceptionHandler(DataIntegrityViolationException.class)
    @ResponseStatus(HttpStatus.CONFLICT)
    public ErroResponse tratarIntegridade() {
        return new ErroResponse("A operação viola uma restrição do banco de dados");
    }
}
