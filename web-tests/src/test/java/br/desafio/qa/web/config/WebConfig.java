package br.desafio.qa.web.config;

import java.time.Duration;

/**
 * Configuração externalizada dos testes web.
 *
 * -Dweb.baseUrl troca a URL da aplicação, -Dweb.timeout muda o tempo máximo das
 * esperas explícitas (em segundos) e -Dheadless=true roda o Chrome sem janela.
 * Quando a variável de ambiente CI vale "true", como no GitHub Actions, o modo
 * headless já vem ligado.
 */
public final class WebConfig {

    private static final String URL_PADRAO = "https://www.saucedemo.com";
    private static final long TIMEOUT_PADRAO_SEGUNDOS = 10;

    private WebConfig() {
    }

    public static String baseUrl() {
        String url = System.getProperty("web.baseUrl", URL_PADRAO);
        return url.endsWith("/") ? url.substring(0, url.length() - 1) : url;
    }

    public static boolean headless() {
        String padrao = System.getenv().getOrDefault("CI", "false");
        return Boolean.parseBoolean(System.getProperty("headless", padrao));
    }

    public static Duration tempoMaximoDeEspera() {
        return Duration.ofSeconds(Long.getLong("web.timeout", TIMEOUT_PADRAO_SEGUNDOS));
    }
}
