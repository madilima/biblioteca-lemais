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
import jakarta.persistence.OneToOne;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * Multa gerada quando um livro é devolvido com atraso. Enquanto estiver
 * PENDENTE, o usuário não pode pegar novos livros nem renovar empréstimos.
 */
@Entity
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Multa {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "emprestimo_id")
    private Emprestimo emprestimo;

    private BigDecimal valor;
    private LocalDate dataGeracao;
    private LocalDate dataPagamento;

    @Enumerated(EnumType.STRING)
    private StatusMulta status;

    // Visibilidade de pacote: multas só nascem pela devolução de um Emprestimo.
    Multa(Emprestimo emprestimo, BigDecimal valor, LocalDate dataGeracao) {
        this.emprestimo = emprestimo;
        this.valor = valor;
        this.dataGeracao = dataGeracao;
        this.status = StatusMulta.PENDENTE;
    }

    public boolean isPendente() {
        return status == StatusMulta.PENDENTE;
    }

    public void pagar(LocalDate hoje) {
        if (!isPendente()) {
            throw new RegraNegocioException("Esta multa já foi paga");
        }
        this.status = StatusMulta.PAGA;
        this.dataPagamento = hoje;
    }
}
