import { provideHttpClient, withInterceptors } from '@angular/common/http';
import {
  HttpTestingController,
  provideHttpClientTesting,
} from '@angular/common/http/testing';
import { TestBed } from '@angular/core/testing';

import { environment } from '../../../environments/environment';
import { apiSessionInterceptor } from '../auth/api-session.interceptor';
import { ProdutosAdminApiService } from './produtos-admin-api.service';

describe('ProdutosAdminApiService', () => {
  let service: ProdutosAdminApiService;
  let http: HttpTestingController;

  beforeEach(() => {
    TestBed.configureTestingModule({
      providers: [
        provideHttpClient(withInterceptors([apiSessionInterceptor])),
        provideHttpClientTesting(),
      ],
    });
    service = TestBed.inject(ProdutosAdminApiService);
    http = TestBed.inject(HttpTestingController);
  });

  afterEach(() => http.verify());

  it('sends product metadata and three files as multipart with session and CSRF', () => {
    const dados = {
      nome: 'Blusa',
      descricao: 'Feita à mão.',
      preco: 39.9,
      categoriaId: 3,
      publicado: false,
    };
    const imagens = [
      new File(['jpeg-1'], 'frente.jpg', { type: 'image/jpeg' }),
      new File(['jpeg-2'], 'detalhe.jpg', { type: 'image/jpeg' }),
      new File(['jpeg-3'], 'costas.jpg', { type: 'image/jpeg' }),
    ];

    service.criarComImagens(dados, imagens).subscribe();

    const csrfRequest = http.expectOne(`${environment.apiBaseUrl}/auth/csrf`);
    csrfRequest.flush({ headerName: 'X-XSRF-TOKEN', token: 'csrf-token' });

    const createRequest = http.expectOne(`${environment.apiBaseUrl}/admin/produtos/com-imagens`);
    expect(createRequest.request.method).toBe('POST');
    expect(createRequest.request.withCredentials).toBe(true);
    expect(createRequest.request.headers.get('X-XSRF-TOKEN')).toBe('csrf-token');
    expect(createRequest.request.headers.has('Content-Type')).toBe(false);

    const corpo = createRequest.request.body as FormData;
    expect(corpo.get('dados')).toBeInstanceOf(Blob);
    expect((corpo.get('dados') as Blob).type).toBe('application/json');
    expect(corpo.getAll('imagens').map((imagem) => (imagem as File).name)).toEqual([
      'frente.jpg',
      'detalhe.jpg',
      'costas.jpg',
    ]);
    createRequest.flush({ id: 12, ...dados, categoriaNome: 'Tops', imagens: [] });
  });
});
