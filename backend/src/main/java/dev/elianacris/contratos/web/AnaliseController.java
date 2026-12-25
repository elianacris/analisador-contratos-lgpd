package dev.elianacris.contratos.web;

import dev.elianacris.contratos.dominio.AnalisadorDeContratos;
import dev.elianacris.contratos.dominio.Analise;
import dev.elianacris.contratos.dominio.ContratoInvalidoException;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

/** O texto do contrato não é gravado nem registrado em log. */
@RestController
@RequestMapping("/api/analises")
public class AnaliseController {

    private final AnalisadorDeContratos analisador;

    public AnaliseController(AnalisadorDeContratos analisador) {
        this.analisador = analisador;
    }

    @PostMapping
    public Analise analisar(@RequestBody Pedido pedido) {
        return analisador.analisar(pedido.texto());
    }

    @ExceptionHandler(ContratoInvalidoException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public Erro contratoInvalido(ContratoInvalidoException erro) {
        return new Erro(erro.getMessage());
    }

    public record Pedido(String texto) {
    }

    public record Erro(String mensagem) {
    }
}
