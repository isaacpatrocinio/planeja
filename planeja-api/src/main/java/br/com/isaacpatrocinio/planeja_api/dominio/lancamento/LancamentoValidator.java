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

        boolean isTipoReceita = TipoLancamento.RECEITA == dtoForm.tipo();
        boolean isTipoDespesa = TipoLancamento.DESPESA == dtoForm.tipo();
        boolean isStatusCategoriaInativo = Boolean.FALSE.equals(categoria.getAtivo());
        boolean isStatusCartaoInativo = Boolean.FALSE.equals(cartao.getAtivo());

        if (categoria == null) {
            result.add(new CampoInvalido("categoriaId", "Categoria não encontrada."));
        } else if (isStatusCategoriaInativo) {
            result.add(new CampoInvalido("categoriaId", "Categoria inativa."));
        }

        if (cartao != null && isTipoReceita) {
            result.add(new CampoInvalido("cartaoId", "Lançamento do tipo RECEITA não aceita cartão."));
        }

        if (isTipoDespesa && dtoForm.cartaoId() != null) {
            if (cartao == null) {
                result.add(new CampoInvalido("cartaoId", "Cartão não encontrado."));
            } else if (isStatusCartaoInativo) {
                result.add(new CampoInvalido("cartaoId", "Cartão inativo."));
            }
        }

        return result;
    }
}
