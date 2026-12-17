package br.desafio.qa.web.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

import java.math.BigDecimal;
import java.util.List;

/** Segunda etapa do checkout: resumo do pedido antes de finalizar. */
public class CheckoutResumoPage extends BasePage {

    private static final By NOMES_DOS_ITENS = dataTest("inventory-item-name");
    private static final By PRECOS_DOS_ITENS = dataTest("inventory-item-price");
    private static final By SUBTOTAL = dataTest("subtotal-label");
    private static final By FINALIZAR = dataTest("finish");

    public CheckoutResumoPage(WebDriver driver) {
        super(driver);
        esperarCaminho("/checkout-step-two.html");
    }

    public List<String> nomesDosItens() {
        return textos(NOMES_DOS_ITENS);
    }

    public List<BigDecimal> precosDosItens() {
        return textos(PRECOS_DOS_ITENS).stream().map(BasePage::valorMonetario).toList();
    }

    /** Valor de "Item total", antes dos impostos. */
    public BigDecimal subtotal() {
        return valorMonetario(texto(SUBTOTAL));
    }

    public CheckoutConcluidoPage finalizar() {
        clicar(FINALIZAR);
        return new CheckoutConcluidoPage(driver);
    }
}
