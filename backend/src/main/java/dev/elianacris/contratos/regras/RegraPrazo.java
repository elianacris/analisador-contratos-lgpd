package dev.elianacris.contratos.regras;

import static dev.elianacris.contratos.regras.Expressoes.DADOS;
import static dev.elianacris.contratos.regras.Expressoes.PROIBICAO;
import static dev.elianacris.contratos.regras.Expressoes.filtrar;
import static dev.elianacris.contratos.regras.Expressoes.padrao;

import dev.elianacris.contratos.dominio.Achado;
import dev.elianacris.contratos.dominio.Contrato;
import dev.elianacris.contratos.dominio.Frase;
import dev.elianacris.contratos.dominio.Ponto;
import dev.elianacris.contratos.dominio.Regra;
import dev.elianacris.contratos.dominio.Situacao;

import java.util.List;
import java.util.regex.Pattern;

public class RegraPrazo implements Regra {

    private static final Pattern GUARDA = padrao(
            "armazen\\w+", "conserva\\w*", "guarda\\w*", "mantid[oa]s?", "mante(?:r|ra|rao)", "retencao", "retid[oa]s?",
            "elimina\\w*", "exclui\\w*", "exclusao", "apaga\\w*", "descart\\w+");

    private static final Pattern SEM_FIM = padrao(
            "(?:prazo|tempo|periodo) indeterminado", "indefinidamente", "permanentemente",
            "sem (?:prazo|limite de (?:prazo|tempo))");

    private static final Pattern COM_FIM = padrao(
            "\\d+ (?:\\([^)]*\\) )?(?:dias?|mes(?:es)?|anos?)",
            "(?:apos|com) o (?:termino|encerramento|fim)", "ao (?:termino|final|fim)", "durante a vigencia");

    @Override
    public Achado verificar(Contrato contrato) {
        List<Frase> sobreGuarda = filtrar(contrato, frase -> frase.contem(DADOS) && frase.contem(GUARDA));
        List<Frase> semFim = sobreGuarda.stream()
                .filter(frase -> frase.contem(SEM_FIM) && !frase.contem(PROIBICAO)).toList();
        if (!semFim.isEmpty()) {
            return achado(Situacao.VERMELHO,
                    "Os dados podem ser guardados sem data para acabar.",
                    "Defina um prazo ou um evento que encerre a guarda, e diga o que acontece com os dados depois.", semFim);
        }
        List<Frase> comFim = sobreGuarda.stream().filter(frase -> frase.contem(COM_FIM)).toList();
        if (!comFim.isEmpty()) {
            return achado(Situacao.VERDE,
                    "O contrato define até quando os dados serão guardados.",
                    "Confira se o prazo combina com as obrigações legais do seu setor.", comFim);
        }
        if (!sobreGuarda.isEmpty()) {
            return achado(Situacao.AMARELO,
                    "O contrato fala em guardar ou eliminar dados, mas não diz quando.",
                    "Inclua um prazo, como: “eliminados em até 30 dias após o término do contrato”.", sobreGuarda);
        }
        return achado(Situacao.VERMELHO,
                "O contrato não diz por quanto tempo os dados serão guardados.",
                "Inclua o prazo de guarda e a obrigação de eliminar os dados no final, com as exceções legais.", List.of());
    }

    private static Achado achado(Situacao situacao, String resumo, String sugestao, List<Frase> frases) {
        return Achado.de(Ponto.PRAZO, situacao, resumo, sugestao, frases);
    }
}
