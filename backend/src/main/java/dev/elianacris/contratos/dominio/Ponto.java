package dev.elianacris.contratos.dominio;

public enum Ponto {
    FINALIDADE("Finalidade dos dados", "LGPD, art. 6º, I a III, e art. 9º, I"),
    PRAZO("Prazo de guarda", "LGPD, art. 9º, II, e arts. 15 e 16"),
    COMPARTILHAMENTO("Compartilhamento com terceiros", "LGPD, art. 7º, § 5º, e art. 9º, V"),
    DIREITOS("Direitos do titular", "LGPD, arts. 9º, VII, e 18"),
    RESPONSABILIDADE("Responsabilidade e multa", "LGPD, arts. 42 e 52");

    private final String titulo;
    private final String baseLegal;

    Ponto(String titulo, String baseLegal) {
        this.titulo = titulo;
        this.baseLegal = baseLegal;
    }

    public String titulo() {
        return titulo;
    }

    public String baseLegal() {
        return baseLegal;
    }
}
