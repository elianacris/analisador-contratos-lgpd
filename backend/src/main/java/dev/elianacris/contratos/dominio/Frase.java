package dev.elianacris.contratos.dominio;

import java.util.regex.Pattern;

/** Frase do contrato, com o texto original e uma versão sem acento e em minúsculas para as buscas. */
public record Frase(int inicio, int fim, String original, String normalizada) {

    public boolean contem(Pattern padrao) {
        return padrao.matcher(normalizada).find();
    }

    Trecho comoTrecho() {
        return new Trecho(inicio, fim, original);
    }
}
