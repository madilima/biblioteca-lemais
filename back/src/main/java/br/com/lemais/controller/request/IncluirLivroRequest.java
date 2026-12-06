package br.com.lemais.controller.request;

import br.com.lemais.domain.CategoriaLivro;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

/**
 * Exemplo: { "titulo": "...", "autor": "...", "isbn": "9788535902771", "categoria": "COMUM" }
 * Não tem status: todo livro novo começa DISPONIVEL.
 */
public record IncluirLivroRequest(

        @NotBlank(message = "O título é obrigatório")
        @Size(max = 255, message = "O título deve ter no máximo 255 caracteres")
        String titulo,

        @NotBlank(message = "O autor é obrigatório")
        @Size(max = 255, message = "O autor deve ter no máximo 255 caracteres")
        String autor,

        // ISBN-10 (9 dígitos + dígito verificador, que pode ser X) ou ISBN-13.
        @NotBlank(message = "O ISBN é obrigatório")
        @Pattern(regexp = "\\d{9}[\\dXx]|\\d{13}", message = "O ISBN deve ter 10 ou 13 dígitos, sem traços")
        String isbn,

        @NotNull(message = "A categoria é obrigatória")
        CategoriaLivro categoria
) {
}
