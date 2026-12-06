package br.com.lemais.domain;

/**
 * DISPONIVEL -> pode ser emprestado;
 * EMPRESTADO -> está com um usuário (só muda ao emprestar e devolver);
 * INATIVO    -> fora de circulação (ex.: danificado). É a alternativa a excluir
 *               um livro que já tem histórico de empréstimos.
 */
public enum StatusLivro {
    DISPONIVEL,
    EMPRESTADO,
    INATIVO
}
