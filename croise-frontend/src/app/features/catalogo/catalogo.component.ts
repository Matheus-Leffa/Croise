import { CurrencyPipe } from '@angular/common';
import {
  Component,
  DestroyRef,
  ElementRef,
  OnInit,
  ViewChild,
  computed,
  inject,
  signal,
} from '@angular/core';
import { takeUntilDestroyed } from '@angular/core/rxjs-interop';
import { FormsModule } from '@angular/forms';
import { ActivatedRoute, ParamMap, Router, RouterLink } from '@angular/router';

import { CatalogoApiService } from './catalogo-api.service';
import { CategoriaResponse } from '../categorias/models/categoria.model';
import { ProdutoDetalheResponse, ProdutoResumoResponse } from './models/catalogo.model';

@Component({
  selector: 'app-catalogo',
  imports: [CurrencyPipe, FormsModule, RouterLink],
  templateUrl: './catalogo.component.html',
})
export class CatalogoComponent implements OnInit {
  private readonly api = inject(CatalogoApiService);
  private readonly route = inject(ActivatedRoute);
  private readonly router = inject(Router);
  private readonly destroyRef = inject(DestroyRef);

  @ViewChild('produtoDialog', { static: true })
  private produtoDialog!: ElementRef<HTMLDialogElement>;

  readonly categorias = signal<CategoriaResponse[]>([]);
  readonly produtos = signal<ProdutoResumoResponse[]>([]);
  readonly categoriasSelecionadas = signal<number[]>([]);
  readonly busca = signal('');
  readonly carregandoCategorias = signal(true);
  readonly carregandoProdutos = signal(true);
  readonly carregandoDetalhe = signal(false);
  readonly erroCategorias = signal<string | null>(null);
  readonly erroCatalogo = signal<string | null>(null);
  readonly erroConsulta = signal<string | null>(null);
  readonly detalhe = signal<ProdutoDetalheResponse | null>(null);
  readonly imagemSelecionada = signal(0);
  readonly destaqueSelecionado = signal(0);
  readonly marqueePausada = signal(false);
  readonly produtosDestaque = computed(() => this.produtos().slice(0, 3));

  private elementoComFocoAnterior: HTMLButtonElement | null = null;

  ngOnInit(): void {
    this.carregarCategorias();
    this.route.queryParamMap
      .pipe(takeUntilDestroyed(this.destroyRef))
      .subscribe((parametros) => this.aplicarParametrosDaUrl(parametros));
  }

  buscar(): void {
    void this.atualizarParametrosDaUrl(this.busca(), this.categoriasSelecionadas());
  }

  alternarCategoria(categoriaId: number): void {
    const selecionadas = new Set(this.categoriasSelecionadas());
    if (selecionadas.has(categoriaId)) {
      selecionadas.delete(categoriaId);
    } else {
      selecionadas.add(categoriaId);
    }

    void this.atualizarParametrosDaUrl(
      this.busca(),
      [...selecionadas].sort((a, b) => a - b),
    );
  }

  limparFiltros(): void {
    this.busca.set('');
    void this.atualizarParametrosDaUrl('', []);
  }

  abrirDetalhe(produto: ProdutoResumoResponse, evento: Event): void {
    const alvo = evento.currentTarget;
    this.elementoComFocoAnterior = alvo instanceof HTMLButtonElement ? alvo : null;
    this.detalhe.set(null);
    this.erroConsulta.set(null);
    this.imagemSelecionada.set(0);
    this.carregandoDetalhe.set(true);
    this.produtoDialog.nativeElement.showModal();

    this.api
      .buscarProduto(produto.id)
      .pipe(takeUntilDestroyed(this.destroyRef))
      .subscribe({
        next: (detalhe) => this.detalhe.set(detalhe),
        error: () => {
          this.carregandoDetalhe.set(false);
          this.erroConsulta.set('Não foi possível carregar os detalhes deste produto.');
        },
        complete: () => this.carregandoDetalhe.set(false),
      });
  }

  fecharDetalhe(): void {
    if (this.produtoDialog.nativeElement.open) {
      this.produtoDialog.nativeElement.close();
    }
  }

  aoFecharDialogo(): void {
    this.detalhe.set(null);
    this.carregandoDetalhe.set(false);
    this.elementoComFocoAnterior?.focus();
    this.elementoComFocoAnterior = null;
  }

  aoClicarNoDialogo(evento: MouseEvent): void {
    if (evento.target === evento.currentTarget) {
      this.fecharDetalhe();
    }
  }

  selecionarImagem(indice: number): void {
    this.imagemSelecionada.set(indice);
  }

  avancarDestaque(): void {
    const quantidade = this.produtosDestaque().length;
    if (quantidade > 1) {
      this.destaqueSelecionado.update((indice) => (indice + 1) % quantidade);
    }
  }

  voltarDestaque(): void {
    const quantidade = this.produtosDestaque().length;
    if (quantidade > 1) {
      this.destaqueSelecionado.update((indice) => (indice - 1 + quantidade) % quantidade);
    }
  }

  alternarMarquee(): void {
    this.marqueePausada.update((pausada) => !pausada);
  }

  produtoDestaqueAtual(): ProdutoResumoResponse | null {
    return this.produtosDestaque()[this.destaqueSelecionado()] ?? null;
  }

  imagemIndisponivel(evento: Event): void {
    const imagem = evento.currentTarget;
    if (imagem instanceof HTMLImageElement) {
      imagem.hidden = true;
      const alternativa = imagem.nextElementSibling;
      if (alternativa instanceof HTMLElement) {
        alternativa.hidden = false;
      }
    }
  }

  private carregarCategorias(): void {
    this.api
      .listarCategorias()
      .pipe(takeUntilDestroyed(this.destroyRef))
      .subscribe({
        next: (categorias) => this.categorias.set(categorias),
        error: () => {
          this.carregandoCategorias.set(false);
          this.erroCategorias.set('Não foi possível carregar as categorias.');
        },
        complete: () => this.carregandoCategorias.set(false),
      });
  }

  private aplicarParametrosDaUrl(parametros: ParamMap): void {
    const busca = parametros.get('busca') ?? '';
    const valorCategorias = parametros.get('categorias');
    const valores = valorCategorias ? valorCategorias.split(',') : [];
    const ids = valores.map((valor) => Number(valor));

    this.busca.set(busca);
    if (ids.some((id) => !Number.isSafeInteger(id) || id < 1)) {
      this.categoriasSelecionadas.set([]);
      this.erroCatalogo.set('O filtro de categorias na URL é inválido.');
      this.produtos.set([]);
      this.carregandoProdutos.set(false);
      return;
    }

    this.erroCatalogo.set(null);
    this.categoriasSelecionadas.set([...new Set(ids)].sort((a, b) => a - b));
    this.carregarProdutos(busca, this.categoriasSelecionadas());
  }

  private carregarProdutos(busca: string, categorias: number[]): void {
    this.carregandoProdutos.set(true);
    this.erroCatalogo.set(null);
    this.api
      .listarProdutos(busca, categorias)
      .pipe(takeUntilDestroyed(this.destroyRef))
      .subscribe({
        next: (produtos) => {
          this.produtos.set(produtos);
          this.destaqueSelecionado.set(0);
        },
        error: () => {
          this.produtos.set([]);
          this.erroCatalogo.set('Não foi possível carregar o catálogo. Tente novamente.');
          this.carregandoProdutos.set(false);
        },
        complete: () => this.carregandoProdutos.set(false),
      });
  }

  private async atualizarParametrosDaUrl(busca: string, categorias: number[]): Promise<void> {
    try {
      await this.router.navigate([], {
        relativeTo: this.route,
        queryParams: {
          busca: busca.trim() || null,
          categorias: categorias.length ? categorias.join(',') : null,
        },
        queryParamsHandling: 'merge',
      });
    } catch {
      this.erroCatalogo.set('Não foi possível atualizar os filtros na URL.');
    }
  }
}
