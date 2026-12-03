import { Routes } from '@angular/router';

export const routes: Routes = [
  {
    path: '',
    loadComponent: () =>
      import('./features/catalogo/catalogo.component').then((module) => module.CatalogoComponent),
  },
  { path: '**', redirectTo: '' },
];
