package br.desafio.qa.web.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

import java.util.List;

public class CarrinhoPage extends BasePage {

    private static final By NOMES_DOS_ITENS = dataTest("inventory-item-name");
    private static final By CHECKOUT = dataTest("checkout");

    public CarrinhoPage(WebDriver driver) {
        super(driver);
        esperarCaminho("/cart.html");
    }

    public List<String> nomesDosItens() {
        return textos(NOMES_DOS_ITENS);
    }

    public CheckoutInformacoesPage irParaCheckout() {
        clicar(CHECKOUT);
        return new CheckoutInformacoesPage(driver);
    }
}
