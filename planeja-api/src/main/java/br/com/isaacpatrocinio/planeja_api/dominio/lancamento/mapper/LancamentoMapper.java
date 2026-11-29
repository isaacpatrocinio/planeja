package br.com.isaacpatrocinio.planeja_api.dominio.lancamento.mapper;

import br.com.isaacpatrocinio.planeja_api.dominio.cartao.model.CartaoEntity;
import br.com.isaacpatrocinio.planeja_api.dominio.categoria.model.CategoriaEntity;
import br.com.isaacpatrocinio.planeja_api.dominio.lancamento.dto.LancamentoDetalhes;
import br.com.isaacpatrocinio.planeja_api.dominio.lancamento.dto.LancamentoForm;
import br.com.isaacpatrocinio.planeja_api.dominio.lancamento.model.LancamentoEntity;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface LancamentoMapper {

    @Mapping(target = "categoria", source = "categoria")
    @Mapping(target = "cartao", source = "cartao")
    @Mapping(target = "id", ignore = true)
    LancamentoEntity toEntity(LancamentoForm dtoForm, CategoriaEntity categoria, CartaoEntity cartao);

    @Mapping(target = "categoriaId", source = "categoria.id")
    @Mapping(target = "categoriaNome", source = "categoria.nome")
    @Mapping(target = "cartaoId", source = "cartao.id")
    @Mapping(target = "cartaoNome", source = "cartao.nome")
    LancamentoDetalhes toDtoDetalhes(LancamentoEntity entity);
}
