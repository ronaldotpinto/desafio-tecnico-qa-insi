package br.desafio.qa.api.tests;

import br.desafio.qa.api.client.CarrinhoClient;
import br.desafio.qa.api.client.ProdutoClient;
import br.desafio.qa.api.model.Carrinho;
import br.desafio.qa.api.model.ItemCarrinho;
import br.desafio.qa.api.model.ItemNovoCarrinho;
import br.desafio.qa.api.model.NovoCarrinho;
import br.desafio.qa.api.model.Produto;
import io.restassured.response.Response;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

import static io.restassured.module.jsv.JsonSchemaValidator.matchesJsonSchemaInClasspath;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.within;

/**
 * Validações de carrinho com produtos e carrinhos que existem na base da API,
 * o que permite verificar a correspondência dos dados (passo 3 do enunciado)
 * e a remoção (passo 4).
 */
@DisplayName("Carrinhos")
class CarrinhoTest {

    private static final int USUARIO = 1;
    private static final BigDecimal TOLERANCIA = new BigDecimal("0.05");

    private final ProdutoClient produtos = new ProdutoClient();
    private final CarrinhoClient carrinhos = new CarrinhoClient();

    @Test
    @DisplayName("Carrinho criado com produtos existentes devolve os itens correspondentes")
    void deveCriarCarrinhoComItensCorrespondentes() {
        Produto produto1 = consultarProduto(1);
        Produto produto2 = consultarProduto(2);
        Map<Integer, Integer> quantidades = Map.of(produto1.id(), 2, produto2.id(), 1);

        NovoCarrinho novo = new NovoCarrinho(USUARIO, List.of(
                new ItemNovoCarrinho(produto1.id(), 2),
                new ItemNovoCarrinho(produto2.id(), 1)));

        Carrinho carrinho = carrinhos.criar(novo)
                .then().statusCode(StatusEsperado.CRIADO)
                .extract().as(Carrinho.class);

        assertThat(carrinho.id()).isNotNull();
        assertThat(carrinho.userId()).isEqualTo(USUARIO);
        assertThat(carrinho.products()).hasSize(2);

        Map<Integer, Produto> esperados = Map.of(produto1.id(), produto1, produto2.id(), produto2);
        for (ItemCarrinho item : carrinho.products()) {
            Produto esperado = esperados.get(item.id());
            assertThat(esperado).as("item %s não foi enviado", item.id()).isNotNull();
            assertThat(item.title()).isEqualTo(esperado.title());
            assertThat(item.price()).isEqualByComparingTo(esperado.price());
            assertThat(item.quantity()).isEqualTo(quantidades.get(item.id()));
        }

        validarTotais(carrinho);
        assertThat(carrinho.totalQuantity()).isEqualTo(3);
    }

    @Test
    @DisplayName("Consultar carrinho existente respeita o contrato e os totais batem")
    void deveConsultarCarrinhoExistente() {
        Carrinho carrinho = carrinhos.consultar(1)
                .then().statusCode(200)
                .body(matchesJsonSchemaInClasspath("schemas/carrinho.json"))
                .extract().as(Carrinho.class);

        assertThat(carrinho.id()).isEqualTo(1);
        assertThat(carrinho.products()).isNotEmpty();
        validarTotais(carrinho);
    }

    @Test
    @DisplayName("Remover carrinho existente retorna isDeleted = true")
    void deveRemoverCarrinho() {
        Carrinho removido = carrinhos.remover(1)
                .then().statusCode(200)
                .extract().as(Carrinho.class);

        assertThat(removido.id()).isEqualTo(1);
        assertThat(removido.isDeleted()).isTrue();
        assertThat(removido.deletedOn()).isNotBlank();
    }

    @Test
    @DisplayName("Consultar carrinho inexistente retorna 404")
    void deveRetornar404ParaCarrinhoInexistente() {
        Response resposta = carrinhos.consultar(999_999);

        assertThat(resposta.statusCode()).isEqualTo(404);
        assertThat(resposta.jsonPath().getString("message")).contains("not found");
    }

    private Produto consultarProduto(int id) {
        return produtos.consultar(id).then().statusCode(200).extract().as(Produto.class);
    }

    /** Invariantes do carrinho: contagens e totais coerentes com os itens. */
    private static void validarTotais(Carrinho carrinho) {
        List<ItemCarrinho> itens = carrinho.products();

        assertThat(carrinho.totalProducts()).isEqualTo(itens.size());
        assertThat(carrinho.totalQuantity())
                .isEqualTo(itens.stream().mapToInt(ItemCarrinho::quantity).sum());

        for (ItemCarrinho item : itens) {
            BigDecimal esperado = item.price().multiply(BigDecimal.valueOf(item.quantity()));
            assertThat(item.total()).as("total do item %s", item.id())
                    .isCloseTo(esperado, within(TOLERANCIA));
        }

        BigDecimal somaDosItens = itens.stream().map(ItemCarrinho::total)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        assertThat(carrinho.total()).isCloseTo(somaDosItens, within(TOLERANCIA));
    }
}
