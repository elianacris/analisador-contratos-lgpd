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

public class RegraResponsabilidade implements Regra {

    private static final Pattern INCIDENTE = padrao("vazamentos?", "incidentes?", "violacao d[ae] seguranca");

    private static final Pattern RESPONDER = padrao(
            "multas?", "responsabili\\w+", "responsave(?:l|is)", "respondera\\w*", "indeniza\\w*", "perdas e danos", "ressarci\\w*");

    private static final Pattern ISENCAO = padrao(
            "isent[oa]s?", "isenta", "exime\\w*", "nenhuma responsabilidade", "qualquer responsabilidade",
            "nao se (?:responsabiliza|responsabilizara)\\w*", "nao (?:sera|e) responsavel", "nao respondera\\w*");

    private static final Pattern CONSEQUENCIA = padrao(
            "multas? (?:\\w+ ){0,3}de (?:r\\$\\s*)?\\d[\\d.,]*", "indeniza\\w*", "perdas e danos", "ressarci\\w*");

    @Override
    public Achado verificar(Contrato contrato) {
        List<Frase> sobreDados = filtrar(contrato, frase ->
                (frase.contem(DADOS) || frase.contem(INCIDENTE)) && (frase.contem(RESPONDER) || frase.contem(ISENCAO)));
        List<Frase> isencoes = sobreDados.stream()
                .filter(frase -> frase.contem(ISENCAO) && !frase.contem(PROIBICAO)).toList();
        if (!isencoes.isEmpty()) {
            return achado(Situacao.VERMELHO,
                    "Uma das partes tenta se livrar da responsabilidade pelos dados.",
                    "Retire a isenção e diga quem responde, e como, em caso de vazamento ou uso indevido.", isencoes);
        }
        List<Frase> comConsequencia = sobreDados.stream().filter(frase -> frase.contem(CONSEQUENCIA)).toList();
        if (!comConsequencia.isEmpty()) {
            return achado(Situacao.VERDE,
                    "O contrato prevê consequência para o uso indevido dos dados.",
                    "Confira se o valor é proporcional e se há prazo para avisar sobre incidentes.", comConsequencia);
        }
        if (!sobreDados.isEmpty()) {
            return achado(Situacao.AMARELO,
                    "O contrato fala em responsabilidade pelos dados, mas não diz a consequência.",
                    "Inclua multa ou indenização e o prazo para comunicar incidentes de segurança.", sobreDados);
        }
        List<Frase> multasGerais = filtrar(contrato, frase -> frase.contem(CONSEQUENCIA));
        if (!multasGerais.isEmpty()) {
            return achado(Situacao.AMARELO,
                    "Há multa ou indenização no contrato, mas nada específico sobre dados pessoais.",
                    "Diga se essa penalidade também vale para vazamento e uso indevido de dados.", multasGerais);
        }
        return achado(Situacao.VERMELHO,
                "O contrato não diz quem responde se houver problema com os dados.",
                "Inclua responsabilidade, penalidade e prazo para comunicar incidentes de segurança.", List.of());
    }

    private static Achado achado(Situacao situacao, String resumo, String sugestao, List<Frase> frases) {
        return Achado.de(Ponto.RESPONSABILIDADE, situacao, resumo, sugestao, frases);
    }
}
