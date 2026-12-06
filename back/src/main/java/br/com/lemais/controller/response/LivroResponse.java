package br.com.lemais.controller.response;

import br.com.lemais.domain.CategoriaLivro;
import br.com.lemais.domain.StatusLivro;

public record LivroResponse(
        Long id,
        String titulo,
        String autor,
        String isbn,
        CategoriaLivro categoria,
        StatusLivro status
) {
}
