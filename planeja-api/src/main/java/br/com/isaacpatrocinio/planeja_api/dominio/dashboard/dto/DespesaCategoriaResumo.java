package br.com.isaacpatrocinio.planeja_api.dominio.dashboard.dto;

import java.math.BigDecimal;

public record DespesaCategoriaResumo(
        String categoria,
        BigDecimal valor
) {
}