package br.desafio.qa.web.data;

/** Dados do formulário de checkout. Campo em branco não é preenchido. */
public record DadosDeEntrega(String nome, String sobrenome, String cep) {

    public static DadosDeEntrega validos() {
        return new DadosDeEntrega("Maria", "Souza", "01001-000");
    }

    public DadosDeEntrega semCep() {
        return new DadosDeEntrega(nome, sobrenome, "");
    }
}
