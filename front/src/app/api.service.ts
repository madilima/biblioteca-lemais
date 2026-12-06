import { HttpClient, HttpParams } from '@angular/common/http';
import { inject, Injectable } from '@angular/core';
import {
  Emprestimo,
  Livro,
  LivroAlterado,
  LivroFiltro,
  Multa,
  NovoLivro,
  StatusEmprestimo,
  StatusMulta,
  Usuario,
  UsuarioSituacao,
} from './models';

const API_URL = 'http://localhost:8080';

/** Monta a query string só com os filtros preenchidos (ignora vazios). */
function parametros(filtros: Record<string, string | number | null | undefined>): HttpParams {
  let params = new HttpParams();
  for (const [campo, valor] of Object.entries(filtros)) {
    const texto = String(valor ?? '').trim();
    if (texto) {
      params = params.set(campo, texto);
    }
  }
  return params;
}

/** Todas as chamadas HTTP ao back-end ficam aqui; as páginas não usam o HttpClient direto. */
@Injectable({ providedIn: 'root' })
export class ApiService {
  private readonly http = inject(HttpClient);

  // ---------- Livros ----------

  buscarLivros(filtro: Partial<LivroFiltro> = {}) {
    return this.http.get<Livro[]>(`${API_URL}/livros`, { params: parametros(filtro) });
  }

  incluirLivro(livro: NovoLivro) {
    return this.http.post<Livro>(`${API_URL}/livros`, livro);
  }

  alterarLivro(id: number, livro: LivroAlterado) {
    return this.http.put<Livro>(`${API_URL}/livros/${id}`, livro);
  }

  removerLivro(id: number) {
    return this.http.delete<void>(`${API_URL}/livros/${id}`);
  }

  // ---------- Usuários ----------

  listarUsuarios() {
    return this.http.get<Usuario[]>(`${API_URL}/usuarios`);
  }

  incluirUsuario(usuario: Pick<Usuario, 'nome' | 'email'>) {
    return this.http.post<Usuario>(`${API_URL}/usuarios`, usuario);
  }

  situacaoUsuario(id: number) {
    return this.http.get<UsuarioSituacao>(`${API_URL}/usuarios/${id}/situacao`);
  }

  ativarUsuario(id: number) {
    return this.http.patch<Usuario>(`${API_URL}/usuarios/${id}/ativar`, {});
  }

  inativarUsuario(id: number) {
    return this.http.patch<Usuario>(`${API_URL}/usuarios/${id}/inativar`, {});
  }

  // ---------- Empréstimos ----------

  listarEmprestimos(status: '' | StatusEmprestimo = '') {
    return this.http.get<Emprestimo[]>(`${API_URL}/emprestimos`, { params: parametros({ status }) });
  }

  incluirEmprestimo(livroId: number, usuarioId: number) {
    return this.http.post<Emprestimo>(`${API_URL}/emprestimos`, { livroId, usuarioId });
  }

  devolverEmprestimo(id: number) {
    return this.http.patch<Emprestimo>(`${API_URL}/emprestimos/${id}/devolver`, {});
  }

  renovarEmprestimo(id: number) {
    return this.http.patch<Emprestimo>(`${API_URL}/emprestimos/${id}/renovar`, {});
  }

  // ---------- Multas ----------

  listarMultas(status: '' | StatusMulta = '') {
    return this.http.get<Multa[]>(`${API_URL}/multas`, { params: parametros({ status }) });
  }

  pagarMulta(id: number) {
    return this.http.patch<Multa>(`${API_URL}/multas/${id}/pagar`, {});
  }
}
