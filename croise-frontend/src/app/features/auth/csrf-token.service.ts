import { HttpClient } from '@angular/common/http';
import { Injectable, inject, signal } from '@angular/core';
import { Observable, finalize, of, shareReplay, tap } from 'rxjs';

import { environment } from '../../../environments/environment';
import { CsrfTokenResponse } from './models/autenticacao.model';

@Injectable({ providedIn: 'root' })
export class CsrfTokenService {
  private readonly http = inject(HttpClient);
  private requisicaoToken: Observable<CsrfTokenResponse> | null = null;
  private readonly tokenAtual = signal<CsrfTokenResponse | null>(null);

  readonly token = this.tokenAtual.asReadonly();

  obterToken(): Observable<CsrfTokenResponse> {
    const token = this.tokenAtual();
    if (token) {
      return of(token);
    }

    if (this.requisicaoToken) {
      return this.requisicaoToken;
    }

    this.requisicaoToken = this.http
      .get<CsrfTokenResponse>(`${environment.apiBaseUrl}/auth/csrf`)
      .pipe(
        tap((resposta) => this.tokenAtual.set(resposta)),
        finalize(() => (this.requisicaoToken = null)),
        shareReplay({ bufferSize: 1, refCount: false }),
      );

    return this.requisicaoToken;
  }

  limpar(): void {
    this.tokenAtual.set(null);
  }
}
