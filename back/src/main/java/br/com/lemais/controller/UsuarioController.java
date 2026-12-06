package br.com.lemais.controller;

import br.com.lemais.controller.request.IncluirUsuarioRequest;
import br.com.lemais.controller.response.UsuarioResponse;
import br.com.lemais.controller.response.UsuarioSituacaoResponse;
import br.com.lemais.service.UsuarioService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/usuarios")
@RequiredArgsConstructor
public class UsuarioController {

    private final UsuarioService usuarioService;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public UsuarioResponse incluir(@Valid @RequestBody IncluirUsuarioRequest request) {
        return usuarioService.incluir(request);
    }

    @GetMapping
    public List<UsuarioResponse> listar() {
        return usuarioService.listar();
    }

    @GetMapping("/{id}")
    public UsuarioResponse detalhar(@PathVariable Long id) {
        return usuarioService.detalhar(id);
    }

    @GetMapping("/{id}/situacao")
    public UsuarioSituacaoResponse situacao(@PathVariable Long id) {
        return usuarioService.situacao(id);
    }

    @PatchMapping("/{id}/ativar")
    public UsuarioResponse ativar(@PathVariable Long id) {
        return usuarioService.ativar(id);
    }

    @PatchMapping("/{id}/inativar")
    public UsuarioResponse inativar(@PathVariable Long id) {
        return usuarioService.inativar(id);
    }
}
