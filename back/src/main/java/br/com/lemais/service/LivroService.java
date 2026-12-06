package br.com.lemais.service;

import br.com.lemais.controller.request.AlterarLivroRequest;
import br.com.lemais.controller.request.IncluirLivroRequest;
import br.com.lemais.controller.response.LivroResponse;
import br.com.lemais.domain.CategoriaLivro;
import br.com.lemais.domain.Livro;
import br.com.lemais.domain.StatusLivro;
import br.com.lemais.exception.ConflitoException;
import br.com.lemais.exception.RecursoNaoEncontradoException;
import br.com.lemais.exception.RegraNegocioException;
import br.com.lemais.mapper.LivroMapper;
import br.com.lemais.repository.EmprestimoRepository;
import br.com.lemais.repository.LivroRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor // injeção pelo construtor, gerado pelo Lombok para os campos final
public class LivroService {

    private final LivroRepository livroRepository;
    private final EmprestimoRepository emprestimoRepository;

    @Transactional
    public LivroResponse incluir(IncluirLivroRequest request) {
        Livro livro = new Livro(request.titulo(), request.autor(), request.isbn(), request.categoria());

        if (livroRepository.existsByIsbn(livro.getIsbn())) {
            throw new ConflitoException("Já existe um livro cadastrado com o ISBN " + livro.getIsbn());
        }

        return LivroMapper.toResponse(livroRepository.save(livro));
    }

    /** Filtros vazios ("?titulo=") são tratados como "sem filtro". */
    @Transactional(readOnly = true)
    public List<LivroResponse> buscar(String titulo, String isbn, StatusLivro status, CategoriaLivro categoria) {
        return livroRepository.buscar(semEspacos(titulo), semEspacos(isbn), status, categoria).stream()
                .map(LivroMapper::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public LivroResponse detalhar(Long id) {
        return LivroMapper.toResponse(buscarLivro(id));
    }

    /**
     * Não é preciso chamar save(): a entidade foi carregada dentro da transação,
     * então o Hibernate detecta a mudança e faz o UPDATE ao final do método.
     */
    @Transactional
    public LivroResponse alterar(Long id, AlterarLivroRequest request) {
        Livro livro = buscarLivro(id);
        livro.alterar(request.titulo(), request.autor(), request.categoria(), request.status());
        return LivroMapper.toResponse(livro);
    }

    /**
     * Só remove livros sem histórico: apagar um livro já emprestado deixaria
     * empréstimos antigos sem referência. Para esses, a saída é o status INATIVO.
     */
    @Transactional
    public void remover(Long id) {
        Livro livro = buscarLivro(id);

        if (livro.isEmprestado()) {
            throw new RegraNegocioException("O livro não pode ser removido porque está emprestado");
        }
        if (emprestimoRepository.existsByLivroId(id)) {
            throw new RegraNegocioException("O livro não pode ser removido porque já tem histórico de empréstimos. "
                    + "Se não quiser mais usá-lo, altere o status para INATIVO");
        }

        livroRepository.delete(livro);
    }

    private Livro buscarLivro(Long id) {
        return livroRepository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Livro não encontrado"));
    }

    private static String semEspacos(String valor) {
        return valor == null || valor.isBlank() ? null : valor.trim();
    }
}
