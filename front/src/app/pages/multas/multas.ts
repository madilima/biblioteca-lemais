import { CurrencyPipe, DatePipe } from '@angular/common';
import { Component, computed, inject, OnInit, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { ApiService } from '../../api.service';
import { Multa, StatusMulta } from '../../models';
import { Avisos, PainelAvisos } from '../../shared/avisos';
import { emReais } from '../../shared/formatos';
import { RotuloPipe } from '../../shared/rotulo.pipe';

/** Página /multas: multas geradas por devoluções em atraso e registro de pagamento. */
@Component({
  imports: [CurrencyPipe, DatePipe, FormsModule, PainelAvisos, RotuloPipe],
  selector: 'app-multas',
  templateUrl: './multas.html',
})
export class Multas implements OnInit {
  private readonly api = inject(ApiService);

  protected readonly avisos = new Avisos();
  protected readonly multas = signal<Multa[]>([]);
  protected filtroStatus: '' | StatusMulta = 'PENDENTE';

  // computed: recalculado automaticamente sempre que a lista muda.
  protected readonly totalPendente = computed(() =>
    this.multas()
      .filter((multa) => multa.status === 'PENDENTE')
      .reduce((total, multa) => total + multa.valor, 0),
  );

  ngOnInit(): void {
    this.carregar();
  }

  protected carregar(): void {
    this.api.listarMultas(this.filtroStatus).subscribe({
      next: (multas) => this.multas.set(multas),
      error: (erro) => this.avisos.falha(erro),
    });
  }

  protected pagar(multa: Multa): void {
    if (!confirm(`Confirmar o pagamento de ${emReais(multa.valor)} por ${multa.usuarioNome}?`)) {
      return;
    }
    this.api.pagarMulta(multa.id).subscribe({
      next: () => {
        this.avisos.ok(`Pagamento de ${emReais(multa.valor)} registrado para ${multa.usuarioNome}`);
        this.carregar();
      },
      error: (erro) => this.avisos.falha(erro),
    });
  }
}
