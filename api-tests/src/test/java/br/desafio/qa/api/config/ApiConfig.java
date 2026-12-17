package br.desafio.qa.api.config;

/**
 * Configuração externalizada: a URL base pode ser trocada sem mudar código,
 * via -Dapi.baseUrl=... ou variável de ambiente API_BASE_URL.
 */
public final class ApiConfig {

    private static final String URL_PADRAO = "https://dummyjson.com";

    private ApiConfig() {
    }

    public static String baseUrl() {
        String porPropriedade = System.getProperty("api.baseUrl");
        if (porPropriedade != null && !porPropriedade.isBlank()) {
            return porPropriedade;
        }
        String porAmbiente = System.getenv("API_BASE_URL");
        return (porAmbiente != null && !porAmbiente.isBlank()) ? porAmbiente : URL_PADRAO;
    }
}
