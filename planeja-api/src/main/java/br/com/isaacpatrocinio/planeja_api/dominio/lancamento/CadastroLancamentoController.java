package br.com.isaacpatrocinio.planeja_api.dominio.lancamento;

import br.com.isaacpatrocinio.planeja_api.dominio.cartao.CartaoService;
import br.com.isaacpatrocinio.planeja_api.dominio.cartao.dto.CartaoDetalhes;
import br.com.isaacpatrocinio.planeja_api.dominio.categoria.CategoriaService;
import br.com.isaacpatrocinio.planeja_api.dominio.categoria.dto.CategoriaDetalhes;
import br.com.isaacpatrocinio.planeja_api.dominio.lancamento.dto.LancamentoDetalhes;
import br.com.isaacpatrocinio.planeja_api.dominio.lancamento.dto.LancamentoForm;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping(value = "/lancamentos")
@CrossOrigin("*")
public class CadastroLancamentoController {

    private final LancamentoService lancamentoService;
    private final CategoriaService categoriaService;
    private final CartaoService cartaoService;

    public CadastroLancamentoController(
            LancamentoService lancamentoService,
            CategoriaService categoriaService,
            CartaoService cartaoService
    ) {
        this.lancamentoService = lancamentoService;
        this.categoriaService = categoriaService;
        this.cartaoService = cartaoService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public LancamentoDetalhes criar(@RequestBody @Valid LancamentoForm objForm) {
        return lancamentoService.criar(objForm);
    }

    @GetMapping(value = "/categorias-disponiveis")
    public List<CategoriaDetalhes> listarCategoriasDisponiveis() {
        return categoriaService.listarApenasAtivos();
    }

    @GetMapping(value = "/cartoes-disponiveis")
    public List<CartaoDetalhes> listarCartoesDisponiveis() {
        return cartaoService.listarApenasAtivos();
    }
}