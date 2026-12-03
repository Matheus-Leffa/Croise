import { HttpErrorResponse } from '@angular/common/http';
import { TestBed } from '@angular/core/testing';
import { of, throwError } from 'rxjs';
import { vi } from 'vitest';

import { CategoriasAdminApiService } from '../categorias/categorias-admin-api.service';
import { AdminProdutosComponent } from './admin-produtos.component';
import { ProdutoAdminResponse } from './models/produto-admin.model';
import { ProdutosAdminApiService } from './produtos-admin-api.service';

describe('AdminProdutosComponent', () => {
  const produto: ProdutoAdminResponse = {
    id: 12,
    nome: 'Blusa',
    descricao: 'Feita à mão.',
    preco: 39.9,
    categoriaId: 3,
    categoriaNome: 'Tops',
    publicado: false,
    exclusaoPendente: false,
    imagens: [
      { id: 21, url: 'https://res.cloudinary.test/1.jpg', ordem: 1 },
      { id: 22, url: 'https://res.cloudinary.test/2.jpg', ordem: 2 },
      { id: 23, url: 'https://res.cloudinary.test/3.jpg', ordem: 3 },
    ],
  };

  let produtosApi: {
    listar: ReturnType<typeof vi.fn>;
    criarComImagens: ReturnType<typeof vi.fn>;
    atualizarComImagens: ReturnType<typeof vi.fn>;
    excluir: ReturnType<typeof vi.fn>;
  };
  let categoriasApi: { listar: ReturnType<typeof vi.fn> };

  beforeEach(async () => {
    produtosApi = {
      listar: vi.fn().mockReturnValue(of([])),
      criarComImagens: vi.fn().mockReturnValue(of(produto)),
      atualizarComImagens: vi.fn().mockReturnValue(of(produto)),
      excluir: vi.fn().mockReturnValue(
        of({ id: produto.id, pendente: true, mensagem: 'Exclusão pendente.' }),
      ),
    };
    categoriasApi = {
      listar: vi.fn().mockReturnValue(
        of([{ id: 3, nome: 'Tops', descricao: null }]),
      ),
    };

    await TestBed.configureTestingModule({
      imports: [AdminProdutosComponent],
      providers: [
        { provide: ProdutosAdminApiService, useValue: produtosApi },
        { provide: CategoriasAdminApiService, useValue: categoriasApi },
      ],
    }).compileComponents();
  });

  it('rejects a JPEG larger than 200,000 bytes', () => {
    const fixture = TestBed.createComponent(AdminProdutosComponent);
    const component = fixture.componentInstance;
    fixture.detectChanges();
    const root = fixture.nativeElement as HTMLElement;
    const input = root.querySelector<HTMLInputElement>('#product-image-0')!;
    Object.defineProperty(input, 'files', {
      configurable: true,
      value: [new File([new Uint8Array(200_001)], 'foto.jpg', { type: 'image/jpeg' })],
    });

    input.dispatchEvent(new Event('change'));

    expect(component.imagens()[0]).toBeNull();
    expect(component.errosImagem()[0]).toContain('200.000 bytes');
  });

  it('submits metadata and files in gallery order and adds the created product', () => {
    const fixture = TestBed.createComponent(AdminProdutosComponent);
    const component = fixture.componentInstance;
    fixture.detectChanges();
    const root = fixture.nativeElement as HTMLElement;

    component.nome.set('  Blusa  ');
    component.descricao.set('  Feita à mão.  ');
    component.preco.set(39.9);
    component.categoriaId.set(3);
    component.publicado.set(false);

    const imagens = ['frente.jpg', 'detalhe.jpg', 'costas.jpg'].map(
      (nome, indice) => {
        const arquivo = new File([`jpeg-${indice}`], nome, { type: 'image/jpeg' });
        const input = root.querySelector<HTMLInputElement>(`#product-image-${indice}`)!;
        Object.defineProperty(input, 'files', { configurable: true, value: [arquivo] });
        input.dispatchEvent(new Event('change'));
        return arquivo;
      },
    );

    component.salvar();

    expect(produtosApi.criarComImagens).toHaveBeenCalledWith(
      {
        nome: 'Blusa',
        descricao: 'Feita à mão.',
        preco: 39.9,
        categoriaId: 3,
        publicado: false,
      },
      imagens,
    );
    expect(component.produtos()).toEqual([produto]);
    expect(component.sucesso()).toBe('Produto cadastrado com sucesso.');
  });

  it('edits product data with reordered images and no replacements', () => {
    const fixture = TestBed.createComponent(AdminProdutosComponent);
    const component = fixture.componentInstance;
    fixture.detectChanges();

    component.produtos.set([produto]);
    component.editar(produto);
    component.moverImagem(0, 1);
    component.nome.set('Blusa atualizada');
    component.salvar();

    expect(produtosApi.atualizarComImagens).toHaveBeenCalledWith(
      produto.id,
      {
        nome: 'Blusa atualizada',
        descricao: produto.descricao,
        preco: produto.preco,
        categoriaId: produto.categoriaId,
        publicado: produto.publicado,
        ordemImagens: [22, 21, 23],
      },
      [null, null, null],
    );
    expect(component.produtos()).toEqual([produto]);
    expect(component.sucesso()).toBe('Produto atualizado com sucesso.');
  });

  it('marks a product as pending after a confirmed deletion request', () => {
    vi.spyOn(globalThis, 'confirm').mockReturnValue(true);
    const fixture = TestBed.createComponent(AdminProdutosComponent);
    const component = fixture.componentInstance;
    fixture.detectChanges();
    component.produtos.set([produto]);

    component.excluir(produto);

    expect(produtosApi.excluir).toHaveBeenCalledWith(produto.id);
    expect(component.produtos()[0].exclusaoPendente).toBe(true);
    expect(component.sucesso()).toBe('Exclusão pendente.');
    vi.restoreAllMocks();
  });

  it('shows an explicit message when Cloudinary is not configured', () => {
    produtosApi.criarComImagens.mockReturnValue(
      throwError(() => new HttpErrorResponse({ status: 503 })),
    );
    const fixture = TestBed.createComponent(AdminProdutosComponent);
    const component = fixture.componentInstance;
    fixture.detectChanges();

    component.nome.set('Blusa');
    component.descricao.set('Feita à mão.');
    component.preco.set(39.9);
    component.categoriaId.set(3);
    component.publicado.set(false);
    ['frente.jpg', 'detalhe.jpg', 'costas.jpg'].forEach((nome, indice) => {
      const input = (fixture.nativeElement as HTMLElement).querySelector<HTMLInputElement>(
        `#product-image-${indice}`,
      )!;
      Object.defineProperty(input, 'files', {
        configurable: true,
        value: [new File([`jpeg-${indice}`], nome, { type: 'image/jpeg' })],
      });
      input.dispatchEvent(new Event('change'));
    });

    component.salvar();

    expect(component.erro()).toBe('O armazenamento de imagens ainda não está configurado no backend.');
  });
});
