import { Routes } from '@angular/router';
import { Emprestimos } from './pages/emprestimos/emprestimos';
import { Livros } from './pages/livros/livros';
import { Multas } from './pages/multas/multas';
import { Painel } from './pages/painel/painel';
import { Usuarios } from './pages/usuarios/usuarios';

// As páginas vão no bundle principal (são poucas e pequenas). Assim a navegação pelo
// menu nunca depende de baixar um arquivo novo do servidor no momento do clique.
export const routes: Routes = [
  { path: '', redirectTo: 'painel', pathMatch: 'full' },
  { path: 'painel', title: 'Painel | Lê+', component: Painel },
  { path: 'livros', title: 'Livros | Lê+', component: Livros },
  { path: 'usuarios', title: 'Usuários | Lê+', component: Usuarios },
  { path: 'emprestimos', title: 'Empréstimos | Lê+', component: Emprestimos },
  { path: 'multas', title: 'Multas | Lê+', component: Multas },
  { path: '**', redirectTo: 'painel' },
];
