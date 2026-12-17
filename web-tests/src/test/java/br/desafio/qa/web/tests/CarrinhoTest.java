package br.desafio.qa.web.tests;

import br.desafio.qa.web.data.Usuario;
import br.desafio.qa.web.pages.CarrinhoPage;
import br.desafio.qa.web.pages.ProdutosPage;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static br.desafio.qa.web.data.Catalogo.LANTERNA_DE_BICICLETA;
import static br.desafio.qa.web.data.Catalogo.MOCHILA;
import static org.assertj.core.api.Assertions.assertThat;

@DisplayName("Carrinho")
class CarrinhoTest extends BaseWebTest {

    @Test
    @DisplayName("Adicionar dois produtos leva o contador do carrinho de 0 para 2")
    void deveAtualizarContadorAoAdicionarDoisProdutos() {
        ProdutosPage produtos = telaDeLogin().entrarComo(Usuario.PADRAO);
        assertThat(produtos.quantidadeNoCarrinho()).isZero();

        produtos.adicionarAoCarrinho(MOCHILA)
                .adicionarAoCarrinho(LANTERNA_DE_BICICLETA);

        assertThat(produtos.quantidadeNoCarrinho()).isEqualTo(2);
    }

    @Test
    @DisplayName("Os produtos adicionados aparecem no carrinho")
    void deveListarNoCarrinhoOsProdutosAdicionados() {
        CarrinhoPage carrinho = telaDeLogin().entrarComo(Usuario.PADRAO)
                .adicionarAoCarrinho(MOCHILA)
                .adicionarAoCarrinho(LANTERNA_DE_BICICLETA)
                .abrirCarrinho();

        assertThat(carrinho.nomesDosItens())
                .containsExactlyInAnyOrder(MOCHILA, LANTERNA_DE_BICICLETA);
    }
}
