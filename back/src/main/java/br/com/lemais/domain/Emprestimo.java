package br.com.lemais.domain;

import br.com.lemais.exception.RegraNegocioException;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.Optional;

/**
 * Empréstimo de um livro para um usuário. Concentra as regras de prazo,
 * renovação, devolução e cálculo de multa.
 *
 * Os métodos recebem a data de "hoje" como parâmetro em vez de chamar
 * LocalDate.now(): assim as regras ficam fáceis de testar com qualquer data.
 */
@Entity
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Emprestimo {

    public static final int LIMITE_RENOVACOES = 1;

    // Teto de dias cobrados: mesmo com 100 dias de atraso, cobra-se no máximo 30.
    public static final int LIMITE_DIAS_MULTA = 30;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // LAZY: o livro e o usuário só são carregados quando usados. Nas listagens,
    // os repositories usam JOIN FETCH para trazer tudo numa única consulta.
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "livro_id")
    private Livro livro;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "usuario_id")
    private Usuario usuario;

    private LocalDate dataRetirada;
    private LocalDate dataPrevistaDevolucao;
    private LocalDate dataDevolucao;
    private int renovacoes;

    @Enumerated(EnumType.STRING)
    private StatusEmprestimo status;

    /** Registra a retirada: o livro passa a EMPRESTADO e o prazo vem da categoria. */
    public Emprestimo(Livro livro, Usuario usuario, LocalDate hoje) {
        livro.emprestar();

        this.livro = livro;
        this.usuario = usuario;
        this.dataRetirada = hoje;
        this.dataPrevistaDevolucao = hoje.plusDays(livro.getCategoria().getPrazoDias());
        this.renovacoes = 0;
        this.status = StatusEmprestimo.EM_ABERTO;
    }

    public boolean isEmAberto() {
        return status == StatusEmprestimo.EM_ABERTO;
    }

    /** Ainda não devolvido e já passou da data prevista (no próprio dia ainda está em dia). */
    public boolean isAtrasado(LocalDate hoje) {
        return isEmAberto() && diasDeAtraso(hoje) > 0;
    }

    /** Dias de atraso até hoje ou, se já foi devolvido, até a data da devolução. */
    public long diasDeAtraso(LocalDate hoje) {
        LocalDate referencia = isEmAberto() ? hoje : dataDevolucao;
        long dias = ChronoUnit.DAYS.between(dataPrevistaDevolucao, referencia);
        return Math.max(dias, 0);
    }

    public SituacaoEmprestimo situacao(LocalDate hoje) {
        return diasDeAtraso(hoje) > 0 ? SituacaoEmprestimo.EM_ATRASO : SituacaoEmprestimo.EM_DIA;
    }

    /**
     * Multa por atraso = dias de atraso (até o teto) x valor diário da categoria.
     * Para um empréstimo em aberto, é quanto o usuário pagaria se devolvesse hoje.
     */
    public BigDecimal calcularMulta(LocalDate hoje) {
        long diasCobrados = Math.min(diasDeAtraso(hoje), LIMITE_DIAS_MULTA);
        return livro.getCategoria().getMultaPorDia().multiply(BigDecimal.valueOf(diasCobrados));
    }

    /**
     * Estende o prazo por mais um período da categoria. Só é permitido para
     * categorias renováveis, dentro do prazo e até o limite de renovações.
     */
    public void renovar(LocalDate hoje) {
        exigirEmAberto();

        CategoriaLivro categoria = livro.getCategoria();
        if (!categoria.isRenovavel()) {
            throw new RegraNegocioException("Livros da categoria " + categoria + " não podem ser renovados");
        }
        if (isAtrasado(hoje)) {
            throw new RegraNegocioException("Empréstimos em atraso não podem ser renovados. Devolva o livro");
        }
        if (renovacoes >= LIMITE_RENOVACOES) {
            throw new RegraNegocioException(
                    "Este empréstimo já foi renovado " + LIMITE_RENOVACOES + " vez, que é o limite permitido");
        }

        this.renovacoes++;
        this.dataPrevistaDevolucao = dataPrevistaDevolucao.plusDays(categoria.getPrazoDias());
    }

    /**
     * Fecha o empréstimo e libera o livro. Se houve atraso, gera uma multa
     * pendente (Optional vazio quando a devolução foi no prazo).
     */
    public Optional<Multa> devolver(LocalDate hoje) {
        exigirEmAberto();

        BigDecimal valorMulta = calcularMulta(hoje);

        this.dataDevolucao = hoje;
        this.status = StatusEmprestimo.CONCLUIDO;
        livro.devolver();

        if (valorMulta.signum() > 0) {
            return Optional.of(new Multa(this, valorMulta, hoje));
        }
        return Optional.empty();
    }

    private void exigirEmAberto() {
        if (!isEmAberto()) {
            throw new RegraNegocioException("Este empréstimo já foi devolvido");
        }
    }
}
