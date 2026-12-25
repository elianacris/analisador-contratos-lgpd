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

public class RegraCompartilhamento implements Regra {

    private static final Pattern COMPARTILHAR = padrao(
            "compartilh\\w+", "transfer(?:ir|ira|irao|id[oa]s?|encia)", "ceder", "cedera", "cedid[oa]s?", "cessao",
            "repass\\w+", "terceir[oa]s?", "suboperador(?:es)?");

    /** Tira o controle do titular mesmo quando a frase tem cara de proibição. */
    private static final Pattern SEM_CONTROLE = padrao(
            "nao (?:sera|e) necessari[oa]", "dispensad[oa]s? (?:de |a |o )?(?:nov[oa] )?(?:aviso|autorizacao|consentimento)",
            "nao podera (?:se )?(?:opor|recusar|reclamar)");

    private static final Pattern LIVRE = padrao(
            "independentemente de", "livremente", "a seu (?:exclusivo )?criterio",
            "sem (?:a )?(?:necessidade|previ[oa]|nov[oa]|aviso|autorizacao|consentimento)");

    private static final Pattern CONTROLADO = padrao(
            "(?:mediante|com|apos) (?:a )?(?:previa )?(?:autorizacao|anuencia|aprovacao|consentimento)",
            "autorizacao (?:previa|expressa|por escrito)", "por forca de lei", "por determinacao (?:legal|judicial)",
            "obrigacao legal", "mesmas obrigacoes", "suboperador(?:es)?");

    @Override
    public Achado verificar(Contrato contrato) {
        List<Frase> sobreCompartilhar = filtrar(contrato, frase -> frase.contem(DADOS) && frase.contem(COMPARTILHAR));
        List<Frase> livres = sobreCompartilhar.stream()
                .filter(frase -> frase.contem(SEM_CONTROLE) || (frase.contem(LIVRE) && !frase.contem(PROIBICAO)))
                .toList();
        if (!livres.isEmpty()) {
            return achado(Situacao.VERMELHO,
                    "Os dados podem ir para terceiros sem controle.",
                    "Exija autorização prévia por escrito e diga quem recebe os dados e para quê.", livres);
        }
        List<Frase> controladas = sobreCompartilhar.stream()
                .filter(frase -> frase.contem(CONTROLADO) || frase.contem(PROIBICAO)).toList();
        if (!controladas.isEmpty()) {
            return achado(Situacao.VERDE,
                    "O compartilhamento é proibido ou depende de condições.",
                    "Confira se fornecedores de nuvem e suporte também estão cobertos por essa regra.", controladas);
        }
        if (!sobreCompartilhar.isEmpty()) {
            return achado(Situacao.AMARELO,
                    "O contrato fala em terceiros, mas não define limites.",
                    "Diga com quem os dados podem ser compartilhados, para quê e em que condições.", sobreCompartilhar);
        }
        return achado(Situacao.VERMELHO,
                "O contrato não diz se os dados podem ir para terceiros.",
                "Inclua uma regra clara: proibido, ou permitido só com autorização prévia e finalidade definida.", List.of());
    }

    private static Achado achado(Situacao situacao, String resumo, String sugestao, List<Frase> frases) {
        return Achado.de(Ponto.COMPARTILHAMENTO, situacao, resumo, sugestao, frases);
    }
}
