package br.desafio.qa.web.pages;

import br.desafio.qa.web.config.WebConfig;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.math.BigDecimal;
import java.util.List;

/**
 * Base dos Page Objects. Toda interação passa por uma espera explícita
 * (WebDriverWait com ExpectedConditions); não há sleep nem espera implícita.
 */
public abstract class BasePage {

    protected final WebDriver driver;
    private final WebDriverWait espera;

    protected BasePage(WebDriver driver) {
        this.driver = driver;
        this.espera = new WebDriverWait(driver, WebConfig.tempoMaximoDeEspera());
    }

    /** O SauceDemo expõe o atributo data-test para automação; é o seletor mais estável. */
    protected static By dataTest(String valor) {
        return By.cssSelector("[data-test='" + valor + "']");
    }

    protected WebElement visivel(By seletor) {
        return espera.until(ExpectedConditions.visibilityOfElementLocated(seletor));
    }

    protected void clicar(By seletor) {
        espera.until(ExpectedConditions.elementToBeClickable(seletor)).click();
    }

    protected void preencher(By seletor, String texto) {
        visivel(seletor).sendKeys(texto);
    }

    protected String texto(By seletor) {
        return visivel(seletor).getText();
    }

    protected List<String> textos(By seletor) {
        return espera.until(ExpectedConditions.visibilityOfAllElementsLocatedBy(seletor))
                .stream()
                .map(WebElement::getText)
                .toList();
    }

    /** Espera a navegação terminar no caminho indicado (ex.: "/cart.html"). */
    protected void esperarCaminho(String caminho) {
        espera.until(ExpectedConditions.urlContains(caminho));
    }

    /** Converte valores exibidos como "$29.99" ou "Item total: $39.98". */
    protected static BigDecimal valorMonetario(String texto) {
        return new BigDecimal(texto.substring(texto.indexOf('$') + 1).trim());
    }

    public String urlAtual() {
        return driver.getCurrentUrl();
    }
}
