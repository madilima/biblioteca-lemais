package br.com.lemais.controller.request;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/** Exemplo: { "nome": "Ana Souza", "email": "ana@email.com" } */
public record IncluirUsuarioRequest(

        @NotBlank(message = "O nome é obrigatório")
        @Size(max = 255, message = "O nome deve ter no máximo 255 caracteres")
        String nome,

        @NotBlank(message = "O e-mail é obrigatório")
        @Email(message = "O e-mail informado não é válido")
        @Size(max = 255, message = "O e-mail deve ter no máximo 255 caracteres")
        String email
) {
}
