package br.com.isaacpatrocinio.planeja_api.dominio.lancamento;

import br.com.isaacpatrocinio.planeja_api.dominio.lancamento.dto.LancamentoDetalhes;
import br.com.isaacpatrocinio.planeja_api.dominio.lancamento.dto.LancamentoForm;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/lancamentos")
public class CadastroLancamentoController {

    private final LancamentoService service;

    public CadastroLancamentoController(LancamentoService service) {
        this.service = service;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public LancamentoDetalhes criar(@RequestBody @Valid LancamentoForm objForm) {
        return service.criar(objForm);
    }
}