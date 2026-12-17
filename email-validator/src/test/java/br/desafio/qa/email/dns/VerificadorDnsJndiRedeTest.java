package br.desafio.qa.email.dns;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.time.Duration;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Consulta o DNS de verdade, então depende de rede e dos registros publicados
 * pelos domínios (conferidos em 16/12/2026). Fica fora da execução padrão; para
 * rodar: mvn -pl email-validator test -Dgroups=rede -DexcludedGroups=nenhum
 */
@Tag("rede")
@DisplayName("DNS real (JNDI)")
class VerificadorDnsJndiRedeTest {

    private static final Duration ESPERA = Duration.ofSeconds(5);

    @ParameterizedTest(name = "DNS do sistema: {0} -> {1}")
    @CsvSource({
            "gmail.com,                    RECEBE_EMAIL",
            "exemplo.com,                  RECEBE_EMAIL",
            "example.com,                  NAO_RECEBE_EMAIL",
            "dominio.inexistente12345.com, INEXISTENTE"
    })
    void deveClassificarPeloDnsDoSistema(String dominio, SituacaoDoDominio esperada) {
        VerificadorDnsJndi dns = new VerificadorDnsJndi(ESPERA, 2, null);

        assertThat(dns.verificar(dominio).situacao()).isEqualTo(esperada);
    }

    @ParameterizedTest(name = "1.1.1.1: {0} -> {1}")
    @CsvSource({
            "gmail.com,                    RECEBE_EMAIL",
            "dominio.inexistente12345.com, INEXISTENTE"
    })
    void deveClassificarPeloServidorInformado(String dominio, SituacaoDoDominio esperada) {
        VerificadorDnsJndi dns = new VerificadorDnsJndi(ESPERA, 2, "1.1.1.1");

        assertThat(dns.verificar(dominio).situacao()).isEqualTo(esperada);
    }

    @Test
    @DisplayName("Servidor que não responde: Não verificado, não Inexistente")
    void deveMarcarComoNaoVerificadoQuandoOServidorNaoResponde() {
        // 192.0.2.1 é da faixa reservada para documentação (RFC 5737): ninguém responde.
        VerificadorDnsJndi dns = new VerificadorDnsJndi(Duration.ofMillis(500), 1, "192.0.2.1");

        ConsultaDns consulta = dns.verificar("gmail.com");

        assertThat(consulta.situacao()).isEqualTo(SituacaoDoDominio.NAO_VERIFICADO);
        assertThat(consulta.detalhe()).isEqualTo("sem resposta do servidor DNS");
    }
}
