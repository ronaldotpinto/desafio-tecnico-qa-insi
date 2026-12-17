package br.desafio.qa.api.steps;

import io.cucumber.java.After;
import io.cucumber.java.Scenario;
import io.cucumber.java.pt.Entao;
import io.restassured.response.Response;

import java.nio.charset.StandardCharsets;

import static org.assertj.core.api.Assertions.assertThat;

/** Passos comuns a produtos e carrinhos, e o gancho que anexa a resposta ao relatório na falha. */
public class RespostaSteps {

    private final ContextoDoCenario contexto;

    public RespostaSteps(ContextoDoCenario contexto) {
        this.contexto = contexto;
    }

    @Entao("a API responde 404 com a mensagem {string}")
    public void aApiResponde404ComAMensagem(String mensagem) {
        exigirNaoEncontrado(contexto.ultimaResposta(), mensagem);
    }

    /** Na falha, a última resposta da API vai para o relatório HTML do Cucumber. */
    @After
    public void anexarUltimaRespostaNaFalha(Scenario cenario) {
        if (cenario.isFailed() && contexto.temResposta()) {
            Response resposta = contexto.ultimaResposta();
            String corpo = "HTTP " + resposta.statusCode() + "\n\n" + resposta.asPrettyString();
            cenario.attach(corpo.getBytes(StandardCharsets.UTF_8), "text/plain", "Última resposta da API");
        }
    }

    static void exigirNaoEncontrado(Response resposta, String mensagem) {
        assertThat(resposta.statusCode()).as("status da consulta").isEqualTo(404);
        assertThat(resposta.jsonPath().getString("message")).isEqualTo(mensagem);
    }
}
