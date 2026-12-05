package br.com.isaacpatrocinio.planeja_api.dominio.lancamento;

import br.com.isaacpatrocinio.planeja_api.dominio.lancamento.model.LancamentoEntity;
import br.com.isaacpatrocinio.planeja_api.dominio.lancamento.model.TipoLancamento;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

public interface LancamentoRepository extends
        JpaRepository<LancamentoEntity, UUID>,
        JpaSpecificationExecutor<LancamentoEntity> {

    @Query("""
            select coalesce(sum(lancamento.valor), 0)  from LancamentoEntity lancamento
            where lancamento.tipo = :tipo
            and lancamento.data between :inicio and :fim
        """)
    BigDecimal somaPorTipoNoPeriodo(
            @Param("tipo") TipoLancamento tipo,
            @Param("inicio") LocalDate inicio,
            @Param("fim") LocalDate fim
    );

    @Query("""
            select lancamento.categoria.nome, coalesce(sum(lancamento.valor), 0) from LancamentoEntity lancamento
            where lancamento.tipo = :tipo
            and lancamento.data between :inicio and :fim
            group by lancamento.categoria.nome
            order by sum(lancamento.valor) desc
        """)
    List<Object[]> somaPorCategoriaPorPeriodo(
            @Param("tipo") TipoLancamento tipo,
            @Param("inicio") LocalDate inicio,
            @Param("fim") LocalDate fim
    );
}