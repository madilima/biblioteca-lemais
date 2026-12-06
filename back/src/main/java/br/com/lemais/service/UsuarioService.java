package br.com.lemais.service;

import br.com.lemais.controller.request.IncluirUsuarioRequest;
import br.com.lemais.controller.response.EmprestimoResponse;
import br.com.lemais.controller.response.MultaResponse;
import br.com.lemais.controller.response.UsuarioResponse;
import br.com.lemais.controller.response.UsuarioSituacaoResponse;
import br.com.lemais.domain.Emprestimo;
import br.com.lemais.domain.Multa;
import br.com.lemais.domain.RegrasEmprestimo;
import br.com.lemais.domain.StatusEmprestimo;
import br.com.lemais.domain.StatusMulta;
import br.com.lemais.domain.Usuario;
import br.com.lemais.exception.ConflitoException;
import br.com.lemais.exception.RecursoNaoEncontradoException;
import br.com.lemais.exception.RegraNegocioException;
import br.com.lemais.mapper.EmprestimoMapper;
import br.com.lemais.mapper.MultaMapper;
import br.com.lemais.mapper.UsuarioMapper;
import br.com.lemais.repository.EmprestimoRepository;
import br.com.lemais.repository.MultaRepository;
import br.com.lemais.repository.UsuarioRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.LocalDate;
import java.util.List;

@Service
@RequiredArgsConstructor
public class UsuarioService {

    private final UsuarioRepository usuarioRepository;
    private final EmprestimoRepository emprestimoRepository;
    private final MultaRepository multaRepository;
    private final Clock clock;

    @Transactional
    public UsuarioResponse incluir(IncluirUsuarioRequest request) {
        Usuario usuario = new Usuario(request.nome(), request.email());

        if (usuarioRepository.existsByEmail(usuario.getEmail())) {
            throw new ConflitoException("Já existe um usuário cadastrado com o e-mail " + usuario.getEmail());
        }

        return UsuarioMapper.toResponse(usuarioRepository.save(usuario));
    }

    @Transactional(readOnly = true)
    public List<UsuarioResponse> listar() {
        return usuarioRepository.findAllByOrderByNomeAsc().stream()
                .map(UsuarioMapper::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public UsuarioResponse detalhar(Long id) {
        return UsuarioMapper.toResponse(buscarUsuario(id));
    }

    /** Empréstimos em aberto, multas pendentes e se o usuário pode pegar outro livro. */
    @Transactional(readOnly = true)
    public UsuarioSituacaoResponse situacao(Long id) {
        Usuario usuario = buscarUsuario(id);
        LocalDate hoje = LocalDate.now(clock);

        List<Emprestimo> emprestimosEmAberto = emprestimoRepository.listarPorUsuario(id, StatusEmprestimo.EM_ABERTO);
        List<Multa> multasPendentes = multaRepository.buscar(id, StatusMulta.PENDENTE);

        List<String> impedimentos = RegrasEmprestimo.impedimentos(
                usuario, emprestimosEmAberto, !multasPendentes.isEmpty(), hoje);

        List<EmprestimoResponse> emprestimos = emprestimosEmAberto.stream()
                .map(emprestimo -> EmprestimoMapper.toResponse(emprestimo, hoje, emprestimo.calcularMulta(hoje)))
                .toList();

        List<MultaResponse> multas = multasPendentes.stream()
                .map(MultaMapper::toResponse)
                .toList();

        BigDecimal totalMultasPendentes = multasPendentes.stream()
                .map(Multa::getValor)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        BigDecimal multaPrevista = emprestimos.stream()
                .map(EmprestimoResponse::multa)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        return new UsuarioSituacaoResponse(
                UsuarioMapper.toResponse(usuario),
                impedimentos.isEmpty(),
                impedimentos,
                emprestimos,
                multas,
                totalMultasPendentes,
                multaPrevista);
    }

    @Transactional
    public UsuarioResponse ativar(Long id) {
        Usuario usuario = buscarUsuario(id);
        usuario.ativar();
        return UsuarioMapper.toResponse(usuario);
    }

    /** Um usuário com livros em mãos precisa devolvê-los antes de ser inativado. */
    @Transactional
    public UsuarioResponse inativar(Long id) {
        Usuario usuario = buscarUsuario(id);

        if (emprestimoRepository.existsByUsuarioIdAndStatus(id, StatusEmprestimo.EM_ABERTO)) {
            throw new RegraNegocioException("O usuário possui empréstimos em aberto e não pode ser inativado");
        }

        usuario.inativar();
        return UsuarioMapper.toResponse(usuario);
    }

    private Usuario buscarUsuario(Long id) {
        return usuarioRepository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Usuário não encontrado"));
    }
}
