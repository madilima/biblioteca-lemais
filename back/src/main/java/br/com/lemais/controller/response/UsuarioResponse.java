package br.com.lemais.controller.response;

public record UsuarioResponse(
        Long id,
        String nome,
        String email,
        boolean ativo
) {
}
