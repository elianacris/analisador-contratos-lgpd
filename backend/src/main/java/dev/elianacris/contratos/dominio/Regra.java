package dev.elianacris.contratos.dominio;

/** Verifica um ponto do contrato. Para incluir um novo ponto, basta criar outra implementação. */
public interface Regra {

    Achado verificar(Contrato contrato);
}
