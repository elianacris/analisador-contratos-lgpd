package dev.elianacris.contratos.dominio;

import java.util.List;

public record Achado(
        Ponto ponto,
        String titulo,
        Situacao situacao,
        String resumo,
        String sugestao,
        String baseLegal,
        List<Trecho> trechos) {

    public static Achado de(Ponto ponto, Situacao situacao, String resumo, String sugestao, List<Frase> frases) {
        List<Trecho> trechos = frases.stream().map(Frase::comoTrecho).toList();
        return new Achado(ponto, ponto.titulo(), situacao, resumo, sugestao, ponto.baseLegal(), trechos);
    }
}
