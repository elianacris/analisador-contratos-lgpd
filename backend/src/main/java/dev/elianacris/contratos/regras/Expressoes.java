package dev.elianacris.contratos.regras;

import dev.elianacris.contratos.dominio.Contrato;
import dev.elianacris.contratos.dominio.Frase;

import java.util.List;
import java.util.function.Predicate;
import java.util.regex.Pattern;

/** Expressões usadas por mais de uma regra. Todas valem para texto sem acento e em minúsculas. */
final class Expressoes {

    static final Pattern DADOS = padrao(
            "dados? pessoa(?:l|is)", "dados? sensive(?:l|is)", "(?:os|seus|tais|esses|estes) dados", "dados d[oae]s? \\w+",
            "informacoes pessoais", "lgpd", "lei geral de protecao de dados", "13\\.?709");

    /** Frase que proíbe algo protege o titular, mesmo quando cita uma prática arriscada. */
    static final Pattern PROIBICAO = padrao(
            "vedad[oa]s?", "proibid[oa]s?", "em nenhuma hipotese", "em hipotese alguma", "jamais",
            "nao (?:podera|poderao|pode|podem|devera|deverao)",
            "nao (?:utilizara|usara|compartilhara|cedera|transferira|repassara)",
            "nao sera[o]? (?:usad|utilizad|compartilhad|cedid|transferid|repassad|tratad)\\w*");

    private Expressoes() {
    }

    /** Aceita qualquer espaço entre as palavras, inclusive quebra de linha. */
    static Pattern padrao(String... opcoes) {
        String todas = String.join("|", opcoes).replace(" ", "\\s+");
        return Pattern.compile("(?<![a-z0-9])(?:" + todas + ")(?![a-z0-9])");
    }

    static List<Frase> filtrar(Contrato contrato, Predicate<Frase> criterio) {
        return contrato.frases().stream().filter(criterio).toList();
    }
}
