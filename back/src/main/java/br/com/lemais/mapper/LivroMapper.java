package br.com.lemais.mapper;

import br.com.lemais.controller.response.LivroResponse;
import br.com.lemais.domain.Livro;

/** Converte entidades em DTOs, deixando os services focados nas regras. */
public final class LivroMapper {

    private LivroMapper() {
    }

    public static LivroResponse toResponse(Livro livro) {
        return new LivroResponse(
                livro.getId(),
                livro.getTitulo(),
                livro.getAutor(),
                livro.getIsbn(),
                livro.getCategoria(),
                livro.getStatus());
    }
}
