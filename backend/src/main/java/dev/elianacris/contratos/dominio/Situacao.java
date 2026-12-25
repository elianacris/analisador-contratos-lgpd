package dev.elianacris.contratos.dominio;

public enum Situacao {
    /** O contrato trata do ponto de forma clara. */
    VERDE,
    /** O contrato toca no ponto, mas falta alguma coisa. */
    AMARELO,
    /** O ponto não aparece ou há uma cláusula arriscada. */
    VERMELHO
}
