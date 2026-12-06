package br.com.lemais.domain;

/**
 * Situação em relação ao prazo. Não é gravada no banco porque depende da data:
 * um empréstimo EM_DIA hoje pode estar EM_ATRASO amanhã sem ninguém mexer nele.
 * Para empréstimos concluídos, indica se a devolução aconteceu depois do prazo.
 */
public enum SituacaoEmprestimo {
    EM_DIA,
    EM_ATRASO
}
