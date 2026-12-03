import { HttpClient } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { Observable } from 'rxjs';

import { environment } from '../../../environments/environment';
import { CategoriaRequest, CategoriaResponse } from './models/categoria.model';

@Injectable({ providedIn: 'root' })
export class CategoriasAdminApiService {
  private readonly http = inject(HttpClient);
  private readonly apiBaseUrl = environment.apiBaseUrl;

  listar(): Observable<CategoriaResponse[]> {
    return this.http.get<CategoriaResponse[]>(`${this.apiBaseUrl}/categorias`);
  }

  criar(categoria: CategoriaRequest): Observable<CategoriaResponse> {
    return this.http.post<CategoriaResponse>(`${this.apiBaseUrl}/admin/categorias`, categoria);
  }

  atualizar(id: number, categoria: CategoriaRequest): Observable<CategoriaResponse> {
    return this.http.put<CategoriaResponse>(
      `${this.apiBaseUrl}/admin/categorias/${id}`,
      categoria,
    );
  }

  excluir(id: number): Observable<void> {
    return this.http.delete<void>(`${this.apiBaseUrl}/admin/categorias/${id}`);
  }
}
