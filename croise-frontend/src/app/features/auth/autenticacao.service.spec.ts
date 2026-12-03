import { provideHttpClient, withInterceptors } from '@angular/common/http';
import {
  HttpTestingController,
  provideHttpClientTesting,
} from '@angular/common/http/testing';
import { TestBed } from '@angular/core/testing';

import { environment } from '../../../environments/environment';
import { apiSessionInterceptor } from './api-session.interceptor';
import { AutenticacaoService } from './autenticacao.service';
import { CsrfTokenService } from './csrf-token.service';
import { SessaoAdministradora } from './models/autenticacao.model';

describe('AutenticacaoService', () => {
  let service: AutenticacaoService;
  let http: HttpTestingController;

  beforeEach(() => {
    TestBed.configureTestingModule({
      providers: [
        provideHttpClient(withInterceptors([apiSessionInterceptor])),
        provideHttpClientTesting(),
      ],
    });
    service = TestBed.inject(AutenticacaoService);
    http = TestBed.inject(HttpTestingController);
  });

  afterEach(() => http.verify());

  it('obtains CSRF before login and stores the authenticated session in memory', () => {
    const sessao: SessaoAdministradora = {
      autenticado: true,
      email: 'admin@croise.com',
      nome: 'Administradora',
    };

    service.entrar(' admin@croise.com ', 'senha-segura').subscribe();

    const csrfRequest = http.expectOne(`${environment.apiBaseUrl}/auth/csrf`);
    expect(csrfRequest.request.method).toBe('GET');
    expect(csrfRequest.request.withCredentials).toBe(true);
    csrfRequest.flush({ headerName: 'X-XSRF-TOKEN', token: 'csrf-token' });

    const loginRequest = http.expectOne(`${environment.apiBaseUrl}/auth/login`);
    expect(loginRequest.request.method).toBe('POST');
    expect(loginRequest.request.body).toEqual({
      email: 'admin@croise.com',
      senha: 'senha-segura',
    });
    expect(loginRequest.request.headers.get('X-XSRF-TOKEN')).toBe('csrf-token');
    expect(loginRequest.request.withCredentials).toBe(true);
    loginRequest.flush(sessao);

    expect(service.sessao()).toEqual(sessao);
    expect(TestBed.inject(CsrfTokenService).token()).toBeNull();
  });

  it('treats only an unauthorized session response as unauthenticated', () => {
    let resposta: SessaoAdministradora | null | undefined;
    service.validarSessao().subscribe((sessao) => (resposta = sessao));

    const request = http.expectOne(`${environment.apiBaseUrl}/auth/me`);
    expect(request.request.withCredentials).toBe(true);
    request.flush(null, { status: 401, statusText: 'Unauthorized' });

    expect(resposta).toBeNull();
    service.validarSessao().subscribe((sessao) => expect(sessao).toBeNull());
    http.expectNone(`${environment.apiBaseUrl}/auth/me`);
  });
});
