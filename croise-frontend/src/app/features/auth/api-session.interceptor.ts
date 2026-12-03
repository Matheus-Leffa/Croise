import { HttpInterceptorFn } from '@angular/common/http';
import { inject } from '@angular/core';
import { switchMap } from 'rxjs';

import { environment } from '../../../environments/environment';
import { CsrfTokenService } from './csrf-token.service';

const metodosSeguros = new Set(['GET', 'HEAD', 'OPTIONS']);

export const apiSessionInterceptor: HttpInterceptorFn = (request, next) => {
  const apiBaseUrl = environment.apiBaseUrl.replace(/\/$/, '');
  const pertenceApi =
    request.url === apiBaseUrl || request.url.startsWith(`${apiBaseUrl}/`);

  if (!pertenceApi) {
    return next(request);
  }

  const requisicaoComSessao = request.clone({ withCredentials: true });
  if (metodosSeguros.has(request.method.toUpperCase())) {
    return next(requisicaoComSessao);
  }

  return inject(CsrfTokenService)
    .obterToken()
    .pipe(
      switchMap(({ headerName, token }) =>
        next(requisicaoComSessao.clone({ setHeaders: { [headerName]: token } })),
      ),
    );
};
