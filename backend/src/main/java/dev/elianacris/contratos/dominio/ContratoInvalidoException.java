package dev.elianacris.contratos.dominio;

public class ContratoInvalidoException extends RuntimeException {

    public ContratoInvalidoException(String mensagem) {
        super(mensagem);
    }
}
