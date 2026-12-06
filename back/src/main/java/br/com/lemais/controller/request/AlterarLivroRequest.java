package br.com.lemais.controller.request;

import br.com.lemais.domain.CategoriaLivro;
import br.com.lemais.domain.StatusLivro;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/** Não tem ISBN: ele não pode ser alterado depois do cadastro. */
public record AlterarLivroRequest(

        @NotBlank(message = "O título é obrigatório")
        @Size(max = 255, message = "O título deve ter no máximo 255 caracteres")
        String titulo,

        @NotBlank(message = "O autor é obrigatório")
        @Size(max = 255, message = "O autor deve ter no máximo 255 caracteres")
        String autor,

        @NotNull(message = "A categoria é obrigatória")
        CategoriaLivro categoria,

        @NotNull(message = "O status é obrigatório")
        StatusLivro status
) {
}
