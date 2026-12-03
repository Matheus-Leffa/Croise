import { provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { TestBed } from '@angular/core/testing';

import { CatalogoApiService } from './catalogo-api.service';

describe('CatalogoApiService', () => {
  let service: CatalogoApiService;
  let http: HttpTestingController;

  beforeEach(() => {
    TestBed.configureTestingModule({
      providers: [CatalogoApiService, provideHttpClient(), provideHttpClientTesting()],
    });
    service = TestBed.inject(CatalogoApiService);
    http = TestBed.inject(HttpTestingController);
  });

  afterEach(() => http.verify());

  it('sends search and multiple category IDs using the documented query parameters', () => {
    service.listarProdutos('  croche  ', [2, 5]).subscribe();

    const request = http.expectOne(
      (candidate) => candidate.url === 'http://localhost:8080/api/produtos',
    );
    expect(request.request.method).toBe('GET');
    expect(request.request.params.get('busca')).toBe('croche');
    expect(request.request.params.get('categorias')).toBe('2,5');
    request.flush([]);
  });

  it('requests categories from the public endpoint', () => {
    service.listarCategorias().subscribe((categorias) => {
      expect(categorias).toEqual([{ id: 1, nome: 'Tops', descricao: null }]);
    });

    const request = http.expectOne('http://localhost:8080/api/categorias');
    expect(request.request.method).toBe('GET');
    request.flush([{ id: 1, nome: 'Tops', descricao: null }]);
  });
});
