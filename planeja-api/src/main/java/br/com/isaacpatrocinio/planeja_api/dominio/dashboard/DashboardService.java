package br.com.isaacpatrocinio.planeja_api.dominio.dashboard;

import br.com.isaacpatrocinio.planeja_api.dominio.dashboard.dto.DespesaCategoriaResumo;
import br.com.isaacpatrocinio.planeja_api.dominio.dashboard.dto.ResumoFinanceiro;
import br.com.isaacpatrocinio.planeja_api.dominio.lancamento.LancamentoRepository;
import br.com.isaacpatrocinio.planeja_api.dominio.lancamento.model.TipoLancamento;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.List;

@Service
public class DashboardService {

    private final LancamentoRepository lancamentoRepository;

    public DashboardService(LancamentoRepository lancamentoRepository) {
        this.lancamentoRepository = lancamentoRepository;
    }

    public Dashboard obterDashboardDoMesAtual() {
        YearMonth mes = YearMonth.now();
        LocalDate inicioDoMes = mes.atDay(1);
        LocalDate fimDoMes = mes.atEndOfMonth();
        BigDecimal receitas = lancamentoRepository.somaPorTipoNoPeriodo(TipoLancamento.RECEITA, inicioDoMes, fimDoMes);
        BigDecimal despesas = lancamentoRepository.somaPorTipoNoPeriodo(TipoLancamento.DESPESA, inicioDoMes, fimDoMes);
        BigDecimal saldo = receitas.subtract(despesas);
        List<DespesaCategoriaResumo> despesasPorCategoria = lancamentoRepository
                .somaPorCategoriaPorPeriodo(TipoLancamento.DESPESA, inicioDoMes, fimDoMes)
                .stream()
                .map(
                        resultado -> new DespesaCategoriaResumo((String) resultado[0], (BigDecimal) resultado[1])
                )
                .toList();

        return new Dashboard(mes.toString(), new ResumoFinanceiro(receitas, despesas, saldo), despesasPorCategoria);
    }
}
