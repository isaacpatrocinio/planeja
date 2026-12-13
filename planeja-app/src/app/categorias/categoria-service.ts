import { HttpClient } from '@angular/common/http';
import { inject, Injectable } from '@angular/core';
import { DadosCategoriaForm, DetalhesCategoria } from './dados-categoria';
import { PageResult } from '../common/pagination/page-result';
import { Observable } from 'rxjs';
import {environmentProd} from '../../environments/environment-prod';

@Injectable({
  providedIn: 'root',
})
export class CategoriaService {
  http = inject(HttpClient);
  baseUrl = environmentProd.apiUrl;

  criar(dados: DadosCategoriaForm): Observable<DetalhesCategoria> {
    return this.http.post<DetalhesCategoria>(`${this.baseUrl}/categorias`, dados);
  }

  listar(page: number = 0, size: number = 10): Observable<PageResult<DetalhesCategoria>> {
    const url = `${this.baseUrl}/categorias?page=${page}&size=${size}`;
    return this.http.get<PageResult<DetalhesCategoria>>(url);
  }

  mudarStatus(id: string): Observable<void> {
    const url = `${this.baseUrl}/categorias/${id}/status`;
    return this.http.patch<void>(url, null);
  }
}
