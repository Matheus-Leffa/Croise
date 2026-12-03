import { HttpClient, HttpParams } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { Observable } from 'rxjs';

import { environment } from '../../../environments/environment';
import {
  ProdutoDetalheResponse,
  ProdutoResumoResponse,
} from './models/catalogo.model';
import { CategoriaResponse } from '../categorias/models/categoria.model';

@Injectable({ providedIn: 'root' })
export class CatalogoApiService {
  private readonly http = inject(HttpClient);
  private readonly apiBaseUrl = environment.apiBaseUrl;

  listarCategorias(): Observable<CategoriaResponse[]> {
    return this.http.get<CategoriaResponse[]>(`${this.apiBaseUrl}/categorias`);
  }

  listarProdutos(busca: string, categorias: number[]): Observable<ProdutoResumoResponse[]> {
    let params = new HttpParams();
    const termo = busca.trim();

    if (termo) {
      params = params.set('busca', termo);
    }

    if (categorias.length) {
      params = params.set('categorias', categorias.join(','));
    }

    return this.http.get<ProdutoResumoResponse[]>(`${this.apiBaseUrl}/produtos`, { params });
  }

  buscarProduto(id: number): Observable<ProdutoDetalheResponse> {
    return this.http.get<ProdutoDetalheResponse>(`${this.apiBaseUrl}/produtos/${id}`);
  }
}
