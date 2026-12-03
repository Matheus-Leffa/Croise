import { CanActivateFn, Router } from '@angular/router';
import { inject } from '@angular/core';
import { map } from 'rxjs';

import { AutenticacaoService } from './autenticacao.service';

export const administradoraGuard: CanActivateFn = (_route, state) => {
  const autenticacao = inject(AutenticacaoService);
  const router = inject(Router);

  return autenticacao.validarSessao().pipe(
    map((sessao) =>
      sessao
        ? true
        : router.createUrlTree(['/admin/login'], {
            queryParams: { returnUrl: state.url },
          }),
    ),
  );
};
