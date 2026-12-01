package br.com.isaacpatrocinio.planeja_api.dominio.lancamento.dto;

import br.com.isaacpatrocinio.planeja_api.dominio.lancamento.model.TipoLancamento;

import java.math.BigDecimal;
import java.time.LocalDate;

public record LancamentoDetalhes(
        String id,
        String descricao,
        String categoriaId,
        String categoriaNome,
        String cartaoId,
        String cartaoNome,
        TipoLancamento tipo,
        LocalDate data,
        BigDecimal valor
) {
}