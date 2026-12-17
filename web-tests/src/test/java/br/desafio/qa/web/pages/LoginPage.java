package br.desafio.qa.web.pages;

import br.desafio.qa.web.config.WebConfig;
import br.desafio.qa.web.data.Usuario;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

public class LoginPage extends BasePage {

    private static final By USUARIO = dataTest("username");
    private static final By SENHA = dataTest("password");
    private static final By ENTRAR = dataTest("login-button");
    private static final By ERRO = dataTest("error");

    public LoginPage(WebDriver driver) {
        super(driver);
    }

    public LoginPage abrir() {
        driver.get(WebConfig.baseUrl() + "/");
        visivel(USUARIO);
        return this;
    }

    /** Login que deve dar certo: devolve a página de produtos já carregada. */
    public ProdutosPage entrarComo(Usuario usuario) {
        submeter(usuario);
        return new ProdutosPage(driver);
    }

    /** Login que pode ser recusado: permanece na tela de login. */
    public LoginPage tentarEntrarComo(Usuario usuario) {
        submeter(usuario);
        return this;
    }

    public String mensagemDeErro() {
        return texto(ERRO);
    }

    private void submeter(Usuario usuario) {
        preencher(USUARIO, usuario.nome());
        preencher(SENHA, usuario.senha());
        clicar(ENTRAR);
    }
}
