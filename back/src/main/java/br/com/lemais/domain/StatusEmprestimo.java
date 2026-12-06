package br.com.lemais.domain;

/** Ciclo de vida do empréstimo: EM_ABERTO até a devolução, depois CONCLUIDO. */
public enum StatusEmprestimo {
    EM_ABERTO,
    CONCLUIDO
}
