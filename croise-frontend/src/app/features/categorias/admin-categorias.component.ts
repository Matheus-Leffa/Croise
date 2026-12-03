import { HttpErrorResponse } from '@angular/common/http';
import { Component, DestroyRef, OnInit, inject, signal } from '@angular/core';
import { takeUntilDestroyed } from '@angular/core/rxjs-interop';
import { FormsModule } from '@angular/forms';

import { CategoriasAdminApiService } from './categorias-admin-api.service';
import { CategoriaRequest, CategoriaResponse } from './models/categoria.model';

@Component({
  selector: 'app-admin-categorias',
  imports: [FormsModule],
  templateUrl: './admin-categorias.component.html',
  styleUrl: './admin-categorias.component.css',
})
export class AdminCategoriasComponent implements OnInit {
  private readonly api = inject(CategoriasAdminApiService);
  private readonly destroyRef = inject(DestroyRef);

  readonly categorias = signal<CategoriaResponse[]>([]);
  readonly nome = signal('');
  readonly descricao = signal('');
  readonly editandoId = signal<number | null>(null);
  readonly carregando = signal(true);
  readonly salvando = signal(false);
  readonly erro = signal<string | null>(null);
  readonly sucesso = signal<string | null>(null);

  ngOnInit(): void {
    this.carregarCategorias();
  }

  salvar(): void {
    if (this.salvando()) {
      return;
    }

    const nome = this.nome().trim();
    if (!nome) {
      this.erro.set('Informe o nome da categoria.');
      return;
    }

    const categoria: CategoriaRequest = {
      nome,
      descricao: this.descricao().trim() || null,
    };
    const id = this.editandoId();

    this.erro.set(null);
    this.sucesso.set(null);
    this.salvando.set(true);

    const requisicao = id === null ? this.api.criar(categoria) : this.api.atualizar(id, categoria);
    requisicao.pipe(takeUntilDestroyed(this.destroyRef)).subscribe({
      next: () => {
        this.sucesso.set(id === null ? 'Categoria criada.' : 'Categoria atualizada.');
        this.cancelarEdicao();
        this.carregarCategorias();
      },
      error: (erro: unknown) => {
        this.salvando.set(false);
        this.erro.set(this.mensagemErro(erro));
      },
      complete: () => this.salvando.set(false),
    });
  }

  editar(categoria: CategoriaResponse): void {
    this.editandoId.set(categoria.id);
    this.nome.set(categoria.nome);
    this.descricao.set(categoria.descricao ?? '');
    this.erro.set(null);
    this.sucesso.set(null);
  }

  cancelarEdicao(): void {
    this.editandoId.set(null);
    this.nome.set('');
    this.descricao.set('');
  }

  excluir(categoria: CategoriaResponse): void {
    const confirmar = window.confirm(
      `Excluir a categoria "${categoria.nome}"? Categorias associadas a produtos não podem ser excluídas.`,
    );
    if (!confirmar) {
      return;
    }

    this.erro.set(null);
    this.sucesso.set(null);
    this.api
      .excluir(categoria.id)
      .pipe(takeUntilDestroyed(this.destroyRef))
      .subscribe({
        next: () => {
          this.sucesso.set('Categoria excluída.');
          if (this.editandoId() === categoria.id) {
            this.cancelarEdicao();
          }
          this.carregarCategorias();
        },
        error: (erro: unknown) => this.erro.set(this.mensagemErro(erro)),
      });
  }

  private carregarCategorias(): void {
    this.carregando.set(true);
    this.erro.set(null);
    this.api
      .listar()
      .pipe(takeUntilDestroyed(this.destroyRef))
      .subscribe({
        next: (categorias) => this.categorias.set(categorias),
        error: (erro: unknown) => {
          this.carregando.set(false);
          this.erro.set(this.mensagemErro(erro));
        },
        complete: () => this.carregando.set(false),
      });
  }

  private mensagemErro(erro: unknown): string {
    if (erro instanceof HttpErrorResponse) {
      if (erro.status === 409) {
        const mensagem = (erro.error as { mensagem?: unknown } | null)?.mensagem;
        return typeof mensagem === 'string'
          ? mensagem
          : 'Não é possível excluir uma categoria que possui produtos associados.';
      }
      if (erro.status === 401) {
        return 'Sua sessão expirou. Entre novamente para continuar.';
      }
      if (erro.status === 403) {
        return 'A sessão não autorizou esta operação. Atualize a página e tente novamente.';
      }
      if (erro.status === 0) {
        return 'Não foi possível conectar ao servidor. Tente novamente.';
      }
    }
    return 'Não foi possível concluir a operação. Tente novamente.';
  }
}
