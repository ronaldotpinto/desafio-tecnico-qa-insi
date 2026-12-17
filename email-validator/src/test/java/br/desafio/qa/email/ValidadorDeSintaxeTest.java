package br.desafio.qa.email;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

import static org.assertj.core.api.Assertions.assertThat;

@DisplayName("Sintaxe de e-mail")
class ValidadorDeSintaxeTest {

    private final ValidadorDeSintaxe validador = new ValidadorDeSintaxe();

    @ParameterizedTest(name = "{0}")
    @DisplayName("Aceita endereços bem formados")
    @ValueSource(strings = {
            "teste@exemplo.com",
            "nome.sobrenome@gmail.com",
            "usuario+filtro@gmail.com",
            "Maiusculas@Exemplo.COM",
            "a@b.co",
            "o'neil@exemplo.com",
            "x_y-z@sub.dominio.com.br",
            "123@456.org"
    })
    void deveAceitar(String email) {
        assertThat(validador.problema(email)).isEmpty();
    }

    @ParameterizedTest(name = "{0} -> {1}")
    @DisplayName("Recusa endereços mal formados e diz o motivo")
    @CsvSource(delimiter = '|', textBlock = """
            invalido-email.com         | falta o @
            a@b@exemplo.com            | mais de um @
            @exemplo.com               | parte local vazia
            usuario@                   | domínio vazio
            .ponto@exemplo.com         | ponto no início, no fim ou repetido na parte local
            ponto.@exemplo.com         | ponto no início, no fim ou repetido na parte local
            pon..to@exemplo.com        | ponto no início, no fim ou repetido na parte local
            usuario@.exemplo.com       | ponto no início, no fim ou repetido no domínio
            usuario@exemplo..com       | ponto no início, no fim ou repetido no domínio
            usuario@exemplo.com.       | ponto no início, no fim ou repetido no domínio
            usuario@localhost          | domínio sem TLD
            usuario@-exemplo.com       | parte do domínio inválida: -exemplo
            usuario@exemplo-.com       | parte do domínio inválida: exemplo-
            usuario@exem_plo.com       | parte do domínio inválida: exem_plo
            usuario@exemplo.c          | TLD inválido: c
            usuario@exemplo.123        | TLD inválido: 123
            com espaco@exemplo.com     | caractere não permitido na parte local
            acentuação@exemplo.com     | caractere não permitido na parte local
            usuario@exemplo.com,br     | parte do domínio inválida: com,br
            """)
    void deveRecusar(String email, String motivo) {
        assertThat(validador.problema(email)).contains(motivo);
    }

    @Test
    @DisplayName("Parte local aceita até 64 caracteres")
    void deveRespeitarLimiteDaParteLocal() {
        assertThat(validador.problema("a".repeat(64) + "@exemplo.com")).isEmpty();
        assertThat(validador.problema("a".repeat(65) + "@exemplo.com"))
                .contains("parte local com mais de 64 caracteres");
    }

    @Test
    @DisplayName("Cada parte do domínio aceita até 63 caracteres")
    void deveRespeitarLimiteDoRotulo() {
        String rotulo63 = "d".repeat(63);
        String rotulo64 = "d".repeat(64);

        assertThat(validador.problema("a@" + rotulo63 + ".com")).isEmpty();
        assertThat(validador.problema("a@" + rotulo64 + ".com"))
                .contains("parte do domínio inválida: " + rotulo64);
    }

    @Test
    @DisplayName("O endereço inteiro aceita até 254 caracteres")
    void deveRespeitarLimiteDoEndereco() {
        String dominio = String.join(".", "a".repeat(60), "b".repeat(60), "c".repeat(60), "dddddd");
        String endereco254 = "x".repeat(64) + "@" + dominio;

        assertThat(endereco254).hasSize(254);
        assertThat(validador.problema(endereco254)).isEmpty();
        assertThat(validador.problema("x" + endereco254))
                .contains("endereço com mais de 254 caracteres");
    }

    @Test
    @DisplayName("Extrai o domínio depois do @")
    void deveExtrairODominio() {
        assertThat(ValidadorDeSintaxe.dominio("nome@Sub.Exemplo.com")).isEqualTo("Sub.Exemplo.com");
    }
}
