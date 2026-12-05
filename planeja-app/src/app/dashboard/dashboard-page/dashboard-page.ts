import { Component, inject, OnInit } from '@angular/core';
import { DashboardService } from '../dashboard-service';
import { Observable } from 'rxjs';
import { Dashboard, DespesaCategoriaResumo } from '../dados-dashboard';
import { Header } from '../../common/components/header/header';
import { AsyncPipe, CommonModule } from '@angular/common';

@Component({
  selector: 'app-dashboard-page',
  imports: [Header, CommonModule, AsyncPipe],
  templateUrl: './dashboard-page.html',
  styleUrl: './dashboard-page.scss',
})
export class DashboardPage implements OnInit {

  service = inject(DashboardService)
  dashboard$!: Observable<Dashboard>

  ngOnInit(): void {
    this.dashboard$ = this.service.obterDashboard()
  }

  percentual(valor: number, total: number) {
    if (!total) return 0

    const resultado = (valor / total) * 100.0
    return Math.round(resultado)
  }

  maiorDespesaCategoria(despesas: DespesaCategoriaResumo[]): number {
    if (despesas.length == 0) return 0

    let maior = despesas[0].valor
    for (let i = 0; i < despesas.length; i++) {
      if (i > maior) {
        maior = i
      }
    }
    return maior

    // const valoresDespesas = despesas.map(despesa => despesa.valor)
    // return Math.max(...valoresDespesas)
  }

  formatarMoeda(valor: number): string {
    return new Intl.NumberFormat("pt-br", {
      style: 'currency',
      currency: 'BRL'
    }).format(valor || 0)
  }

  formatarMes(mes: string): string {
    if (!mes) return ''

    const [ano, numMes] = mes.split('-').map(Number)
    const data = new Date(ano, numMes - 1, 1)

    return new Intl.DateTimeFormat("pt-br", {
      month: 'long',
      year: 'numeric'
    }).format(data)
  }
}