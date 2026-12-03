import { Routes } from '@angular/router';

import { administradoraGuard } from './features/auth/autenticacao.guard';

export const routes: Routes = [
  {
    path: 'admin/login',
    loadComponent: () =>
      import('./features/auth/login.component').then((modulo) => modulo.LoginComponent),
  },
  {
    path: 'admin',
    canActivate: [administradoraGuard],
    loadComponent: () =>
      import('./features/admin/admin-layout.component').then(
        (modulo) => modulo.AdminLayoutComponent,
      ),
    children: [
      { path: '', pathMatch: 'full', redirectTo: 'categorias' },
      {
        path: 'categorias',
        loadComponent: () =>
          import('./features/categorias/admin-categorias.component').then(
            (modulo) => modulo.AdminCategoriasComponent,
          ),
      },
      {
        path: 'produtos',
        loadComponent: () =>
          import('./features/produtos/admin-produtos.component').then(
            (modulo) => modulo.AdminProdutosComponent,
          ),
      },
    ],
  },
  {
    path: '',
    loadComponent: () =>
      import('./features/catalogo/catalogo.component').then((module) => module.CatalogoComponent),
  },
  { path: '**', redirectTo: '' },
];
