import { HttpErrorResponse } from '@angular/common/http';
import { Component, DestroyRef, inject, signal } from '@angular/core';
import { takeUntilDestroyed } from '@angular/core/rxjs-interop';
import { FormsModule } from '@angular/forms';
import { ActivatedRoute, Router, RouterLink } from '@angular/router';

import { AutenticacaoService } from './autenticacao.service';

@Component({
  selector: 'app-login',
  imports: [FormsModule, RouterLink],
  templateUrl: './login.component.html',
  styleUrl: './login.component.css',
})
export class LoginComponent {
  private readonly autenticacao = inject(AutenticacaoService);
  private readonly route = inject(ActivatedRoute);
  private readonly router = inject(Router);
  private readonly destroyRef = inject(DestroyRef);

  readonly email = signal('');
  readonly senha = signal('');
  readonly entrando = signal(false);
  readonly erro = signal<string | null>(null);

  entrar(): void {
    if (this.entrando()) {
      return;
    }

    this.erro.set(null);
    this.entrando.set(true);
    this.autenticacao
      .entrar(this.email(), this.senha())
      .pipe(takeUntilDestroyed(this.destroyRef))
      .subscribe({
        next: () => {
          const returnUrl = this.route.snapshot.queryParamMap.get('returnUrl');
          const destino =
            returnUrl?.startsWith('/admin/') && !returnUrl.startsWith('//')
              ? returnUrl
              : '/admin/categorias';
          void this.router.navigateByUrl(destino);
        },
        error: (erro: unknown) => {
          this.entrando.set(false);
          this.erro.set(this.mensagemErro(erro));
        },
        complete: () => this.entrando.set(false),
      });
  }

  private mensagemErro(erro: unknown): string {
    if (erro instanceof HttpErrorResponse) {
      if (erro.status === 401) {
        return 'E-mail ou senha inválidos.';
      }
      if (erro.status === 0) {
        return 'Não foi possível conectar ao servidor. Tente novamente.';
      }
      if (erro.status === 403) {
        return 'Não foi possível validar a solicitação. Atualize a página e tente novamente.';
      }
    }
    return 'Não foi possível entrar. Tente novamente.';
  }
}
