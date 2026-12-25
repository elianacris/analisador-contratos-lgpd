package dev.elianacris.contratos.dominio;

import java.util.Comparator;
import java.util.List;

public class AnalisadorDeContratos {

    private final List<Regra> regras;

    public AnalisadorDeContratos(List<Regra> regras) {
        this.regras = List.copyOf(regras);
    }

    public Analise analisar(String texto) {
        Contrato contrato = Contrato.de(texto);
        List<Achado> achados = regras.stream()
                .map(regra -> regra.verificar(contrato))
                .sorted(Comparator.comparing(Achado::ponto))
                .toList();
        return Analise.de(achados);
    }
}
