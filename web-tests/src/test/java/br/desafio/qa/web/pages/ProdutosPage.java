package br.desafio.qa.web.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;

import java.util.List;
import java.util.Locale;

public class ProdutosPage extends BasePage {

    private static final By TITULO = dataTest("title");
    private static final By CONTADOR_DO_CARRINHO = dataTest("shopping-cart-badge");
    private static final By LINK_DO_CARRINHO = dataTest("shopping-cart-link");

    public ProdutosPage(WebDriver driver) {
        super(driver);
        esperarCaminho("/inventory.html");
    }

    public String titulo() {
        return texto(TITULO);
    }

    /**
     * Clica em "Add to cart" e espera o botão do mesmo produto virar "Remove".
     * A troca do botão e o contador do carrinho são atualizados juntos, então
     * depois dessa espera o contador já reflete o item adicionado.
     */
    public ProdutosPage adicionarAoCarrinho(String nomeDoProduto) {
        String sufixo = identificador(nomeDoProduto);
        clicar(dataTest("add-to-cart-" + sufixo));
        visivel(dataTest("remove-" + sufixo));
        return this;
    }

    /** Número exibido no ícone do carrinho; sem itens, o ícone não mostra número. */
    public int quantidadeNoCarrinho() {
        List<WebElement> contador = driver.findElements(CONTADOR_DO_CARRINHO);
        return contador.isEmpty() ? 0 : Integer.parseInt(contador.getFirst().getText());
    }

    public CarrinhoPage abrirCarrinho() {
        clicar(LINK_DO_CARRINHO);
        return new CarrinhoPage(driver);
    }

    /** Mesma regra do app para montar o data-test do botão: espaços viram hífen, tudo minúsculo. */
    private static String identificador(String nomeDoProduto) {
        return nomeDoProduto.trim().replaceAll("\\s+", "-").toLowerCase(Locale.ROOT);
    }
}
