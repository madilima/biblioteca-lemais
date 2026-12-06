import { CurrencyPipe, DatePipe } from '@angular/common';
import { Component, computed, inject, OnInit, signal } from '@angular/core';
import { RouterLink } from '@angular/router';
import { forkJoin } from 'rxjs';
import { ApiService } from '../../api.service';
import { Emprestimo, Livro, Multa, Usuario } from '../../models';
import { Avisos, PainelAvisos } from '../../shared/avisos';
import { Icone } from '../../shared/icone';

/** Página inicial: números do dia e o que precisa de atenção (atrasos e devoluções próximas). */
@Component({
  imports: [CurrencyPipe, DatePipe, Icone, PainelAvisos, RouterLink],
  selector: 'app-painel',
  templateUrl: './painel.html',
})
export class Painel implements OnInit {
  private readonly api = inject(ApiService);

  protected readonly avisos = new Avisos();
  protected readonly hoje = new Date();
  protected readonly carregando = signal(true);

  private readonly livros = signal<Livro[]>([]);
  private readonly usuarios = signal<Usuario[]>([]);
  private readonly emprestimosEmAberto = signal<Emprestimo[]>([]);
  private readonly multasPendentes = signal<Multa[]>([]);

  protected readonly totalLivros = computed(() => this.livros().length);
  protected readonly livrosDisponiveis = computed(
    () => this.livros().filter((livro) => livro.status === 'DISPONIVEL').length,
  );
  // Percentual do acervo em circulação (desconsidera livros inativos).
  protected readonly ocupacao = computed(() => {
    const emCirculacao = this.livros().filter((livro) => livro.status !== 'INATIVO').length;
    const emprestados = this.livros().filter((livro) => livro.status === 'EMPRESTADO').length;
    return emCirculacao ? Math.round((emprestados / emCirculacao) * 100) : 0;
  });

  protected readonly totalEmprestimos = computed(() => this.emprestimosEmAberto().length);
  protected readonly atrasados = computed(() =>
    this.emprestimosEmAberto().filter((emprestimo) => emprestimo.situacao === 'EM_ATRASO'),
  );
  // A API já devolve ordenado pela data prevista, então os primeiros são os mais próximos.
  protected readonly proximasDevolucoes = computed(() =>
    this.emprestimosEmAberto()
      .filter((emprestimo) => emprestimo.situacao === 'EM_DIA')
      .slice(0, 5),
  );

  protected readonly usuariosAtivos = computed(
    () => this.usuarios().filter((usuario) => usuario.ativo).length,
  );
  protected readonly totalUsuarios = computed(() => this.usuarios().length);

  protected readonly quantidadeMultas = computed(() => this.multasPendentes().length);
  protected readonly valorMultas = computed(() =>
    this.multasPendentes().reduce((total, multa) => total + multa.valor, 0),
  );

  ngOnInit(): void {
    // forkJoin dispara as quatro requisições em paralelo e espera todas terminarem.
    forkJoin({
      livros: this.api.buscarLivros(),
      usuarios: this.api.listarUsuarios(),
      emprestimos: this.api.listarEmprestimos('EM_ABERTO'),
      multas: this.api.listarMultas('PENDENTE'),
    }).subscribe({
      next: ({ livros, usuarios, emprestimos, multas }) => {
        this.livros.set(livros);
        this.usuarios.set(usuarios);
        this.emprestimosEmAberto.set(emprestimos);
        this.multasPendentes.set(multas);
        this.carregando.set(false);
      },
      error: (erro) => {
        this.avisos.falha(erro);
        this.carregando.set(false);
      },
    });
  }
}
