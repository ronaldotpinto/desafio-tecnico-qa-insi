package br.desafio.qa.web.pages;

import br.desafio.qa.web.data.DadosDeEntrega;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

/** Primeira etapa do checkout: nome, sobrenome e CEP. */
public class CheckoutInformacoesPage extends BasePage {

    private static final By NOME = dataTest("firstName");
    private static final By SOBRENOME = dataTest("lastName");
    private static final By CEP = dataTest("postalCode");
    private static final By CONTINUAR = dataTest("continue");
    private static final By ERRO = dataTest("error");

    public CheckoutInformacoesPage(WebDriver driver) {
        super(driver);
        esperarCaminho("/checkout-step-one.html");
    }

    public CheckoutInformacoesPage preencher(DadosDeEntrega dados) {
        preencherSeInformado(NOME, dados.nome());
        preencherSeInformado(SOBRENOME, dados.sobrenome());
        preencherSeInformado(CEP, dados.cep());
        return this;
    }

    /** Avanço que deve dar certo: devolve o resumo do pedido. */
    public CheckoutResumoPage continuar() {
        clicar(CONTINUAR);
        return new CheckoutResumoPage(driver);
    }

    /** Avanço que pode ser barrado pela validação do formulário. */
    public CheckoutInformacoesPage tentarContinuar() {
        clicar(CONTINUAR);
        return this;
    }

    public String mensagemDeErro() {
        return texto(ERRO);
    }

    private void preencherSeInformado(By campo, String valor) {
        if (valor != null && !valor.isBlank()) {
            preencher(campo, valor);
        }
    }
}
