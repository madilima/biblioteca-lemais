package br.com.lemais.controller;

import br.com.lemais.controller.request.IncluirEmprestimoRequest;
import br.com.lemais.controller.response.EmprestimoResponse;
import br.com.lemais.domain.StatusEmprestimo;
import br.com.lemais.service.EmprestimoService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/emprestimos")
@RequiredArgsConstructor
public class EmprestimoController {

    private final EmprestimoService emprestimoService;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public EmprestimoResponse incluir(@Valid @RequestBody IncluirEmprestimoRequest request) {
        return emprestimoService.incluir(request);
    }

    /** GET /emprestimos?status=EM_ABERTO — sem status, lista todos. */
    @GetMapping
    public List<EmprestimoResponse> listar(@RequestParam(required = false) StatusEmprestimo status) {
        return emprestimoService.listar(status);
    }

    @PatchMapping("/{id}/devolver")
    public EmprestimoResponse devolver(@PathVariable Long id) {
        return emprestimoService.devolver(id);
    }

    @PatchMapping("/{id}/renovar")
    public EmprestimoResponse renovar(@PathVariable Long id) {
        return emprestimoService.renovar(id);
    }
}
