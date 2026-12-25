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

public class RegraFinalidade implements Regra {

    private static final Pattern GENERICA = padrao(
            "qua(?:l|is)quer (?:outr[oa]s? )?(?:fim|fins|finalidades?)",
            "(?:todos os|diversos|outros) fins", "(?:todas as|diversas|outras) finalidades",
            "finalidades? que (?:julgar|entender|considerar)\\w*", "fins que (?:julgar|entender|considerar)\\w*");

    private static final Pattern DEFINIDA = padrao(
            "(?:exclusivamente|somente|apenas|unicamente) (?:para|com a finalidade|com o objetivo|na medida)",
            "(?:finalidade|objetivo) (?:exclusiv[oa]|especific[oa]|unic[oa]) de", "(?:com a|para a|tem por|tera por) finalidade de");

    @Override
    public Achado verificar(Contrato contrato) {
        List<Frase> sobreDados = filtrar(contrato, frase -> frase.contem(DADOS));
        List<Frase> genericas = sobreDados.stream()
                .filter(frase -> frase.contem(GENERICA) && !frase.contem(PROIBICAO)).toList();
        if (!genericas.isEmpty()) {
            return achado(Situacao.VERMELHO,
                    "A cláusula permite usar os dados para fins genéricos.",
                    "Troque a autorização aberta por uma lista fechada: quais dados serão usados e para quê.", genericas);
        }
        List<Frase> definidas = sobreDados.stream().filter(frase -> frase.contem(DEFINIDA)).toList();
        if (!definidas.isEmpty()) {
            return achado(Situacao.VERDE,
                    "O contrato diz para que os dados serão usados.",
                    "Confira se a finalidade descrita corresponde ao que acontece na prática.", definidas);
        }
        if (!sobreDados.isEmpty()) {
            return achado(Situacao.AMARELO,
                    "O contrato fala de dados pessoais, mas não deixa clara a finalidade.",
                    "Inclua uma frase como: “Os dados serão usados exclusivamente para…”.", sobreDados.subList(0, 1));
        }
        return achado(Situacao.VERMELHO,
                "O contrato não menciona dados pessoais.",
                "Se houver nome, CPF, e-mail ou outro dado de pessoas envolvido, inclua uma cláusula de proteção de dados.",
                List.of());
    }

    private static Achado achado(Situacao situacao, String resumo, String sugestao, List<Frase> frases) {
        return Achado.de(Ponto.FINALIDADE, situacao, resumo, sugestao, frases);
    }
}
