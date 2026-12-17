package br.desafio.qa.email.dns;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.Duration;

import static org.assertj.core.api.Assertions.assertThatThrownBy;

@DisplayName("Configuração do DNS (JNDI)")
class VerificadorDnsJndiTest {

    @Test
    @DisplayName("Recusa zero tentativas, que fariam a consulta falhar sem ir à rede")
    void deveRecusarZeroTentativas() {
        assertThatThrownBy(() -> new VerificadorDnsJndi(Duration.ofSeconds(5), 0, null))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("pelo menos 1 tentativa");
    }
}
