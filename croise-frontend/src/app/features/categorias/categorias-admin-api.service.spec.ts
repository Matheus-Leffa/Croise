import { provideHttpClient, withInterceptors } from '@angular/common/http';
import {
  HttpTestingController,
  provideHttpClientTesting,
} from '@angular/common/http/testing';
import { TestBed } from '@angular/core/testing';

import { environment } from '../../../environments/environment';
import { apiSessionInterceptor } from '../auth/api-session.interceptor';
import { CategoriasAdminApiService } from './categorias-admin-api.service';

describe('CategoriasAdminApiService', () => {
  let service: CategoriasAdminApiService;
  let http: HttpTestingController;

  beforeEach(() => {
    TestBed.configureTestingModule({
      providers: [
        provideHttpClient(withInterceptors([apiSessionInterceptor])),
        provideHttpClientTesting(),
      ],
    });
    service = TestBed.inject(CategoriasAdminApiService);
    http = TestBed.inject(HttpTestingController);
  });

  afterEach(() => http.verify());

  it('sends category mutations with the session cookie and CSRF header', () => {
    const categoria = { id: 8, nome: 'Tops', descricao: null };
    const requestBody = { nome: 'Tops', descricao: null };

    service.criar(requestBody).subscribe();

    const csrfRequest = http.expectOne(`${environment.apiBaseUrl}/auth/csrf`);
    csrfRequest.flush({ headerName: 'X-XSRF-TOKEN', token: 'csrf-token' });

    const createRequest = http.expectOne(`${environment.apiBaseUrl}/admin/categorias`);
    expect(createRequest.request.method).toBe('POST');
    expect(createRequest.request.body).toEqual(requestBody);
    expect(createRequest.request.headers.get('X-XSRF-TOKEN')).toBe('csrf-token');
    expect(createRequest.request.withCredentials).toBe(true);
    createRequest.flush(categoria);

    service.atualizar(8, { nome: 'Tops artesanais', descricao: 'Feitos à mão.' }).subscribe();
    const updateRequest = http.expectOne(`${environment.apiBaseUrl}/admin/categorias/8`);
    expect(updateRequest.request.method).toBe('PUT');
    expect(updateRequest.request.headers.get('X-XSRF-TOKEN')).toBe('csrf-token');
    updateRequest.flush({ ...categoria, nome: 'Tops artesanais' });

    service.excluir(8).subscribe();
    const deleteRequest = http.expectOne(`${environment.apiBaseUrl}/admin/categorias/8`);
    expect(deleteRequest.request.method).toBe('DELETE');
    expect(deleteRequest.request.headers.get('X-XSRF-TOKEN')).toBe('csrf-token');
    deleteRequest.flush(null);
  });
});
