package br.com.isaacpatrocinio.planeja_api.dominio.lancamento;

import br.com.isaacpatrocinio.planeja_api.common.validation.CampoInvalido;
import br.com.isaacpatrocinio.planeja_api.common.validation.ValidationResult;
import br.com.isaacpatrocinio.planeja_api.dominio.cartao.model.CartaoEntity;
import br.com.isaacpatrocinio.planeja_api.dominio.categoria.model.CategoriaEntity;
import br.com.isaacpatrocinio.planeja_api.dominio.lancamento.dto.LancamentoForm;
import br.com.isaacpatrocinio.planeja_api.dominio.lancamento.model.TipoLancamento;
import org.springframework.stereotype.Component;

@Component
public class LancamentoValidator {

    public ValidationResult validar(LancamentoForm dtoForm, CategoriaEntity categoria, CartaoEntity cartao) {
        var result = ValidationResult.obter();

        if (categoria == null) {
            result.add(new CampoInvalido("categoriaId", "Categoria não encontrada."));
        } else if (Boolean.FALSE.equals(categoria.getAtivo())) {
            result.add(new CampoInvalido("categoriaId", "Categoria inativa."));
        }

        if (cartao != null && TipoLancamento.RECEITA == dtoForm.tipo()) {
            result.add(new CampoInvalido("cartaoId", "Lançamento do tipo RECEITA não aceita cartão."));
        }

        if (TipoLancamento.DESPESA == dtoForm.tipo() && dtoForm.cartaoId() != null) {
            if (cartao == null) {
                result.add(new CampoInvalido("cartaoId", "Cartão não encontrado."));
            } else if (Boolean.FALSE.equals(cartao.getAtivo())) {
                result.add(new CampoInvalido("cartaoId", "Cartão inativo."));
            }
        }

        return result;
    }
}
