package br.com.lemais.mapper;

import br.com.lemais.controller.response.UsuarioResponse;
import br.com.lemais.domain.Usuario;

public final class UsuarioMapper {

    private UsuarioMapper() {
    }

    public static UsuarioResponse toResponse(Usuario usuario) {
        return new UsuarioResponse(
                usuario.getId(),
                usuario.getNome(),
                usuario.getEmail(),
                usuario.isAtivo());
    }
}
