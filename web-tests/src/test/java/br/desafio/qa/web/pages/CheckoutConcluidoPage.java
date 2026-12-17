package br.desafio.qa.web.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

/** Página de confirmação do pedido. */
public class CheckoutConcluidoPage extends BasePage {

    private static final By MENSAGEM = dataTest("complete-header");

    public CheckoutConcluidoPage(WebDriver driver) {
        super(driver);
        esperarCaminho("/checkout-complete.html");
    }

    public String mensagem() {
        return texto(MENSAGEM);
    }
}
