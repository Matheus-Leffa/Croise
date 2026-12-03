import { TestBed } from '@angular/core/testing';
import { provideRouter } from '@angular/router';
import { of } from 'rxjs';
import { vi } from 'vitest';

import { CatalogoApiService } from './catalogo-api.service';
import { CatalogoComponent } from './catalogo.component';

describe('CatalogoComponent', () => {
  const catalogoApi = {
    listarCategorias: vi.fn().mockReturnValue(of([])),
    listarProdutos: vi.fn().mockReturnValue(of([])),
    buscarProduto: vi.fn(),
  };

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [CatalogoComponent],
      providers: [provideRouter([]), { provide: CatalogoApiService, useValue: catalogoApi }],
    }).compileComponents();
  });

  it('exposes an accessible control to pause and resume the announcement', async () => {
    const fixture = TestBed.createComponent(CatalogoComponent);
    fixture.detectChanges();
    await fixture.whenStable();

    const root = fixture.nativeElement as HTMLElement;
    const header = root.querySelector('.site-header');
    const announcement = root.querySelector('.announcement');
    const main = root.querySelector('main');
    const button = root.querySelector<HTMLButtonElement>('.announcement-toggle')!;
    const track = root.querySelector<HTMLElement>('.announcement-track')!;

    expect(header?.nextElementSibling).toBe(announcement);
    expect(announcement?.nextElementSibling).toBe(main);
    expect(button.getAttribute('aria-label')).toBe('Pausar faixa de avisos');
    expect(button.getAttribute('aria-pressed')).toBe('false');
    expect(track.getAttribute('aria-hidden')).toBe('true');

    button.click();
    fixture.detectChanges();

    expect(button.textContent).toContain('Retomar');
    expect(button.getAttribute('aria-label')).toBe('Retomar faixa de avisos');
    expect(button.getAttribute('aria-pressed')).toBe('true');
    expect(track.classList.contains('paused')).toBe(true);

    button.click();
    fixture.detectChanges();

    expect(button.textContent).toContain('Pausar');
    expect(button.getAttribute('aria-pressed')).toBe('false');
    expect(track.classList.contains('paused')).toBe(false);
  });
});
