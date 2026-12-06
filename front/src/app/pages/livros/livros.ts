import { Component, inject, OnInit, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { ApiService } from '../../api.service';
import { Categoria, CATEGORIAS, Livro, LivroFiltro, STATUS_LIVRO, StatusLivro } from '../../models';
import { Avisos, PainelAvisos } from '../../shared/avisos';
import { Icone } from '../../shared/icone';
import { RotuloPipe } from '../../shared/rotulo.pipe';

/**
 * Página /livros: cadastro, edição, busca e remoção.
 * O mesmo formulário serve para "novo" e "editar": editandoId null = cadastrando.
 */
@Component({
  imports: [FormsModule, Icone, PainelAvisos, RotuloPipe],
  selector: 'app-livros',
  templateUrl: './livros.html',
})
export class Livros implements OnInit {
  private readonly api = inject(ApiService);

  protected readonly avisos = new Avisos();
  protected readonly categorias = CATEGORIAS;
  protected readonly statusLivro = STATUS_LIVRO;
  // EMPRESTADO não aparece na edição: esse status só muda ao emprestar/devolver.
  protected readonly statusEditaveis: StatusLivro[] = ['DISPONIVEL', 'INATIVO'];

  protected readonly livros = signal<Livro[]>([]);
  protected readonly editandoId = signal<number | null>(null);
  protected readonly formularioAberto = signal(false);
  protected editandoEmprestado = false;

  protected filtro = this.filtroVazio();
  protected formulario = this.formularioVazio();

  ngOnInit(): void {
    this.buscar();
  }

  protected buscar(): void {
    this.api.buscarLivros(this.filtro).subscribe({
      next: (livros) => this.livros.set(livros),
      error: (erro) => this.avisos.falha(erro),
    });
  }

  protected limparFiltro(): void {
    this.filtro = this.filtroVazio();
    this.buscar();
  }

  protected editar(livro: Livro): void {
    const { titulo, autor, isbn, categoria, status } = livro;
    this.formulario = { titulo, autor, isbn, categoria, status };
    this.editandoEmprestado = livro.status === 'EMPRESTADO';
    this.editandoId.set(livro.id);
    this.formularioAberto.set(true);
    window.scrollTo({ top: 0, behavior: 'smooth' });
  }

  protected novo(): void {
    this.cancelar();
    this.formularioAberto.set(true);
  }

  protected cancelar(): void {
    this.formulario = this.formularioVazio();
    this.editandoEmprestado = false;
    this.editandoId.set(null);
    this.formularioAberto.set(false);
  }

  protected salvar(): void {
    const id = this.editandoId();
    const { titulo, autor, isbn, categoria, status } = this.formulario;

    const requisicao =
      id === null
        ? this.api.incluirLivro({ titulo, autor, isbn, categoria })
        : this.api.alterarLivro(id, { titulo, autor, categoria, status });

    requisicao.subscribe({
      next: (livro) => {
        this.avisos.ok(id === null ? `"${livro.titulo}" cadastrado` : `"${livro.titulo}" atualizado`);
        this.cancelar();
        this.buscar();
      },
      error: (erro) => this.avisos.falha(erro),
    });
  }

  protected remover(livro: Livro): void {
    if (!confirm(`Remover "${livro.titulo}" do acervo?`)) {
      return;
    }
    this.api.removerLivro(livro.id).subscribe({
      next: () => {
        this.avisos.ok(`"${livro.titulo}" removido`);
        this.buscar();
      },
      error: (erro) => this.avisos.falha(erro),
    });
  }

  private filtroVazio(): LivroFiltro {
    return { titulo: '', isbn: '', categoria: '', status: '' };
  }

  private formularioVazio() {
    return {
      titulo: '',
      autor: '',
      isbn: '',
      categoria: 'COMUM' as Categoria,
      status: 'DISPONIVEL' as StatusLivro,
    };
  }
}
