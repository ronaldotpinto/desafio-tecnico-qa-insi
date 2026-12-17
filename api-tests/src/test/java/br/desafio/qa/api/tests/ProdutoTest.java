package br.desafio.qa.api.tests;

import br.desafio.qa.api.client.ProdutoClient;
import br.desafio.qa.api.data.ProdutoFactory;
import br.desafio.qa.api.model.NovoProduto;
import br.desafio.qa.api.model.Produto;
import io.restassured.response.Response;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static io.restassured.module.jsv.JsonSchemaValidator.matchesJsonSchemaInClasspath;
import static org.assertj.core.api.Assertions.assertThat;

@DisplayName("Produtos")
class ProdutoTest {

    private final ProdutoClient produtos = new ProdutoClient();

    @Test
    @DisplayName("Cadastrar produto retorna 200/201, um id e os dados enviados")
    void deveCadastrarProduto() {
        NovoProduto novo = ProdutoFactory.notebook();

        Produto criado = produtos.cadastrar(novo)
                .then().statusCode(StatusEsperado.CRIADO)
                .extract().as(Produto.class);

        assertThat(criado.id()).isNotNull().isPositive();
        assertThat(criado.title()).isEqualTo(novo.title());
        assertThat(criado.price()).isEqualByComparingTo(novo.price());
    }

    @Test
    @DisplayName("Consultar produto existente respeita o contrato")
    void deveConsultarProdutoExistente() {
        Produto produto = produtos.consultar(1)
                .then().statusCode(200)
                .body(matchesJsonSchemaInClasspath("schemas/produto.json"))
                .extract().as(Produto.class);

        assertThat(produto.id()).isEqualTo(1);
        assertThat(produto.title()).isNotBlank();
        assertThat(produto.price()).isPositive();
    }

    @Test
    @DisplayName("Consultar produto inexistente retorna 404")
    void deveRetornar404ParaProdutoInexistente() {
        Response resposta = produtos.consultar(999_999);

        assertThat(resposta.statusCode()).isEqualTo(404);
        assertThat(resposta.jsonPath().getString("message")).contains("not found");
    }

    /**
     * Teste de caracterização. A documentação da DummyJSON diz que o cadastro é
     * simulado e não persiste. Pelo código-fonte, o id devolvido é "total atual + 1",
     * então cadastros seguidos recebem o mesmo id e a consulta desse id retorna 404.
     * Se este teste falhar, a API mudou de comportamento e o README precisa ser revisto.
     */
    @Test
    @DisplayName("Produto cadastrado recebe o próximo id, mas não é persistido")
    void produtoCadastradoNaoEPersistido() {
        int totalAntes = produtos.totalCadastrado();

        Produto criado = produtos.cadastrar(ProdutoFactory.mouse())
                .then().statusCode(StatusEsperado.CRIADO)
                .extract().as(Produto.class);

        assertThat(criado.id())
                .as("id simulado = total de produtos + 1")
                .isEqualTo(totalAntes + 1);
        assertThat(produtos.consultar(criado.id()).statusCode())
                .as("o produto simulado não existe na consulta")
                .isEqualTo(404);
    }
}
