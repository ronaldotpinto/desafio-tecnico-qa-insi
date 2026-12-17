package br.desafio.qa.api.steps;

import br.desafio.qa.api.model.ItemNovoCarrinho;
import br.desafio.qa.api.model.NovoProduto;
import io.restassured.response.Response;

import java.util.ArrayList;
import java.util.List;

/**
 * Estado de um cenário, compartilhado entre as classes de steps por injeção no
 * construtor (PicoContainer). Cada cenário recebe uma instância nova, então nada
 * passa de um cenário para outro: cada um monta o próprio estado nos passos "Dado".
 */
public class ContextoDoCenario {

    /** Produto enviado no cadastro e a resposta da API. */
    public record Cadastro(NovoProduto enviado, Response resposta) {
    }

    private final List<Cadastro> cadastros = new ArrayList<>();
    private Response ultimaResposta;
    private Integer totalDoCatalogo;
    private Integer idDoCarrinhoCriado;
    private List<ItemNovoCarrinho> itensPedidos;

    void registrarCadastro(NovoProduto enviado, Response resposta) {
        cadastros.add(new Cadastro(enviado, resposta));
        ultimaResposta = resposta;
    }

    List<Cadastro> cadastros() {
        if (cadastros.isEmpty()) {
            throw new IllegalStateException("Nenhum produto foi cadastrado neste cenário");
        }
        return cadastros;
    }

    Response ultimaResposta() {
        if (ultimaResposta == null) {
            throw new IllegalStateException("Nenhuma requisição foi feita neste cenário");
        }
        return ultimaResposta;
    }

    void registrarResposta(Response resposta) {
        ultimaResposta = resposta;
    }

    boolean temResposta() {
        return ultimaResposta != null;
    }

    int totalDoCatalogo() {
        if (totalDoCatalogo == null) {
            throw new IllegalStateException("O total do catálogo não foi consultado neste cenário");
        }
        return totalDoCatalogo;
    }

    void registrarTotalDoCatalogo(int total) {
        totalDoCatalogo = total;
    }

    int idDoCarrinhoCriado() {
        if (idDoCarrinhoCriado == null) {
            throw new IllegalStateException("Nenhum carrinho foi criado neste cenário");
        }
        return idDoCarrinhoCriado;
    }

    void registrarCarrinhoCriado(int id) {
        idDoCarrinhoCriado = id;
    }

    List<ItemNovoCarrinho> itensPedidos() {
        if (itensPedidos == null) {
            throw new IllegalStateException("Nenhum carrinho foi pedido neste cenário");
        }
        return itensPedidos;
    }

    void registrarItensPedidos(List<ItemNovoCarrinho> itens) {
        itensPedidos = List.copyOf(itens);
    }
}
