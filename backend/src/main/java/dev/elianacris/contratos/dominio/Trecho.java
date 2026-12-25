package dev.elianacris.contratos.dominio;

/** Pedaço do contrato original. As posições servem para a tela grifar o texto. */
public record Trecho(int inicio, int fim, String texto) {
}
