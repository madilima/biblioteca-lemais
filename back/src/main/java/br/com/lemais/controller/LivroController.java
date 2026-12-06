package br.com.lemais.controller;

import br.com.lemais.controller.request.AlterarLivroRequest;
import br.com.lemais.controller.request.IncluirLivroRequest;
import br.com.lemais.controller.response.LivroResponse;
import br.com.lemais.domain.CategoriaLivro;
import br.com.lemais.domain.StatusLivro;
import br.com.lemais.service.LivroService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/livros")
@RequiredArgsConstructor
public class LivroController {

    private final LivroService livroService;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public LivroResponse incluir(@Valid @RequestBody IncluirLivroRequest request) {
        return livroService.incluir(request);
    }

    /** GET /livros?titulo=&isbn=&status=&categoria= — todos os filtros são opcionais. */
    @GetMapping
    public List<LivroResponse> buscar(@RequestParam(required = false) String titulo,
                                      @RequestParam(required = false) String isbn,
                                      @RequestParam(required = false) StatusLivro status,
                                      @RequestParam(required = false) CategoriaLivro categoria) {
        return livroService.buscar(titulo, isbn, status, categoria);
    }

    @GetMapping("/{id}")
    public LivroResponse detalhar(@PathVariable Long id) {
        return livroService.detalhar(id);
    }

    @PutMapping("/{id}")
    public LivroResponse alterar(@PathVariable Long id, @Valid @RequestBody AlterarLivroRequest request) {
        return livroService.alterar(id, request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void remover(@PathVariable Long id) {
        livroService.remover(id);
    }
}
