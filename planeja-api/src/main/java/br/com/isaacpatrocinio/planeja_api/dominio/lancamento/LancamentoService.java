package br.com.isaacpatrocinio.planeja_api.dominio.lancamento;

import br.com.isaacpatrocinio.planeja_api.common.exceptions.RegistroNaoEncontradoException;
import br.com.isaacpatrocinio.planeja_api.common.exceptions.ValidationException;
import br.com.isaacpatrocinio.planeja_api.dominio.cartao.CartaoRepository;
import br.com.isaacpatrocinio.planeja_api.dominio.cartao.model.CartaoEntity;
import br.com.isaacpatrocinio.planeja_api.dominio.categoria.CategoriaRepository;
import br.com.isaacpatrocinio.planeja_api.dominio.categoria.model.CategoriaEntity;
import br.com.isaacpatrocinio.planeja_api.dominio.lancamento.dto.LancamentoDetalhes;
import br.com.isaacpatrocinio.planeja_api.dominio.lancamento.dto.LancamentoForm;
import br.com.isaacpatrocinio.planeja_api.dominio.lancamento.mapper.LancamentoMapper;
import br.com.isaacpatrocinio.planeja_api.dominio.lancamento.model.LancamentoEntity;
import br.com.isaacpatrocinio.planeja_api.dominio.lancamento.model.TipoLancamento;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.YearMonth;
import java.time.temporal.ChronoField;
import java.util.UUID;

@Service
public class LancamentoService {

    private final LancamentoRepository lancamentoRepository;
    private final CategoriaRepository categoriaRepository;
    private final CartaoRepository cartaoRepository;
    private final LancamentoValidator validator;
    private final LancamentoMapper mapper;

    public LancamentoService(
            LancamentoRepository lancamentoRepository,
            CategoriaRepository categoriaRepository,
            CartaoRepository cartaoRepository,
            LancamentoValidator validator,
            LancamentoMapper mapper
    ) {
        this.lancamentoRepository = lancamentoRepository;
        this.cartaoRepository = cartaoRepository;
        this.categoriaRepository = categoriaRepository;
        this.mapper = mapper;
        this.validator = validator;
    }

    public LancamentoDetalhes criar(LancamentoForm dtoForm) {
        CategoriaEntity categoria = categoriaRepository.findById(dtoForm.categoriaId()).orElse(null);
        CartaoEntity cartao = null;
        if (dtoForm.cartaoId() != null) {
            cartao = cartaoRepository.findById(dtoForm.cartaoId()).orElse(null);
        }

        var result = validator.validar(dtoForm, categoria, cartao);
        if (result.isInvalido()) {
            throw new ValidationException(result.getCamposInvalidos());
        }

        LancamentoEntity entity = mapper.toEntity(dtoForm, categoria, cartao);
        lancamentoRepository.save(entity);
        return mapper.toDtoDetalhes(entity);
    }

    public Page<LancamentoDetalhes> listar(
            PageRequest pageRequest,
            TipoLancamento tipo,
            YearMonth mes,
            UUID categoriaId
    ) {
        Specification<LancamentoEntity> spec = Specification.unrestricted();

        if(tipo != null) {
            spec = spec.and(LancamentoSpecification.tipoEqual(tipo));
        }
        if(mes != null) {
            spec = spec.and(LancamentoSpecification.mesEqual(mes));
        }
        if(categoriaId != null) {
            spec = spec.and(LancamentoSpecification.categoriaEqual(categoriaId));
        }

        return lancamentoRepository
                .findAll(spec, pageRequest)
                .map(mapper::toDtoDetalhes);
    }

    public void deletar(UUID id) {
        var obj = lancamentoRepository.findById(id)
                .orElseThrow(RegistroNaoEncontradoException::new);
        lancamentoRepository.delete(obj);

    }
}
