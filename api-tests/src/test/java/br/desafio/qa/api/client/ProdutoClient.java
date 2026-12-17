package br.desafio.qa.api.client;

import br.desafio.qa.api.model.NovoProduto;
import io.restassured.response.Response;

/** Client do recurso /products. Os testes descrevem regra; o detalhe HTTP fica aqui. */
public class ProdutoClient extends BaseClient {

    public Response cadastrar(NovoProduto produto) {
        return requisicao().body(produto).when().post("/products/add");
    }

    public Response consultar(int id) {
        return requisicao().pathParam("id", id).when().get("/products/{id}");
    }

    /** Quantidade de produtos que a API declara ter (campo "total" da listagem). */
    public int totalCadastrado() {
        return requisicao()
                .queryParam("limit", 1)
                .queryParam("select", "id")
                .when().get("/products")
                .then().statusCode(200)
                .extract().jsonPath().getInt("total");
    }
}
