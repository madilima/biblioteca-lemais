import { Routes } from '@angular/router';

// loadComponent carrega cada página sob demanda (o código só é baixado quando a rota é aberta).
export const routes: Routes = [
  { path: '', redirectTo: 'livros', pathMatch: 'full' },
  {
    path: 'livros',
    title: 'Livros | Lê+',
    loadComponent: () => import('./pages/livros/livros').then((m) => m.Livros),
  },
  {
    path: 'usuarios',
    title: 'Usuários | Lê+',
    loadComponent: () => import('./pages/usuarios/usuarios').then((m) => m.Usuarios),
  },
  {
    path: 'emprestimos',
    title: 'Empréstimos | Lê+',
    loadComponent: () => import('./pages/emprestimos/emprestimos').then((m) => m.Emprestimos),
  },
  {
    path: 'multas',
    title: 'Multas | Lê+',
    loadComponent: () => import('./pages/multas/multas').then((m) => m.Multas),
  },
  { path: '**', redirectTo: 'livros' },
];
