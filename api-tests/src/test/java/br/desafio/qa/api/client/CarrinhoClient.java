package br.desafio.qa.api.client;

import br.desafio.qa.api.model.NovoCarrinho;
import io.restassured.response.Response;

/** Client do recurso /carts. */
public class CarrinhoClient extends BaseClient {

    public Response criar(NovoCarrinho carrinho) {
        return requisicao().body(carrinho).when().post("/carts/add");
    }

    public Response consultar(int id) {
        return requisicao().pathParam("id", id).when().get("/carts/{id}");
    }

    public Response remover(int id) {
        return requisicao().pathParam("id", id).when().delete("/carts/{id}");
    }
}
