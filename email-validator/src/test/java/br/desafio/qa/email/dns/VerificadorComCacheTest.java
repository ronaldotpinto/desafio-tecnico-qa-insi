package br.desafio.qa.email.dns;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

@DisplayName("Cache de consultas DNS")
class VerificadorComCacheTest {

    private final List<String> consultas = new ArrayList<>();

    @Test
    @DisplayName("Consulta cada domínio uma vez, sem diferenciar maiúsculas")
    void deveConsultarCadaDominioUmaVez() {
        VerificadorComCache cache = new VerificadorComCache(registrando(ConsultaDns.recebeEmail()));

        cache.verificar("exemplo.com");
        cache.verificar("Exemplo.COM");
        ConsultaDns terceira = cache.verificar("exemplo.com");

        assertThat(consultas).containsExactly("exemplo.com");
        assertThat(terceira.situacao()).isEqualTo(SituacaoDoDominio.RECEBE_EMAIL);
    }

    @Test
    @DisplayName("Não guarda falha de consulta: a próxima ocorrência tenta de novo")
    void naoDeveGuardarFalha() {
        VerificadorComCache cache = new VerificadorComCache(registrando(ConsultaDns.naoVerificado("timeout")));

        cache.verificar("exemplo.com");
        cache.verificar("exemplo.com");

        assertThat(consultas).hasSize(2);
    }

    private VerificadorDeDominio registrando(ConsultaDns resposta) {
        return dominio -> {
            consultas.add(dominio);
            return resposta;
        };
    }
}
