package br.com.isaacpatrocinio.planeja_api.dominio.lancamento;

import br.com.isaacpatrocinio.planeja_api.dominio.lancamento.model.LancamentoEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface LancamentoRepository extends JpaRepository<LancamentoEntity, UUID> {
}