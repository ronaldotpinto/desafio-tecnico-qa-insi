package br.desafio.qa.web.data;

/**
 * Usuários de demonstração do SauceDemo. As credenciais são públicas: a própria
 * tela de login as exibe.
 */
public record Usuario(String nome, String senha) {

    private static final String SENHA_DE_DEMONSTRACAO = "secret_sauce";

    public static final Usuario PADRAO = new Usuario("standard_user", SENHA_DE_DEMONSTRACAO);
    public static final Usuario BLOQUEADO = new Usuario("locked_out_user", SENHA_DE_DEMONSTRACAO);
}
