package dev.elianacris.contratos.dominio;

import java.text.Normalizer;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** Contrato dividido em frases. O texto fica só na memória, durante a análise. */
public final class Contrato {

    public static final int TAMANHO_MINIMO = 100;
    public static final int TAMANHO_MAXIMO = 50_000;

    /**
     * Fim de frase: pontuação seguida de espaço, linha em branco ou linha que abre um novo item.
     * Quebra de linha simples não conta, porque texto copiado de PDF vem quebrado no meio da frase.
     */
    private static final Pattern FIM_DE_FRASE = Pattern.compile(
            "[.;!?](?=\\s|$)|\\n\\s*\\n|\\n(?=\\s*(?:clausula\\b|paragrafo\\b|§|\\d+(?:\\.\\d+)*[.)\\-\\s]|[a-z]\\)))");

    private static final Pattern ABREVIACAO = Pattern.compile(
            "(?:\\b(?:arts?|inc|al|par|n|no|dr|dra|sr|sra|ltda|cia|av|ex)|(?:^|\\s)\\d+(?:\\.\\d+)*)$");

    private final List<Frase> frases;

    private Contrato(List<Frase> frases) {
        this.frases = List.copyOf(frases);
    }

    public static Contrato de(String texto) {
        if (texto == null || texto.strip().length() < TAMANHO_MINIMO) {
            throw new ContratoInvalidoException(
                    "O texto é curto demais para analisar. Cole pelo menos " + TAMANHO_MINIMO + " caracteres do contrato.");
        }
        if (texto.length() > TAMANHO_MAXIMO) {
            throw new ContratoInvalidoException(
                    "O texto passa de 50 mil caracteres. Cole só as cláusulas que tratam de dados pessoais.");
        }
        return new Contrato(dividir(texto));
    }

    public List<Frase> frases() {
        return frases;
    }

    private static List<Frase> dividir(String texto) {
        String normalizado = normalizar(texto);
        List<Frase> frases = new ArrayList<>();
        Matcher fim = FIM_DE_FRASE.matcher(normalizado);
        int inicio = 0;
        while (fim.find()) {
            boolean ponto = normalizado.charAt(fim.start()) == '.';
            if (ponto && ABREVIACAO.matcher(normalizado.substring(inicio, fim.start())).find()) {
                continue;
            }
            adicionar(frases, texto, normalizado, inicio, fim.end());
            inicio = fim.end();
        }
        adicionar(frases, texto, normalizado, inicio, texto.length());
        return frases;
    }

    private static void adicionar(List<Frase> frases, String texto, String normalizado, int inicio, int fim) {
        while (inicio < fim && Character.isWhitespace(normalizado.charAt(inicio))) {
            inicio++;
        }
        while (fim > inicio && Character.isWhitespace(normalizado.charAt(fim - 1))) {
            fim--;
        }
        if (inicio < fim) {
            frases.add(new Frase(inicio, fim, texto.substring(inicio, fim), normalizado.substring(inicio, fim)));
        }
    }

    /** Troca caractere por caractere, para que as posições continuem valendo no texto original. */
    static String normalizar(String texto) {
        StringBuilder saida = new StringBuilder(texto.length());
        for (char c : texto.toCharArray()) {
            saida.append(Character.toLowerCase(simplificar(c)));
        }
        return saida.toString();
    }

    private static char simplificar(char c) {
        if (c < 128 || Character.isSurrogate(c)) {
            return c;
        }
        // O Word usa espaços especiais, que as buscas não reconheceriam.
        return Character.isSpaceChar(c) ? ' ' : Normalizer.normalize(String.valueOf(c), Normalizer.Form.NFD).charAt(0);
    }
}
