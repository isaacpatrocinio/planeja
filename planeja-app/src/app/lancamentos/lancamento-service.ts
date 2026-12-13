import { HttpClient, HttpParams } from '@angular/common/http';
import { inject, Injectable } from '@angular/core';
import { Observable } from 'rxjs';
import { DadosLancamentoForm, DetalhesLancamento, FiltroLancamento } from './dados-lancamento';
import { DetalhesCategoria } from '../categorias/dados-categoria';
import { DetalhesCartao } from '../cartoes/dados-cartao';
import { PageResult } from '../common/pagination/page-result';
import { environmentProd} from '../../environments/environment-prod';

@Injectable({
  providedIn: 'root',
})
export class LancamentoService {
  http = inject(HttpClient);
  baseUrl = environmentProd.apiUrl;

  criar(dados: DadosLancamentoForm): Observable<DetalhesLancamento> {
    return this.http.post<DetalhesLancamento>(`${this.baseUrl}/lancamentos`, dados);
  }

  listarCategoriasDisponiveis(): Observable<DetalhesCategoria[]> {
    const endpointUrl = `${this.baseUrl}/lancamentos/categorias-disponiveis`;
    return this.http.get<DetalhesCategoria[]>(endpointUrl);
  }

  listarCartoesDisponiveis(): Observable<DetalhesCartao[]> {
    const endpointUrl = `${this.baseUrl}/lancamentos/cartoes-disponiveis`;
    return this.http.get<DetalhesCartao[]>(endpointUrl);
  }

  listar(filtros: FiltroLancamento): Observable<PageResult<DetalhesLancamento>> {
    let params = new HttpParams();
    if (filtros.mes) {
      params = params.set('mes', filtros.mes);
    }
    if (filtros.tipo) {
      params = params.set('tipo', filtros.tipo);
    }
    if (filtros.categoriaId) {
      params = params.set('categoria-id', filtros.categoriaId);
    }

    let page = filtros.page ?? 0;
    let size = filtros.size ?? 10;

    params = params.set('page', page).set('size', size);

    return this.http.get<PageResult<DetalhesLancamento>>(`${this.baseUrl}/lancamentos`, { params: params });
  }

  listarCategoriasParaFiltrar(): Observable<DetalhesCategoria[]> {
    const endpointUrl = `${this.baseUrl}/lancamentos/categorias-listagem`;
    return this.http.get<DetalhesCategoria[]>(endpointUrl);
  }

  deletarLancamento(id: string): Observable<void> {
    return this.http.delete<void>(`${this.baseUrl}/lancamentos/${id}`);
  }
}
