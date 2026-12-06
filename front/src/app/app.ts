import { Component } from '@angular/core';
import { RouterLink, RouterLinkActive, RouterOutlet } from '@angular/router';

/** Moldura fixa (cabeçalho + menu). Cada página é desenhada no <router-outlet />. */
@Component({
  imports: [RouterLink, RouterLinkActive, RouterOutlet],
  selector: 'app-root',
  styles: `
    header {
      display: flex;
      align-items: center;
      justify-content: space-between;
      gap: 16px;
      flex-wrap: wrap;
      padding: 14px 32px;
      background: var(--papel);
      border-bottom: var(--borda);
    }

    .logo {
      font-family: 'Federant', serif;
      font-size: 32px;
      color: var(--blood-bargain);
      text-decoration: none;
      line-height: 1;
    }

    .logo span {
      color: var(--fae-fruit);
    }

    .slogan {
      display: block;
      font-family: 'Lexend', sans-serif;
      font-size: 12px;
      color: var(--opal);
    }

    nav {
      display: flex;
      flex-wrap: wrap;
      gap: 24px;
    }

    nav a {
      color: var(--thorn-crown);
      font-weight: 600;
      text-decoration: none;
    }

    nav a.ativo {
      color: var(--fae-fruit);
    }

    @media (max-width: 640px) {
      header {
        padding: 14px 16px;
      }

      nav {
        gap: 16px;
      }
    }
  `,
  template: `
    <header>
      <a class="logo" routerLink="/livros" aria-label="Lê+ — página inicial">
        Lê<span>+</span>
        <small class="slogan">gerenciamento de biblioteca</small>
      </a>
      <nav>
        <a routerLink="/livros" routerLinkActive="ativo">Livros</a>
        <a routerLink="/usuarios" routerLinkActive="ativo">Usuários</a>
        <a routerLink="/emprestimos" routerLinkActive="ativo">Empréstimos</a>
        <a routerLink="/multas" routerLinkActive="ativo">Multas</a>
      </nav>
    </header>
    <main>
      <router-outlet />
    </main>
  `,
})
export class App {}
