package br.desafio.qa.api.client;

import br.desafio.qa.api.config.ApiConfig;
import io.restassured.RestAssured;
import io.restassured.builder.RequestSpecBuilder;
import io.restassured.http.ContentType;
import io.restassured.specification.RequestSpecification;

import static io.restassured.RestAssured.given;

/**
 * Configuração comum a todos os clients: URL base, formato JSON e log
 * completo de requisição e resposta quando uma validação falha.
 */
public abstract class BaseClient {

    private static final RequestSpecification ESPECIFICACAO = new RequestSpecBuilder()
            .setBaseUri(ApiConfig.baseUrl())
            .setContentType(ContentType.JSON)
            .setAccept(ContentType.JSON)
            .build();

    static {
        RestAssured.enableLoggingOfRequestAndResponseIfValidationFails();
    }

    protected RequestSpecification requisicao() {
        return given().spec(ESPECIFICACAO);
    }
}
