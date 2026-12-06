package br.com.lemais.service;

import br.com.lemais.controller.request.IncluirEmprestimoRequest;
import br.com.lemais.controller.response.EmprestimoResponse;
import br.com.lemais.domain.Emprestimo;
import br.com.lemais.domain.Livro;
import br.com.lemais.domain.Multa;
import br.com.lemais.domain.RegrasEmprestimo;
import br.com.lemais.domain.StatusEmprestimo;
import br.com.lemais.domain.StatusMulta;
import br.com.lemais.domain.Usuario;
import br.com.lemais.exception.RecursoNaoEncontradoException;
import br.com.lemais.exception.RegraNegocioException;
import br.com.lemais.mapper.EmprestimoMapper;
import br.com.lemais.repository.EmprestimoRepository;
import br.com.lemais.repository.LivroRepository;
import br.com.lemais.repository.MultaRepository;
import br.com.lemais.repository.UsuarioRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * Orquestra os casos de uso de empréstimo. As regras em si ficam nas entidades
 * (Emprestimo, Livro, Multa) e em RegrasEmprestimo; aqui buscamos os dados,
 * chamamos o domínio e salvamos o resultado.
 */
@Service
@RequiredArgsConstructor
public class EmprestimoService {

    private final EmprestimoRepository emprestimoRepository;
    private final LivroRepository livroRepository;
    private final UsuarioRepository usuarioRepository;
    private final MultaRepository multaRepository;
    private final Clock clock;

    /** Tudo na mesma transação: ou o empréstimo é criado e o livro muda de status, ou nada acontece. */
    @Transactional
    public EmprestimoResponse incluir(IncluirEmprestimoRequest request) {
        Usuario usuario = usuarioRepository.findById(request.usuarioId())
                .orElseThrow(() -> new RecursoNaoEncontradoException("Usuário não encontrado"));
        Livro livro = livroRepository.findById(request.livroId())
                .orElseThrow(() -> new RecursoNaoEncontradoException("Livro não encontrado"));
        LocalDate hoje = LocalDate.now(clock);

        List<Emprestimo> emprestimosEmAberto =
                emprestimoRepository.listarPorUsuario(usuario.getId(), StatusEmprestimo.EM_ABERTO);
        boolean possuiMultaPendente = possuiMultaPendente(usuario);

        List<String> impedimentos =
                RegrasEmprestimo.impedimentos(usuario, emprestimosEmAberto, possuiMultaPendente, hoje);
        if (!impedimentos.isEmpty()) {
            throw new RegraNegocioException(String.join("; ", impedimentos));
        }

        // O construtor verifica se o livro está disponível e o marca como EMPRESTADO.
        Emprestimo emprestimo = emprestimoRepository.save(new Emprestimo(livro, usuario, hoje));

        return EmprestimoMapper.toResponse(emprestimo, hoje, BigDecimal.ZERO);
    }

    /** Fecha o empréstimo, libera o livro e, se houve atraso, registra a multa pendente. */
    @Transactional
    public EmprestimoResponse devolver(Long id) {
        Emprestimo emprestimo = buscarEmprestimo(id);
        LocalDate hoje = LocalDate.now(clock);

        Optional<Multa> multa = emprestimo.devolver(hoje);
        multa.ifPresent(multaRepository::save);

        BigDecimal valorMulta = multa.map(Multa::getValor).orElse(BigDecimal.ZERO);
        return EmprestimoMapper.toResponse(emprestimo, hoje, valorMulta);
    }

    @Transactional
    public EmprestimoResponse renovar(Long id) {
        Emprestimo emprestimo = buscarEmprestimo(id);
        LocalDate hoje = LocalDate.now(clock);

        if (possuiMultaPendente(emprestimo.getUsuario())) {
            throw new RegraNegocioException("O usuário possui multa pendente e não pode renovar empréstimos");
        }

        emprestimo.renovar(hoje);

        return EmprestimoMapper.toResponse(emprestimo, hoje, BigDecimal.ZERO);
    }

    /**
     * Lista do prazo mais próximo para o mais distante. São duas consultas no total:
     * uma para os empréstimos (com livro e usuário) e outra para as multas dos concluídos.
     */
    @Transactional(readOnly = true)
    public List<EmprestimoResponse> listar(StatusEmprestimo status) {
        LocalDate hoje = LocalDate.now(clock);
        List<Emprestimo> emprestimos = emprestimoRepository.listar(status);
        Map<Long, BigDecimal> multasPorEmprestimo = buscarMultasGeradas(emprestimos);

        return emprestimos.stream()
                .map(emprestimo -> {
                    BigDecimal multa = emprestimo.isEmAberto()
                            ? emprestimo.calcularMulta(hoje)
                            : multasPorEmprestimo.getOrDefault(emprestimo.getId(), BigDecimal.ZERO);
                    return EmprestimoMapper.toResponse(emprestimo, hoje, multa);
                })
                .toList();
    }

    private Map<Long, BigDecimal> buscarMultasGeradas(List<Emprestimo> emprestimos) {
        List<Long> concluidos = emprestimos.stream()
                .filter(emprestimo -> !emprestimo.isEmAberto())
                .map(Emprestimo::getId)
                .toList();

        if (concluidos.isEmpty()) {
            return Map.of();
        }

        return multaRepository.findByEmprestimoIdIn(concluidos).stream()
                .collect(Collectors.toMap(multa -> multa.getEmprestimo().getId(), Multa::getValor));
    }

    private boolean possuiMultaPendente(Usuario usuario) {
        return multaRepository.existsByEmprestimoUsuarioIdAndStatus(usuario.getId(), StatusMulta.PENDENTE);
    }

    private Emprestimo buscarEmprestimo(Long id) {
        return emprestimoRepository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Empréstimo não encontrado"));
    }
}
