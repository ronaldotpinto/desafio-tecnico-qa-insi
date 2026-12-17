package br.desafio.qa.email;

/** Situação de cada e-mail no CSV, com os rótulos do enunciado. */
public enum Status {

    VALIDO("Válido"),
    INVALIDO("Inválido"),
    /** O DNS não respondeu: o e-mail não é dado como inválido sem evidência. */
    NAO_VERIFICADO("Não verificado");

    private final String rotulo;

    Status(String rotulo) {
        this.rotulo = rotulo;
    }

    public String rotulo() {
        return rotulo;
    }
}
