package br.com.lemais.controller.request;

import jakarta.validation.constraints.NotNull;

/**
 * Exemplo: { "livroId": 1, "usuarioId": 2 }
 * Datas e status são definidos pelo servidor, nunca pelo cliente.
 */
public record IncluirEmprestimoRequest(

        @NotNull(message = "O livroId é obrigatório")
        Long livroId,

        @NotNull(message = "O usuarioId é obrigatório")
        Long usuarioId
) {
}
