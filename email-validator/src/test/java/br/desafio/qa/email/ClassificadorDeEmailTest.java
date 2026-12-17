package br.desafio.qa.email;

import br.desafio.qa.email.dns.ConsultaDns;
import br.desafio.qa.email.dns.VerificadorDeDominio;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

/** O DNS é substituído por respostas fixas: cada teste controla o que o domínio "responde". */
@DisplayName("Classificação de e-mail")
class ClassificadorDeEmailTest {

    @Test
    @DisplayName("Sintaxe válida e domínio que recebe e-mail: Válido, sem motivo")
    void deveClassificarComoValido() {
        Resultado resultado = comDnsRespondendo(ConsultaDns.recebeEmail()).classificar("teste@exemplo.com");

        assertThat(resultado).isEqualTo(new Resultado("teste@exemplo.com", Status.VALIDO, ""));
    }

    @Test
    @DisplayName("Domínio inexistente: Inválido, Domínio não encontrado")
    void deveClassificarDominioInexistente() {
        Resultado resultado = comDnsRespondendo(ConsultaDns.inexistente())
                .classificar("usuario@dominio.inexistente12345.com");

        assertThat(resultado.status()).isEqualTo(Status.INVALIDO);
        assertThat(resultado.motivo()).isEqualTo("Domínio não encontrado");
    }

    @Test
    @DisplayName("Domínio sem MX, A ou AAAA: Inválido")
    void deveClassificarDominioSemRegistro() {
        Resultado resultado = comDnsRespondendo(ConsultaDns.semRegistroDeEmail()).classificar("a@exemplo.com");

        assertThat(resultado.status()).isEqualTo(Status.INVALIDO);
        assertThat(resultado.motivo()).isEqualTo("Domínio sem registro MX, A ou AAAA");
    }

    @Test
    @DisplayName("Domínio com MX nulo: Inválido")
    void deveClassificarMxNulo() {
        Resultado resultado = comDnsRespondendo(ConsultaDns.naoRecebeEmail()).classificar("contato@example.com");

        assertThat(resultado.status()).isEqualTo(Status.INVALIDO);
        assertThat(resultado.motivo()).isEqualTo("Domínio não aceita e-mails (MX nulo)");
    }

    @Test
    @DisplayName("Falha na consulta DNS: Não verificado, nunca Inválido")
    void naoDeveInvalidarQuandoODnsFalha() {
        Resultado resultado = comDnsRespondendo(ConsultaDns.naoVerificado("sem resposta do servidor DNS"))
                .classificar("teste@exemplo.com");

        assertThat(resultado.status()).isEqualTo(Status.NAO_VERIFICADO);
        assertThat(resultado.motivo()).isEqualTo("Falha na consulta DNS: sem resposta do servidor DNS");
    }

    @Test
    @DisplayName("Sintaxe inválida não chega a consultar o DNS")
    void naoDeveConsultarDnsComSintaxeInvalida() {
        List<String> consultados = new ArrayList<>();
        ClassificadorDeEmail classificador = ClassificadorDeEmail.comDns(dominio -> {
            consultados.add(dominio);
            return ConsultaDns.recebeEmail();
        });

        Resultado resultado = classificador.classificar("invalido-email.com");

        assertThat(resultado).isEqualTo(
                new Resultado("invalido-email.com", Status.INVALIDO, "Sintaxe inválida: falta o @"));
        assertThat(consultados).isEmpty();
    }

    @Test
    @DisplayName("Consulta o DNS pelo domínio do endereço")
    void deveConsultarODominioDoEndereco() {
        List<String> consultados = new ArrayList<>();
        ClassificadorDeEmail classificador = ClassificadorDeEmail.comDns(dominio -> {
            consultados.add(dominio);
            return ConsultaDns.recebeEmail();
        });

        classificador.classificar("nome@sub.exemplo.com.br");

        assertThat(consultados).containsExactly("sub.exemplo.com.br");
    }

    @Test
    @DisplayName("Sem DNS: sintaxe válida sai como Válido, avisando que o domínio não foi consultado")
    void deveValidarSoASintaxeSemDns() {
        ClassificadorDeEmail classificador = ClassificadorDeEmail.semDns();

        assertThat(classificador.classificar("usuario@dominio.inexistente12345.com"))
                .isEqualTo(new Resultado("usuario@dominio.inexistente12345.com", Status.VALIDO,
                        "Domínio não consultado"));
        assertThat(classificador.classificar("invalido-email.com").status()).isEqualTo(Status.INVALIDO);
    }

    @Test
    @DisplayName("Espaços nas bordas da linha são descartados")
    void deveDescartarEspacosNasBordas() {
        Resultado resultado = comDnsRespondendo(ConsultaDns.recebeEmail()).classificar("  teste@exemplo.com \t");

        assertThat(resultado.email()).isEqualTo("teste@exemplo.com");
        assertThat(resultado.status()).isEqualTo(Status.VALIDO);
    }

    private static ClassificadorDeEmail comDnsRespondendo(ConsultaDns resposta) {
        VerificadorDeDominio dns = dominio -> resposta;
        return ClassificadorDeEmail.comDns(dns);
    }
}
