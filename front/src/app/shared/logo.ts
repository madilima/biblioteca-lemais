import { Component, input } from '@angular/core';

/**
 * Símbolo do Lê+ (B1, "Livro aberto"): duas páginas em cacos, a da direita
 * mais clara, e um marcador saindo da página. Monocromático: desenha com a
 * cor do texto (currentColor), então acompanha o tema de onde for colocado.
 * O mesmo desenho está em public/favicon.svg.
 */
@Component({
  selector: 'app-logo',
  host: { style: 'display: inline-flex' },
  template: `
    <svg
      viewBox="0 0 200 200"
      [attr.width]="tamanho()"
      [attr.height]="tamanho()"
      fill="currentColor"
      aria-hidden="true"
    >
      <g stroke="currentColor" stroke-width="7" stroke-linejoin="round">
        <path d="M92 62V166L24 148V40Z" />
        <path d="M108 62L176 40V148L108 166Z" opacity=".38" />
        <path d="M134 150L152 144V184L143 175L134 186Z" />
      </g>
    </svg>
  `,
})
export class Logo {
  readonly tamanho = input(40);
}
