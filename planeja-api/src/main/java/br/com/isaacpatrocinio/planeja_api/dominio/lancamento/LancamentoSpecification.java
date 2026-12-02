package br.com.isaacpatrocinio.planeja_api.dominio.lancamento;

import br.com.isaacpatrocinio.planeja_api.dominio.lancamento.model.LancamentoEntity;
import br.com.isaacpatrocinio.planeja_api.dominio.lancamento.model.TipoLancamento;
import org.springframework.data.jpa.domain.Specification;

import java.time.LocalDate;
import java.time.YearMonth;
import java.util.UUID;

public class LancamentoSpecification {

    private LancamentoSpecification() {
    }

    public static Specification<LancamentoEntity> tipoEqual(TipoLancamento tipo) {
        return (root, query, builder) ->
                builder.equal(root.get("tipo"), tipo);
    }

    public static Specification<LancamentoEntity> mesEqual(YearMonth mes) {
        return (root, query, builder) ->
        {
            LocalDate inicioDoMes = mes.atDay(1);
            LocalDate fimDoMes = mes.atEndOfMonth();
            return builder.between(root.get("data"), inicioDoMes, fimDoMes);
        };
    }

    public static Specification<LancamentoEntity> categoriaEqual(UUID categoriaId) {
        return (root, query, builder) ->
                builder.equal(root.get("categoria").get("id"), categoriaId);
    }
}
