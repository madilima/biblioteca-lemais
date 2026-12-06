import { Component } from '@angular/core';
import { RouterLink, RouterLinkActive, RouterOutlet } from '@angular/router';
import { Icone, NomeIcone } from './shared/icone';

interface ItemMenu {
  rota: string;
  rotulo: string;
  icone: NomeIcone;
}

/** Layout fixo: menu lateral + área de conteúdo onde cada página é desenhada. */
@Component({
  imports: [Icone, RouterLink, RouterLinkActive, RouterOutlet],
  selector: 'app-root',
  styles: `
    .layout {
      display: grid;
      grid-template-columns: 248px 1fr;
      min-height: 100vh;
    }

    .menu {
      position: sticky;
      top: 0;
      height: 100vh;
      display: flex;
      flex-direction: column;
      gap: 24px;
      padding: 20px 16px;
      background: var(--menu-fundo);
      color: var(--menu-texto);
    }

    .marca {
      display: flex;
      align-items: center;
      gap: 12px;
      padding: 4px 8px;
      text-decoration: none;
    }

    .marca-simbolo {
      display: inline-flex;
      align-items: center;
      justify-content: center;
      width: 36px;
      height: 36px;
      border-radius: 10px;
      background: linear-gradient(135deg, #6366f1, #8b5cf6);
      color: #fff;
      font-weight: 700;
      font-size: 15px;
    }

    .marca-nome {
      display: flex;
      flex-direction: column;
      line-height: 1.2;
    }

    .marca-nome strong {
      color: #fff;
      font-size: 17px;
    }

    .marca-nome small {
      color: var(--menu-texto);
      font-size: 12px;
    }

    .menu-rotulo {
      margin: 0 0 8px;
      padding: 0 12px;
      font-size: 11px;
      font-weight: 600;
      letter-spacing: 0.06em;
      text-transform: uppercase;
      color: #6b6f85;
    }

    nav {
      display: flex;
      flex-direction: column;
      gap: 2px;
    }

    nav a {
      display: flex;
      align-items: center;
      gap: 12px;
      padding: 9px 12px;
      border-radius: 8px;
      color: var(--menu-texto);
      font-weight: 500;
      text-decoration: none;
      transition:
        background 0.15s,
        color 0.15s;
    }

    nav a:hover {
      background: rgba(255, 255, 255, 0.06);
      color: #fff;
    }

    nav a.ativo {
      background: rgba(99, 102, 241, 0.18);
      color: var(--menu-ativo);
    }

    nav a.ativo app-icone {
      color: #a5b4fc;
    }

    .menu-rodape {
      margin-top: auto;
      padding: 12px;
      border-radius: 10px;
      background: rgba(255, 255, 255, 0.04);
      font-size: 12px;
      line-height: 1.5;
    }

    .menu-rodape strong {
      display: block;
      color: #fff;
      font-weight: 500;
    }

    .conteudo {
      min-width: 0;
      padding: 32px 40px 48px;
    }

    .conteudo-interno {
      max-width: 1200px;
      margin: 0 auto;
    }

    /* Telas estreitas: o menu vira uma barra no topo com rolagem horizontal. */
    @media (max-width: 900px) {
      .layout {
        grid-template-columns: 1fr;
      }

      .menu {
        position: sticky;
        z-index: 10;
        height: auto;
        flex-direction: row;
        align-items: center;
        gap: 16px;
        padding: 12px 16px;
        overflow-x: auto;
      }

      .marca-nome small,
      .menu-rotulo,
      .menu-rodape {
        display: none;
      }

      nav {
        flex-direction: row;
      }

      nav a {
        white-space: nowrap;
      }

      .conteudo {
        padding: 24px 16px 40px;
      }
    }
  `,
  template: `
    <div class="layout">
      <aside class="menu">
        <a class="marca" routerLink="/painel" aria-label="Lê+ — painel">
          <span class="marca-simbolo">L+</span>
          <span class="marca-nome">
            <strong>Lê+</strong>
            <small>Gestão de biblioteca</small>
          </span>
        </a>

        <div>
          <p class="menu-rotulo">Menu</p>
          <nav>
            @for (item of menu; track item.rota) {
              <a [routerLink]="item.rota" routerLinkActive="ativo">
                <app-icone [nome]="item.icone" />
                {{ item.rotulo }}
              </a>
            }
          </nav>
        </div>

        <div class="menu-rodape">
          <strong>Regras de empréstimo</strong>
          Até 3 livros por usuário · 1 renovação · multa limitada a 30 dias
        </div>
      </aside>

      <main class="conteudo">
        <div class="conteudo-interno">
          <router-outlet />
        </div>
      </main>
    </div>
  `,
})
export class App {
  protected readonly menu: ItemMenu[] = [
    { rota: '/painel', rotulo: 'Painel', icone: 'painel' },
    { rota: '/livros', rotulo: 'Livros', icone: 'livros' },
    { rota: '/usuarios', rotulo: 'Usuários', icone: 'usuarios' },
    { rota: '/emprestimos', rotulo: 'Empréstimos', icone: 'emprestimos' },
    { rota: '/multas', rotulo: 'Multas', icone: 'multas' },
  ];
}
