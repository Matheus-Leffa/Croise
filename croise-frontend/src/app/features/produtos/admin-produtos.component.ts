import { CurrencyPipe } from '@angular/common';
import { HttpErrorResponse } from '@angular/common/http';
import { Component, DestroyRef, OnInit, inject, signal } from '@angular/core';
import { takeUntilDestroyed } from '@angular/core/rxjs-interop';
import { FormsModule } from '@angular/forms';

import { CategoriaResponse } from '../categorias/models/categoria.model';
import { CategoriasAdminApiService } from '../categorias/categorias-admin-api.service';
import {
  ImagemAdminResponse,
  ProdutoAdminResponse,
  ProdutoCadastroRequest,
  ProdutoEdicaoRequest,
} from './models/produto-admin.model';
import { ProdutosAdminApiService } from './produtos-admin-api.service';

const TAMANHO_MAXIMO_IMAGEM = 200_000;

@Component({
  selector: 'app-admin-produtos',
  imports: [CurrencyPipe, FormsModule],
  templateUrl: './admin-produtos.component.html',
  styleUrl: './admin-produtos.component.css',
})
export class AdminProdutosComponent implements OnInit {
  private readonly categoriasApi = inject(CategoriasAdminApiService);
  private readonly produtosApi = inject(ProdutosAdminApiService);
  private readonly destroyRef = inject(DestroyRef);

  readonly categorias = signal<CategoriaResponse[]>([]);
  readonly produtos = signal<ProdutoAdminResponse[]>([]);
  readonly nome = signal('');
  readonly descricao = signal('');
  readonly preco = signal<number | null>(null);
  readonly categoriaId = signal<number | null>(null);
  readonly publicado = signal<boolean | null>(null);
  readonly imagens = signal<Array<File | null>>([null, null, null]);
  readonly imagensProduto = signal<ImagemAdminResponse[]>([]);
  readonly errosImagem = signal<Array<string | null>>([null, null, null]);
  readonly editandoProduto = signal<ProdutoAdminResponse | null>(null);
  readonly arrastandoIndice = signal<number | null>(null);
  readonly carregandoCategorias = signal(true);
  readonly carregandoProdutos = signal(true);
  readonly salvando = signal(false);
  readonly excluindoId = signal<number | null>(null);
  readonly erro = signal<string | null>(null);
  readonly erroCategorias = signal<string | null>(null);
  readonly erroProdutos = signal<string | null>(null);
  readonly sucesso = signal<string | null>(null);
  readonly vagasImagem = [
    { indice: 0, rotulo: 'Foto principal' },
    { indice: 1, rotulo: 'Segunda foto' },
    { indice: 2, rotulo: 'Terceira foto' },
  ];

  ngOnInit(): void {
    this.carregarCategorias();
    this.carregarProdutos();
  }

  selecionarArquivo(indice: number, evento: Event): void {
    const entrada = evento.currentTarget;
    if (!(entrada instanceof HTMLInputElement)) {
      return;
    }

    const arquivo = entrada.files?.[0];
    entrada.value = '';
    if (arquivo) {
      this.definirImagem(indice, arquivo);
    }
  }

  iniciarArrasto(evento: DragEvent, indice: number): void {
    evento.preventDefault();
    this.arrastandoIndice.set(indice);
  }

  encerrarArrasto(evento: DragEvent): void {
    evento.preventDefault();
    this.arrastandoIndice.set(null);
  }

  soltarArquivo(evento: DragEvent, indice: number): void {
    evento.preventDefault();
    this.arrastandoIndice.set(null);
    const arquivos = evento.dataTransfer?.files;
    if (!arquivos || arquivos.length !== 1) {
      this.definirErroImagem(indice, 'Arraste uma imagem por vez para esta posição.');
      return;
    }
    const arquivo = arquivos.item(0);
    if (arquivo) {
      this.definirImagem(indice, arquivo);
    }
  }

  salvar(): void {
    if (this.salvando()) {
      return;
    }

    const nome = this.nome().trim();
    const descricao = this.descricao().trim();
    const preco = this.preco();
    const categoriaId = this.categoriaId();
    const publicado = this.publicado();
    const imagens = this.imagens();

    if (
      !nome ||
      !descricao ||
      preco === null ||
      !Number.isFinite(preco) ||
      categoriaId === null ||
      publicado === null
    ) {
      this.erro.set('Preencha todos os dados do produto.');
      return;
    }
    const produtoEditado = this.editandoProduto();
    if (
      (!produtoEditado && imagens.some((imagem) => imagem === null)) ||
      this.errosImagem().some(Boolean) ||
      (produtoEditado && this.imagensProduto().length !== 3)
    ) {
      this.erro.set('Selecione três imagens JPEG válidas antes de salvar.');
      return;
    }

    const dados: ProdutoCadastroRequest = { nome, descricao, preco, categoriaId, publicado };
    const requisicao = produtoEditado
      ? this.produtosApi.atualizarComImagens(
          produtoEditado.id,
          {
            ...dados,
            ordemImagens: this.imagensProduto().map((imagem) => imagem.id),
          } satisfies ProdutoEdicaoRequest,
          imagens,
        )
      : this.produtosApi.criarComImagens(
          dados,
          imagens.filter((imagem): imagem is File => imagem !== null),
        );
    this.erro.set(null);
    this.sucesso.set(null);
    this.salvando.set(true);

    requisicao
      .pipe(takeUntilDestroyed(this.destroyRef))
      .subscribe({
        next: (produto) => {
          if (produtoEditado) {
            this.produtos.update((atuais) =>
              atuais.map((atual) => (atual.id === produto.id ? produto : atual)),
            );
            this.sucesso.set('Produto atualizado com sucesso.');
          } else {
            this.produtos.update((atuais) => [produto, ...atuais]);
            this.sucesso.set('Produto cadastrado com sucesso.');
          }
          this.limparFormulario();
        },
        error: (erro: unknown) => {
          this.salvando.set(false);
          this.erro.set(this.mensagemErro(erro));
        },
        complete: () => this.salvando.set(false),
      });
  }

  editar(produto: ProdutoAdminResponse): void {
    if (produto.exclusaoPendente || this.salvando()) {
      return;
    }

    this.editandoProduto.set(produto);
    this.nome.set(produto.nome);
    this.descricao.set(produto.descricao);
    this.preco.set(produto.preco);
    this.categoriaId.set(produto.categoriaId);
    this.publicado.set(produto.publicado);
    this.imagensProduto.set([...produto.imagens].sort((a, b) => a.ordem - b.ordem));
    this.imagens.set([null, null, null]);
    this.errosImagem.set([null, null, null]);
    this.erro.set(null);
    this.sucesso.set(null);
  }

  cancelarEdicao(): void {
    if (!this.salvando()) {
      this.limparFormulario();
    }
  }

  moverImagem(indice: number, deslocamento: -1 | 1): void {
    const destino = indice + deslocamento;
    const galeria = [...this.imagensProduto()];
    if (destino < 0 || destino >= galeria.length) {
      return;
    }
    [galeria[indice], galeria[destino]] = [galeria[destino], galeria[indice]];
    this.imagensProduto.set(galeria);

    const arquivos = [...this.imagens()];
    [arquivos[indice], arquivos[destino]] = [arquivos[destino], arquivos[indice]];
    this.imagens.set(arquivos);

    const erros = [...this.errosImagem()];
    [erros[indice], erros[destino]] = [erros[destino], erros[indice]];
    this.errosImagem.set(erros);
  }

  excluir(produto: ProdutoAdminResponse): void {
    if (produto.exclusaoPendente || this.excluindoId() !== null) {
      return;
    }
    if (!globalThis.confirm(`Excluir permanentemente o produto "${produto.nome}"?`)) {
      return;
    }

    this.erro.set(null);
    this.sucesso.set(null);
    this.excluindoId.set(produto.id);
    this.produtosApi
      .excluir(produto.id)
      .pipe(takeUntilDestroyed(this.destroyRef))
      .subscribe({
        next: (resposta) => {
          if (resposta.pendente) {
            this.produtos.update((atuais) =>
              atuais.map((atual) =>
                atual.id === produto.id ? { ...atual, exclusaoPendente: true } : atual,
              ),
            );
          } else {
            this.produtos.update((atuais) => atuais.filter((atual) => atual.id !== produto.id));
          }
          this.sucesso.set(resposta.mensagem);
        },
        error: (erro: unknown) => {
          this.erro.set(this.mensagemErro(erro));
          this.excluindoId.set(null);
        },
        complete: () => this.excluindoId.set(null),
      });
  }

  private definirImagem(indice: number, arquivo: File): void {
    if (!Number.isInteger(indice) || indice < 0 || indice >= this.vagasImagem.length) {
      return;
    }
    if (!this.ehJpeg(arquivo)) {
      this.definirErroImagem(indice, 'O arquivo precisa ser uma imagem JPEG.');
      return;
    }
    if (arquivo.size > TAMANHO_MAXIMO_IMAGEM) {
      this.definirErroImagem(indice, 'Cada imagem pode ter no máximo 200.000 bytes.');
      return;
    }

    this.atualizarImagem(indice, arquivo, null);
    this.erro.set(null);
  }

  private ehJpeg(arquivo: File): boolean {
    return arquivo.type.toLowerCase() === 'image/jpeg' || /\.jpe?g$/i.test(arquivo.name);
  }

  private definirErroImagem(indice: number, mensagem: string): void {
    this.atualizarImagem(indice, this.imagens()[indice], mensagem);
    this.erro.set(null);
  }

  private atualizarImagem(indice: number, arquivo: File | null, erro: string | null): void {
    this.imagens.update((atuais) => atuais.map((imagem, posicao) => (posicao === indice ? arquivo : imagem)));
    this.errosImagem.update((atuais) => atuais.map((atual, posicao) => (posicao === indice ? erro : atual)));
  }

  private carregarCategorias(): void {
    this.categoriasApi
      .listar()
      .pipe(takeUntilDestroyed(this.destroyRef))
      .subscribe({
        next: (categorias) => this.categorias.set(categorias),
        error: (erro: unknown) => {
          this.erroCategorias.set(this.mensagemErro(erro));
          this.carregandoCategorias.set(false);
        },
        complete: () => this.carregandoCategorias.set(false),
      });
  }

  private carregarProdutos(): void {
    this.produtosApi
      .listar()
      .pipe(takeUntilDestroyed(this.destroyRef))
      .subscribe({
        next: (produtos) => this.produtos.set(produtos),
        error: (erro: unknown) => {
          this.erroProdutos.set(this.mensagemErro(erro));
          this.carregandoProdutos.set(false);
        },
        complete: () => this.carregandoProdutos.set(false),
      });
  }

  private limparFormulario(): void {
    this.editandoProduto.set(null);
    this.nome.set('');
    this.descricao.set('');
    this.preco.set(null);
    this.categoriaId.set(null);
    this.publicado.set(null);
    this.imagens.set([null, null, null]);
    this.imagensProduto.set([]);
    this.errosImagem.set([null, null, null]);
  }

  private mensagemErro(erro: unknown): string {
    if (erro instanceof HttpErrorResponse) {
      if (erro.status === 400) {
        return 'Revise os dados e envie imagens JPEG de até 200.000 bytes cada.';
      }
      if (erro.status === 401) {
        return 'Sua sessão expirou. Entre novamente para continuar.';
      }
      if (erro.status === 403) {
        return 'A sessão não autorizou esta operação. Atualize a página e tente novamente.';
      }
      if (erro.status === 409) {
        return 'O produto não pode ser alterado ou excluído neste momento.';
      }
      if (erro.status === 413) {
        return 'O envio ultrapassou o limite permitido. Reduza o tamanho das imagens.';
      }
      if (erro.status === 502) {
        return 'O serviço de imagens não concluiu o envio. Tente novamente.';
      }
      if (erro.status === 503) {
        return 'O armazenamento de imagens ainda não está configurado no backend.';
      }
      if (erro.status === 0) {
        return 'Não foi possível conectar ao servidor. Tente novamente.';
      }
    }
    return 'Não foi possível concluir a operação. Tente novamente.';
  }
}
