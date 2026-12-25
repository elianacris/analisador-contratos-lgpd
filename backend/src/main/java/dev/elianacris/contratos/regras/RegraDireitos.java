package dev.elianacris.contratos.regras;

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

public class RegraDireitos implements Regra {

    private static final int MINIMO_DE_DIREITOS = 3;

    private static final Pattern TITULAR = padrao("titular(?:es)?", "direitos? previstos? na lgpd", "art(?:igo|\\.)? 18");

    private static final Pattern RENUNCIA = padrao("renunci\\w+", "abre mao", "abrem mao", "abdica\\w*");

    private static final Pattern ARTIGO_18 = padrao("art(?:igo|\\.)? 18");

    private static final Pattern CANAL = padrao(
            "encarregad[oa]", "dpo", "canal", "e-?mail", "[\\w.+-]+@[\\w.-]+", "formulario", "telefone");

    private static final List<Pattern> DIREITOS = List.of(
            padrao("confirmacao", "confirmar"),
            padrao("acesso", "acessar"),
            padrao("correcao", "corrigir", "retificacao", "retificar"),
            padrao("eliminacao", "eliminar", "exclusao", "excluir", "anonimizacao", "bloqueio"),
            padrao("portabilidade"),
            padrao("informacoes sobre", "informacao sobre"),
            padrao("revogacao", "revogar"));

    @Override
    public Achado verificar(Contrato contrato) {
        List<Frase> sobreTitular = filtrar(contrato, frase -> frase.contem(TITULAR));
        List<Frase> renuncias = sobreTitular.stream().filter(frase -> frase.contem(RENUNCIA)).toList();
        if (!renuncias.isEmpty()) {
            return achado(Situacao.VERMELHO,
                    "O contrato tenta fazer o titular abrir mão de direitos.",
                    "Retire a renúncia. Os direitos do art. 18 vêm da lei e o contrato deve facilitar o exercício deles.", renuncias);
        }
        List<Frase> comDireitos = sobreTitular.stream()
                .filter(frase -> frase.contem(ARTIGO_18) || quantosDireitos(List.of(frase)) > 0).toList();
        if (comDireitos.isEmpty()) {
            return achado(Situacao.VERMELHO,
                    "O contrato não trata dos direitos das pessoas donas dos dados.",
                    "Inclua os direitos do art. 18, como acesso, correção e eliminação, e um canal para pedi-los.", List.of());
        }
        boolean listaCompleta = comDireitos.stream().anyMatch(frase -> frase.contem(ARTIGO_18))
                || quantosDireitos(comDireitos) >= MINIMO_DE_DIREITOS;
        List<Frase> canais = filtrar(contrato, frase -> frase.contem(CANAL)
                && (frase.contem(TITULAR) || frase.contem(Expressoes.DADOS)));
        if (listaCompleta && !canais.isEmpty()) {
            List<Frase> todas = contrato.frases().stream()
                    .filter(frase -> comDireitos.contains(frase) || canais.contains(frase)).toList();
            return achado(Situacao.VERDE,
                    "O contrato garante os direitos do titular e indica um canal.",
                    "Confira se o canal funciona e quem responde aos pedidos.", todas);
        }
        String falta = listaCompleta
                ? "Falta um canal de contato, como o e-mail do encarregado de dados."
                : "Cite os direitos do art. 18 e indique um canal de contato, como o e-mail do encarregado.";
        return achado(Situacao.AMARELO, "O contrato cita direitos do titular, mas está incompleto.", falta, comDireitos);
    }

    private static long quantosDireitos(List<Frase> frases) {
        return DIREITOS.stream().filter(direito -> frases.stream().anyMatch(frase -> frase.contem(direito))).count();
    }

    private static Achado achado(Situacao situacao, String resumo, String sugestao, List<Frase> frases) {
        return Achado.de(Ponto.DIREITOS, situacao, resumo, sugestao, frases);
    }
}
