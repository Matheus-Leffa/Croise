import { HttpErrorResponse } from '@angular/common/http';
import { Component, DestroyRef, inject, signal } from '@angular/core';
import { takeUntilDestroyed } from '@angular/core/rxjs-interop';
import { Router, RouterLink, RouterLinkActive, RouterOutlet } from '@angular/router';

import { AutenticacaoService } from '../auth/autenticacao.service';

@Component({
  selector: 'app-admin-layout',
  imports: [RouterLink, RouterLinkActive, RouterOutlet],
  templateUrl: './admin-layout.component.html',
  styleUrl: './admin-layout.component.css',
})
export class AdminLayoutComponent {
  private readonly autenticacao = inject(AutenticacaoService);
  private readonly router = inject(Router);
  private readonly destroyRef = inject(DestroyRef);

  readonly sessao = this.autenticacao.sessao;
  readonly erroSaida = signal<string | null>(null);
  readonly saindo = signal(false);

  sair(): void {
    if (this.saindo()) {
      return;
    }

    this.erroSaida.set(null);
    this.saindo.set(true);
    this.autenticacao
      .sair()
      .pipe(takeUntilDestroyed(this.destroyRef))
      .subscribe({
        next: () => void this.router.navigate(['/admin/login']),
        error: (erro: unknown) => {
          this.saindo.set(false);
          this.erroSaida.set(
            erro instanceof HttpErrorResponse && erro.status === 0
              ? 'Não foi possível conectar ao servidor para encerrar a sessão.'
              : 'Não foi possível encerrar a sessão. Tente novamente.',
          );
        },
        complete: () => this.saindo.set(false),
      });
  }
}
