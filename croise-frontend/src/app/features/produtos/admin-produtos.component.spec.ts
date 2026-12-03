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
    imagens: ['https://res.cloudinary.test/1.jpg'],
  };

  let produtosApi: {
    listar: ReturnType<typeof vi.fn>;
    criarComImagens: ReturnType<typeof vi.fn>;
  };
  let categoriasApi: { listar: ReturnType<typeof vi.fn> };

  beforeEach(async () => {
    produtosApi = {
      listar: vi.fn().mockReturnValue(of([])),
      criarComImagens: vi.fn().mockReturnValue(of(produto)),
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

  it('rejects a JPEG larger than 100,000 bytes', () => {
    const fixture = TestBed.createComponent(AdminProdutosComponent);
    const component = fixture.componentInstance;
    fixture.detectChanges();
    const root = fixture.nativeElement as HTMLElement;
    const input = root.querySelector<HTMLInputElement>('#product-image-0')!;
    Object.defineProperty(input, 'files', {
      configurable: true,
      value: [new File([new Uint8Array(100_001)], 'foto.jpg', { type: 'image/jpeg' })],
    });

    input.dispatchEvent(new Event('change'));

    expect(component.imagens()[0]).toBeNull();
    expect(component.errosImagem()[0]).toContain('100.000 bytes');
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
