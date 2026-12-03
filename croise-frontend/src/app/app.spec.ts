import { TestBed } from '@angular/core/testing';
import { Router, provideRouter } from '@angular/router';
import { RouterTestingHarness } from '@angular/router/testing';
import { of } from 'rxjs';
import { vi } from 'vitest';

import { AutenticacaoService } from './features/auth/autenticacao.service';
import { LoginComponent } from './features/auth/login.component';
import { CatalogoApiService } from './features/catalogo/catalogo-api.service';
import { routes } from './app.routes';
import { CatalogoComponent } from './features/catalogo/catalogo.component';

describe('App', () => {
  it('renders the public catalog route', async () => {
    const catalogoApi = {
      listarCategorias: vi.fn().mockReturnValue(of([])),
      listarProdutos: vi.fn().mockReturnValue(of([])),
      buscarProduto: vi.fn(),
    };

    await TestBed.configureTestingModule({
      providers: [provideRouter(routes), { provide: CatalogoApiService, useValue: catalogoApi }],
    }).compileComponents();

    const harness = await RouterTestingHarness.create();
    await harness.navigateByUrl('/', CatalogoComponent);
    await harness.fixture.whenStable();
    harness.fixture.detectChanges();

    expect(harness.routeNativeElement?.textContent).toContain('CROISÉ');
    expect(catalogoApi.listarProdutos).toHaveBeenCalledWith('', []);
  });

  it('redirects unauthenticated visitors from admin routes to login', async () => {
    const autenticacao = {
      validarSessao: vi.fn().mockReturnValue(of(null)),
      entrar: vi.fn(),
      sessao: vi.fn().mockReturnValue(null),
    };

    await TestBed.configureTestingModule({
      providers: [
        provideRouter(routes),
        { provide: CatalogoApiService, useValue: {} },
        { provide: AutenticacaoService, useValue: autenticacao },
      ],
    }).compileComponents();

    const harness = await RouterTestingHarness.create();
    await harness.navigateByUrl('/admin/categorias', LoginComponent);

    expect(TestBed.inject(Router).url).toBe(
      '/admin/login?returnUrl=%2Fadmin%2Fcategorias',
    );
    expect(autenticacao.validarSessao).toHaveBeenCalledOnce();
  });
});
