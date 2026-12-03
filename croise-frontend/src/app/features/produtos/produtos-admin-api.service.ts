import { HttpClient } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { Observable } from 'rxjs';

import { environment } from '../../../environments/environment';
import {
  ProdutoAdminResponse,
  ProdutoCadastroRequest,
  ProdutoEdicaoRequest,
  ProdutoExclusaoResponse,
} from './models/produto-admin.model';

@Injectable({ providedIn: 'root' })
export class ProdutosAdminApiService {
  private readonly http = inject(HttpClient);
  private readonly apiBaseUrl = environment.apiBaseUrl;

  listar(): Observable<ProdutoAdminResponse[]> {
    return this.http.get<ProdutoAdminResponse[]>(`${this.apiBaseUrl}/admin/produtos`);
  }

  criarComImagens(
    dados: ProdutoCadastroRequest,
    imagens: File[],
  ): Observable<ProdutoAdminResponse> {
    const formulario = new FormData();
    formulario.append('dados', new Blob([JSON.stringify(dados)], { type: 'application/json' }));
    imagens.forEach((imagem) => formulario.append('imagens', imagem, imagem.name));
    return this.http.post<ProdutoAdminResponse>(
      `${this.apiBaseUrl}/admin/produtos/com-imagens`,
      formulario,
    );
  }

  atualizarComImagens(
    id: number,
    dados: ProdutoEdicaoRequest,
    imagens: Array<File | null>,
  ): Observable<ProdutoAdminResponse> {
    const formulario = new FormData();
    formulario.append('dados', new Blob([JSON.stringify(dados)], { type: 'application/json' }));
    imagens.forEach((imagem, indice) => {
      if (imagem) {
        formulario.append(`imagem${indice}`, imagem, imagem.name);
      }
    });
    return this.http.put<ProdutoAdminResponse>(
      `${this.apiBaseUrl}/admin/produtos/${id}/edicao`,
      formulario,
    );
  }

  excluir(id: number): Observable<ProdutoExclusaoResponse> {
    return this.http.delete<ProdutoExclusaoResponse>(`${this.apiBaseUrl}/admin/produtos/${id}`);
  }
}
