package br.com.isaacpatrocinio.planeja_api.dominio.dashboard;

import br.com.isaacpatrocinio.planeja_api.dominio.dashboard.dto.DespesaCategoriaResumo;
import br.com.isaacpatrocinio.planeja_api.dominio.dashboard.dto.ResumoFinanceiro;

import java.util.List;

public record Dashboard(
    String mes,
    ResumoFinanceiro resumoFinanceiro,
    List<DespesaCategoriaResumo> despesasPorCategoria
) {
}