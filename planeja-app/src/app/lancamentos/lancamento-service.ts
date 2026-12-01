import { HttpClient } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { Observable } from 'rxjs';
import { DadosLancamentoForm, DetalhesLancamento } from './dados-lancamento';
import { DetalhesCategoria } from '../categorias/dados-categoria';
import { DetalhesCartao } from '../cartoes/dados-cartao';

@Injectable({
  providedIn: 'root',
})
export class LancamentoService {
  http = inject(HttpClient)
  baseUrl = 'http://localhost:8080/lancamentos'

  criar(dados : DadosLancamentoForm) : Observable<DetalhesLancamento> {
    return this.http.post<DetalhesLancamento>(this.baseUrl, dados)
  }

  listarCategoriasDisponiveis() : Observable<DetalhesCategoria[]> {
    const endpointUrl = `${this.baseUrl}/categorias-disponiveis`
    return this.http.get<DetalhesCategoria[]>(endpointUrl)
  }

  listarCartoesDisponiveis() : Observable<DetalhesCartao[]> {
    const endpointUrl = `${this.baseUrl}/cartoes-disponiveis`
    return this.http.get<DetalhesCartao[]>(endpointUrl)
  }
}
