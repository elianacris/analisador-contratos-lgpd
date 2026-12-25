package dev.elianacris.contratos.dominio;

import java.util.List;

public record Analise(int verdes, int amarelos, int vermelhos, List<Achado> achados, String aviso) {

    private static final String AVISO =
            "Análise automática por palavras e expressões. Pode errar e não substitui a leitura de um advogado.";

    static Analise de(List<Achado> achados) {
        return new Analise(
                contar(achados, Situacao.VERDE),
                contar(achados, Situacao.AMARELO),
                contar(achados, Situacao.VERMELHO),
                achados,
                AVISO);
    }

    private static int contar(List<Achado> achados, Situacao situacao) {
        return (int) achados.stream().filter(achado -> achado.situacao() == situacao).count();
    }
}
