package br.desafio.qa.api.tests;

import br.desafio.qa.api.client.CarrinhoClient;
import br.desafio.qa.api.client.ProdutoClient;
import br.desafio.qa.api.data.ProdutoFactory;
import br.desafio.qa.api.model.Carrinho;
import br.desafio.qa.api.model.ItemNovoCarrinho;
import br.desafio.qa.api.model.NovoCarrinho;
import br.desafio.qa.api.model.Produto;
import io.restassured.response.Response;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.MethodOrderer;
import org.junit.jupiter.api.Order;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInstance;
import org.junit.jupiter.api.TestMethodOrder;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assumptions.assumeTrue;

/**
 * Fluxo pedido no enunciado, na ordem: cadastrar dois produtos, criar o carrinho
 * com os ids retornados e consultar o carrinho.
 *
 * Os passos dependem uns dos outros, por isso a ordem é fixa e o estado fica na
 * instância da classe. Se um passo falhar, os seguintes são ignorados (assumeTrue)
 * em vez de falharem com erro enganoso.
 *
 * Limitação conhecida da API (ver README): produtos e carrinhos criados não são
 * persistidos. Por isso o carrinho criado com produtos simulados volta sem itens,
 * e a consulta do carrinho criado retorna 404. A validação de correspondência dos
 * itens é feita com produtos existentes em {@link CarrinhoTest}.
 */
@DisplayName("Fluxo: produtos, carrinho e consulta")
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
class CarrinhoFluxoTest {

    private static final int USUARIO = 1;

    private final ProdutoClient produtos = new ProdutoClient();
    private final CarrinhoClient carrinhos = new CarrinhoClient();

    private Integer idProdutoA;
    private Integer idProdutoB;
    private Integer idCarrinho;

    @Test
    @Order(1)
    @DisplayName("1. Cadastrar dois novos produtos")
    void cadastrarDoisProdutos() {
        Produto a = produtos.cadastrar(ProdutoFactory.notebook())
                .then().statusCode(StatusEsperado.CRIADO)
                .extract().as(Produto.class);
        Produto b = produtos.cadastrar(ProdutoFactory.mouse())
                .then().statusCode(StatusEsperado.CRIADO)
                .extract().as(Produto.class);

        assertThat(a.id()).isNotNull();
        assertThat(b.id()).isNotNull();
        // Não se valida que os ids são diferentes: a API simula o cadastro e
        // devolve "total + 1" nos dois (ver ProdutoTest.produtoCadastradoNaoEPersistido).

        idProdutoA = a.id();
        idProdutoB = b.id();
    }

    @Test
    @Order(2)
    @DisplayName("2. Criar carrinho com os produtos cadastrados")
    void criarCarrinho() {
        assumeTrue(idProdutoA != null && idProdutoB != null, "passo 1 não concluído");

        NovoCarrinho novo = new NovoCarrinho(USUARIO, List.of(
                new ItemNovoCarrinho(idProdutoA, 1),
                new ItemNovoCarrinho(idProdutoB, 2)));

        Carrinho carrinho = carrinhos.criar(novo)
                .then().statusCode(StatusEsperado.CRIADO)
                .extract().as(Carrinho.class);

        assertThat(carrinho.id()).isNotNull().isPositive();
        assertThat(carrinho.userId()).isEqualTo(USUARIO);
        assertThat(carrinho.products())
                .as("a API ignora ids de produtos que não existem na base dela")
                .isEmpty();

        idCarrinho = carrinho.id();
    }

    @Test
    @Order(3)
    @DisplayName("3. Consultar o carrinho criado")
    void consultarCarrinhoCriado() {
        assumeTrue(idCarrinho != null, "passo 2 não concluído");

        Response resposta = carrinhos.consultar(idCarrinho);

        assertThat(resposta.statusCode())
                .as("o carrinho criado é simulado e não pode ser consultado")
                .isEqualTo(404);
        assertThat(resposta.jsonPath().getString("message")).contains("not found");
    }
}
