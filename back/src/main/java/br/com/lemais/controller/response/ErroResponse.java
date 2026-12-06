package br.com.lemais.controller.response;

/** Formato padrão de erro da API: { "mensagem": "Livro não encontrado" } */
public record ErroResponse(String mensagem) {
}
