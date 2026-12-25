package dev.elianacris.contratos.web;

import dev.elianacris.contratos.dominio.AnalisadorDeContratos;
import dev.elianacris.contratos.regras.RegraCompartilhamento;
import dev.elianacris.contratos.regras.RegraDireitos;
import dev.elianacris.contratos.regras.RegraFinalidade;
import dev.elianacris.contratos.regras.RegraPrazo;
import dev.elianacris.contratos.regras.RegraResponsabilidade;

import java.util.List;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class AnaliseConfig {

    @Bean
    public AnalisadorDeContratos analisadorDeContratos() {
        return new AnalisadorDeContratos(List.of(
                new RegraFinalidade(),
                new RegraPrazo(),
                new RegraCompartilhamento(),
                new RegraDireitos(),
                new RegraResponsabilidade()));
    }
}
