import { HttpClient, HttpErrorResponse } from '@angular/common/http';
import { Injectable, inject, signal } from '@angular/core';
import {
  Observable,
  catchError,
  finalize,
  of,
  shareReplay,
  tap,
  throwError,
} from 'rxjs';

import { environment } from '../../../environments/environment';
import { CsrfTokenService } from './csrf-token.service';
import { SessaoAdministradora } from './models/autenticacao.model';

@Injectable({ providedIn: 'root' })
export class AutenticacaoService {
  private readonly http = inject(HttpClient);
  private readonly csrfToken = inject(CsrfTokenService);
  private readonly sessaoAtualizada = signal<SessaoAdministradora | null>(null);
  private estadoSessao: 'desconhecida' | 'autenticada' | 'anonima' = 'desconhecida';
  private verificacaoSessao: Observable<SessaoAdministradora | null> | null = null;

  readonly sessao = this.sessaoAtualizada.asReadonly();

  validarSessao(): Observable<SessaoAdministradora | null> {
    if (this.estadoSessao === 'autenticada') {
      return of(this.sessaoAtualizada());
    }
    if (this.estadoSessao === 'anonima') {
      return of(null);
    }
    if (this.verificacaoSessao) {
      return this.verificacaoSessao;
    }

    this.verificacaoSessao = this.http
      .get<SessaoAdministradora>(`${environment.apiBaseUrl}/auth/me`)
      .pipe(
        tap((sessao) => {
          this.sessaoAtualizada.set(sessao);
          this.estadoSessao = sessao.autenticado ? 'autenticada' : 'anonima';
        }),
        catchError((erro: unknown) => {
          if (erro instanceof HttpErrorResponse && erro.status === 401) {
            this.limparSessao();
            return of(null);
          }
          return throwError(() => erro);
        }),
        finalize(() => (this.verificacaoSessao = null)),
        shareReplay({ bufferSize: 1, refCount: false }),
      );

    return this.verificacaoSessao;
  }

  entrar(email: string, senha: string): Observable<SessaoAdministradora> {
    return this.http
      .post<SessaoAdministradora>(`${environment.apiBaseUrl}/auth/login`, {
        email: email.trim(),
        senha,
      })
      .pipe(
        tap((sessao) => {
          this.sessaoAtualizada.set(sessao);
          this.estadoSessao = 'autenticada';
          this.verificacaoSessao = null;
          this.csrfToken.limpar();
        }),
      );
  }

  sair(): Observable<void> {
    return this.http.post<void>(`${environment.apiBaseUrl}/auth/logout`, null).pipe(
      tap(() => this.limparSessao()),
    );
  }

  private limparSessao(): void {
    this.sessaoAtualizada.set(null);
    this.estadoSessao = 'anonima';
    this.verificacaoSessao = null;
    this.csrfToken.limpar();
  }
}
