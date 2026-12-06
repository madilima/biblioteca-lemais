// Tipos que espelham os JSONs da API (os records *Response do back-end).

export type Categoria = 'COMUM' | 'DIDATICO' | 'RARO';
export type StatusLivro = 'DISPONIVEL' | 'EMPRESTADO' | 'INATIVO';
export type StatusEmprestimo = 'EM_ABERTO' | 'CONCLUIDO';
export type Situacao = 'EM_DIA' | 'EM_ATRASO';
export type StatusMulta = 'PENDENTE' | 'PAGA';

export const CATEGORIAS: Categoria[] = ['COMUM', 'DIDATICO', 'RARO'];
export const STATUS_LIVRO: StatusLivro[] = ['DISPONIVEL', 'EMPRESTADO', 'INATIVO'];

export interface Livro {
  id: number;
  titulo: string;
  autor: string;
  isbn: string;
  categoria: Categoria;
  status: StatusLivro;
}

// No cadastro o servidor define id e status; na edição o ISBN não muda.
export type NovoLivro = Omit<Livro, 'id' | 'status'>;
export type LivroAlterado = Omit<Livro, 'id' | 'isbn'>;

// String vazia = sem filtro.
export type LivroFiltro = {
  titulo: string;
  isbn: string;
  categoria: '' | Categoria;
  status: '' | StatusLivro;
};

export interface Usuario {
  id: number;
  nome: string;
  email: string;
  ativo: boolean;
}

// Datas chegam como texto ISO ("2026-11-15"); o pipe "date" formata na tela.
export interface Emprestimo {
  id: number;
  livroId: number;
  livroTitulo: string;
  usuarioId: number;
  usuarioNome: string;
  dataRetirada: string;
  dataPrevistaDevolucao: string;
  dataDevolucao: string | null;
  renovacoes: number;
  status: StatusEmprestimo;
  situacao: Situacao;
  diasAtraso: number;
  multa: number;
}

export interface Multa {
  id: number;
  emprestimoId: number;
  usuarioId: number;
  usuarioNome: string;
  livroTitulo: string;
  valor: number;
  dataGeracao: string;
  dataPagamento: string | null;
  status: StatusMulta;
}

export interface UsuarioSituacao {
  usuario: Usuario;
  podeEmprestar: boolean;
  impedimentos: string[];
  emprestimosEmAberto: Emprestimo[];
  multasPendentes: Multa[];
  totalMultasPendentes: number;
  multaPrevista: number;
}
