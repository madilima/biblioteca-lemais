import { HttpErrorResponse } from '@angular/common/http';
import { CurrencyPipe, DatePipe } from '@angular/common';
import { Component, inject, OnInit, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { Observable } from 'rxjs';
import { ApiService } from '../../api.service';
import { Emprestimo, Multa, Usuario, UsuarioSituacao } from '../../models';
import { Avisos, PainelAvisos } from '../../shared/avisos';
import { Icone } from '../../shared/icone';
import { emReais } from '../../shared/formatos';
import { RotuloPipe } from '../../shared/rotulo.pipe';

/**
 * Página /usuarios: cadastro, ativação/inativação e a "situação" de cada usuário
 * (livros em mãos, multas pendentes e se pode pegar outro livro).
 */
@Component({
  imports: [CurrencyPipe, DatePipe, FormsModule, Icone, PainelAvisos, RotuloPipe],
  selector: 'app-usuarios',
  templateUrl: './usuarios.html',
})
export class Usuarios implements OnInit {
  private readonly api = inject(ApiService);

  protected readonly avisos = new Avisos();
  protected readonly usuarios = signal<Usuario[]>([]);
  // Situação do usuário selecionado; null = nenhum selecionado.
  protected readonly situacao = signal<UsuarioSituacao | null>(null);

  protected readonly formularioAberto = signal(false);
  protected novo = { nome: '', email: '' };

  ngOnInit(): void {
    this.carregarUsuarios();
  }

  protected cadastrar(): void {
    this.api.incluirUsuario(this.novo).subscribe({
      next: (usuario) => {
        this.avisos.ok(`${usuario.nome} cadastrado(a)`);
        this.novo = { nome: '', email: '' };
        this.formularioAberto.set(false);
        this.carregarUsuarios();
        this.verSituacao(usuario.id);
      },
      error: (erro) => this.avisos.falha(erro),
    });
  }

  protected verSituacao(id: number): void {
    this.api.situacaoUsuario(id).subscribe({
      next: (situacao) => {
        this.situacao.set(situacao);
        window.scrollTo({ top: 0, behavior: 'smooth' });
      },
      error: (erro) => {
        this.situacao.set(null);
        this.avisos.falha(erro);
      },
    });
  }

  /** "Ana Souza" -> "AS", usado no avatar. */
  protected iniciais(nome: string): string {
    const partes = nome.trim().split(/\s+/);
    const primeira = partes[0]?.[0] ?? '';
    const ultima = partes.length > 1 ? partes[partes.length - 1][0] : '';
    return (primeira + ultima).toUpperCase();
  }

  protected fecharSituacao(): void {
    this.situacao.set(null);
  }

  protected alternarAtivo(usuario: Usuario): void {
    const requisicao = usuario.ativo
      ? this.api.inativarUsuario(usuario.id)
      : this.api.ativarUsuario(usuario.id);

    this.executar(requisicao, (atualizado) =>
      `${atualizado.nome} agora está ${atualizado.ativo ? 'ativo(a)' : 'inativo(a)'}`,
    );
  }

  protected renovar(emprestimo: Emprestimo): void {
    this.executar(this.api.renovarEmprestimo(emprestimo.id), () => `"${emprestimo.livroTitulo}" renovado`);
  }

  protected devolver(emprestimo: Emprestimo): void {
    this.executar(this.api.devolverEmprestimo(emprestimo.id), (devolvido) =>
      devolvido.multa > 0
        ? `"${devolvido.livroTitulo}" devolvido com multa de ${emReais(devolvido.multa)}`
        : `"${devolvido.livroTitulo}" devolvido no prazo`,
    );
  }

  protected pagar(multa: Multa): void {
    this.executar(this.api.pagarMulta(multa.id), () => `Multa de ${emReais(multa.valor)} paga`);
  }

  /** Envia a ação, mostra a mensagem e recarrega a lista e a situação exibida. */
  private executar<T>(requisicao: Observable<T>, mensagem: (resposta: T) => string): void {
    requisicao.subscribe({
      next: (resposta) => {
        this.avisos.ok(mensagem(resposta));
        this.carregarUsuarios();
        const selecionado = this.situacao();
        if (selecionado) {
          this.verSituacao(selecionado.usuario.id);
        }
      },
      error: (erro: HttpErrorResponse) => this.avisos.falha(erro),
    });
  }

  private carregarUsuarios(): void {
    this.api.listarUsuarios().subscribe({
      next: (usuarios) => this.usuarios.set(usuarios),
      error: (erro) => this.avisos.falha(erro),
    });
  }
}
