package br.desafio.qa.web.tests;

import br.desafio.qa.web.data.DadosDeEntrega;
import br.desafio.qa.web.data.Usuario;
import br.desafio.qa.web.pages.CheckoutConcluidoPage;
import br.desafio.qa.web.pages.CheckoutInformacoesPage;
import br.desafio.qa.web.pages.CheckoutResumoPage;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static br.desafio.qa.web.data.Catalogo.LANTERNA_DE_BICICLETA;
import static br.desafio.qa.web.data.Catalogo.MOCHILA;
import static org.assertj.core.api.Assertions.assertThat;

@DisplayName("Checkout")
class CheckoutTest extends BaseWebTest {

    @Test
    @DisplayName("Checkout completo termina com a confirmação do pedido")
    void deveConcluirACompra() {
        CheckoutResumoPage resumo = checkoutComDoisProdutos()
                .preencher(DadosDeEntrega.validos())
                .continuar();

        assertThat(resumo.nomesDosItens()).containsExactlyInAnyOrder(MOCHILA, LANTERNA_DE_BICICLETA);
        BigDecimal somaDosPrecos = resumo.precosDosItens().stream()
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        assertThat(resumo.subtotal()).isEqualByComparingTo(somaDosPrecos);

        CheckoutConcluidoPage concluido = resumo.finalizar();

        assertThat(concluido.mensagem()).isEqualTo("Thank you for your order!");
    }

    @Test
    @DisplayName("Checkout sem CEP não avança e informa que o campo é obrigatório")
    void deveExigirOCep() {
        CheckoutInformacoesPage informacoes = checkoutComDoisProdutos()
                .preencher(DadosDeEntrega.validos().semCep())
                .tentarContinuar();

        assertThat(informacoes.mensagemDeErro()).isEqualTo("Error: Postal Code is required");
        assertThat(informacoes.urlAtual()).endsWith("/checkout-step-one.html");
    }

    private CheckoutInformacoesPage checkoutComDoisProdutos() {
        return telaDeLogin().entrarComo(Usuario.PADRAO)
                .adicionarAoCarrinho(MOCHILA)
                .adicionarAoCarrinho(LANTERNA_DE_BICICLETA)
                .abrirCarrinho()
                .irParaCheckout();
    }
}
