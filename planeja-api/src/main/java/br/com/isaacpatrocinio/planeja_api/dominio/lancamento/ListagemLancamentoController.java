package br.com.isaacpatrocinio.planeja_api.dominio.lancamento;

import br.com.isaacpatrocinio.planeja_api.dominio.categoria.CategoriaService;
import br.com.isaacpatrocinio.planeja_api.dominio.categoria.dto.CategoriaDetalhes;
import br.com.isaacpatrocinio.planeja_api.dominio.lancamento.dto.LancamentoDetalhes;
import br.com.isaacpatrocinio.planeja_api.dominio.lancamento.model.TipoLancamento;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.time.YearMonth;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/lancamentos")
public class ListagemLancamentoController {

    private final LancamentoService lancamentoService;
    private final CategoriaService categoriaService;

    public ListagemLancamentoController(
            LancamentoService lancamentoService,
            CategoriaService categoriaService
    ) {
        this.lancamentoService = lancamentoService;
        this.categoriaService = categoriaService;
    }

    @GetMapping
    public Page<LancamentoDetalhes> listar(
            @RequestParam(name = "page", defaultValue = "0", required = false) int page,
            @RequestParam(name = "size", defaultValue = "10", required = false) int size,
            @RequestParam(name = "mes", defaultValue = "", required = false) String mes,
            @RequestParam(name = "tipo", defaultValue = "", required = false) String tipo,
            @RequestParam(name = "categoria-id", defaultValue = "", required = false) UUID categoriaId
    ) {
        return lancamentoService.listar(
                PageRequest.of(page, size),
                parseStringToTipoLancamento(tipo),
                parseStringToYearMonth(mes),
                categoriaId
        );
    }

    private YearMonth parseStringToYearMonth(String mes) {
        if (mes == null || mes.isBlank()) {
            return null;
        }

        try {
            return YearMonth.parse(mes);
        } catch(DateTimeParseException e) {
            throw new ResponseStatusException(HttpStatus.UNPROCESSABLE_CONTENT, "Parâmetro 'mes' incorreto, o formato aceito é: yyyy-MM");
        }
    }

    private TipoLancamento parseStringToTipoLancamento(String tipo) {
        if(tipo == null || tipo.isBlank()) {
            return null;
        }

        try {
            return TipoLancamento.valueOf(tipo);
        } catch(IllegalArgumentException e) {
            throw new ResponseStatusException(HttpStatus.UNPROCESSABLE_CONTENT, "Parâmetro 'tipo' é inválido, os valores aceitos são: 'RECEITA' e 'DESPESA'.");
        }
    }

    @GetMapping(value = "/categorias-listagem")
    public List<CategoriaDetalhes> listarCategorias() {
        return categoriaService.listarTodos();
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deletar(@PathVariable("id") UUID id) {
        lancamentoService.deletar(id);
        return ResponseEntity.noContent().build();
    }
}
