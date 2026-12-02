package br.com.isaacpatrocinio.planeja_api.dominio.lancamento;

import br.com.isaacpatrocinio.planeja_api.dominio.lancamento.dto.LancamentoDetalhes;
import br.com.isaacpatrocinio.planeja_api.dominio.lancamento.model.TipoLancamento;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.UUID;

@RestController
@RequestMapping("/lancamentos")
public class ListagemLancamentoController {

    private final LancamentoService service;

    public ListagemLancamentoController(
            LancamentoService service
    ) {
        this.service = service;
    }

    @GetMapping
    public Page<LancamentoDetalhes> listar(
            @RequestParam(name = "page", defaultValue = "0", required = false) int page,
            @RequestParam(name = "size", defaultValue = "10", required = false) int size,
            @RequestParam(name = "mes", defaultValue = "", required = false) String mes,
            @RequestParam(name = "tipo", defaultValue = "", required = false) String tipo,
            @RequestParam(name = "categoria-id", defaultValue = "", required = false) UUID categoriaId
    ) {
        return service.listar(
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
}
