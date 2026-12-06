import { CurrencyPipe, DatePipe } from '@angular/common';
import { Component, inject, OnInit, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { ApiService } from '../../api.service';
import { Emprestimo, Livro, StatusEmprestimo, Usuario } from '../../models';
import { Avisos, PainelAvisos } from '../../shared/avisos';
import { Icone } from '../../shared/icone';
import { emData, emReais } from '../../shared/formatos';
import { RotuloPipe } from '../../shared/rotulo.pipe';

/** Página /emprestimos: registrar empréstimos, renovar, devolver e consultar o histórico. */
@Component({
  imports: [CurrencyPipe, DatePipe, FormsModule, Icone, PainelAvisos, RotuloPipe],
  selector: 'app-emprestimos',
  templateUrl: './emprestimos.html',
})
export class Emprestimos implements OnInit {
  private readonly api = inject(ApiService);

  protected readonly avisos = new Avisos();
  protected readonly emprestimos = signal<Emprestimo[]>([]);
  // Os selects só oferecem o que faz sentido: livros disponíveis e usuários ativos.
  protected readonly livrosDisponiveis = signal<Livro[]>([]);
  protected readonly usuariosAtivos = signal<Usuario[]>([]);

  protected livroId: number | null = null;
  protected usuarioId: number | null = null;
  protected filtroStatus: '' | StatusEmprestimo = 'EM_ABERTO';

  ngOnInit(): void {
    this.carregarOpcoes();
    this.carregarEmprestimos();
  }

  protected emprestar(): void {
    if (!this.livroId || !this.usuarioId) {
      this.avisos.alerta('Escolha o livro e o usuário');
      return;
    }
    this.api.incluirEmprestimo(this.livroId, this.usuarioId).subscribe({
      next: (emprestimo) => {
        this.avisos.ok(
          `"${emprestimo.livroTitulo}" emprestado para ${emprestimo.usuarioNome}. ` +
            `Devolver até ${emData(emprestimo.dataPrevistaDevolucao)}`,
        );
        this.livroId = null;
        this.carregarOpcoes();
        this.carregarEmprestimos();
      },
      error: (erro) => this.avisos.falha(erro),
    });
  }

  protected renovar(emprestimo: Emprestimo): void {
    this.api.renovarEmprestimo(emprestimo.id).subscribe({
      next: () => {
        this.avisos.ok(`"${emprestimo.livroTitulo}" renovado`);
        this.carregarEmprestimos();
      },
      error: (erro) => this.avisos.falha(erro),
    });
  }

  protected devolver(emprestimo: Emprestimo): void {
    this.api.devolverEmprestimo(emprestimo.id).subscribe({
      next: (devolvido) => {
        this.avisos.ok(
          devolvido.multa > 0
            ? `"${devolvido.livroTitulo}" devolvido com multa de ${emReais(devolvido.multa)}`
            : `"${devolvido.livroTitulo}" devolvido no prazo`,
        );
        this.carregarOpcoes();
        this.carregarEmprestimos();
      },
      error: (erro) => this.avisos.falha(erro),
    });
  }

  protected readonly filtros: { valor: '' | StatusEmprestimo; rotulo: string }[] = [
    { valor: 'EM_ABERTO', rotulo: 'Em aberto' },
    { valor: 'CONCLUIDO', rotulo: 'Concluídos' },
    { valor: '', rotulo: 'Todos' },
  ];

  protected filtrar(status: '' | StatusEmprestimo): void {
    this.filtroStatus = status;
    this.carregarEmprestimos();
  }

  protected carregarEmprestimos(): void {
    this.api.listarEmprestimos(this.filtroStatus).subscribe({
      next: (emprestimos) => this.emprestimos.set(emprestimos),
      error: (erro) => this.avisos.falha(erro),
    });
  }

  private carregarOpcoes(): void {
    this.api.buscarLivros({ status: 'DISPONIVEL' }).subscribe({
      next: (livros) => this.livrosDisponiveis.set(livros),
      error: (erro) => this.avisos.falha(erro),
    });
    this.api.listarUsuarios().subscribe({
      next: (usuarios) => this.usuariosAtivos.set(usuarios.filter((usuario) => usuario.ativo)),
      error: (erro) => this.avisos.falha(erro),
    });
  }
}
