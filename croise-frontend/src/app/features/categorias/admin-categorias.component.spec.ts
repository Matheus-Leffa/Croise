import { HttpErrorResponse } from '@angular/common/http';
import { TestBed } from '@angular/core/testing';
import { of, throwError } from 'rxjs';
import { vi } from 'vitest';

import { CategoriasAdminApiService } from './categorias-admin-api.service';
import { AdminCategoriasComponent } from './admin-categorias.component';
import { CategoriaResponse } from './models/categoria.model';

describe('AdminCategoriasComponent', () => {
  const categoria: CategoriaResponse = {
    id: 3,
    nome: 'Tops',
    descricao: null,
  };

  let api: {
    listar: ReturnType<typeof vi.fn>;
    criar: ReturnType<typeof vi.fn>;
    atualizar: ReturnType<typeof vi.fn>;
    excluir: ReturnType<typeof vi.fn>;
  };

  beforeEach(async () => {
    api = {
      listar: vi.fn().mockReturnValue(of([categoria])),
      criar: vi.fn().mockReturnValue(of(categoria)),
      atualizar: vi.fn().mockReturnValue(of(categoria)),
      excluir: vi.fn().mockReturnValue(of(undefined)),
    };

    await TestBed.configureTestingModule({
      imports: [AdminCategoriasComponent],
      providers: [{ provide: CategoriasAdminApiService, useValue: api }],
    }).compileComponents();
  });

  it('trims form values and creates a category', () => {
    const fixture = TestBed.createComponent(AdminCategoriasComponent);
    const component = fixture.componentInstance;
    fixture.detectChanges();

    component.nome.set('  Tops  ');
    component.descricao.set('  Peças artesanais  ');
    component.salvar();

    expect(api.criar).toHaveBeenCalledWith({
      nome: 'Tops',
      descricao: 'Peças artesanais',
    });
    expect(component.sucesso()).toBe('Categoria criada.');
    expect(component.nome()).toBe('');
  });

  it('shows the backend conflict message when a category has products', () => {
    const confirmar = vi.spyOn(window, 'confirm').mockReturnValue(true);
    api.excluir.mockReturnValue(
      throwError(
        () =>
          new HttpErrorResponse({
            status: 409,
            error: { mensagem: 'A categoria possui produtos associados.' },
          }),
      ),
    );
    const fixture = TestBed.createComponent(AdminCategoriasComponent);
    const component = fixture.componentInstance;
    fixture.detectChanges();

    component.excluir(categoria);

    expect(confirmar).toHaveBeenCalledOnce();
    expect(api.excluir).toHaveBeenCalledWith(categoria.id);
    expect(component.erro()).toBe('A categoria possui produtos associados.');
    confirmar.mockRestore();
  });
});
