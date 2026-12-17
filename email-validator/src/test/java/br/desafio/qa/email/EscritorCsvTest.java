package br.desafio.qa.email;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

@DisplayName("CSV de saída")
class EscritorCsvTest {

    @TempDir
    Path pasta;

    @Test
    @DisplayName("Grava o cabeçalho e as linhas no formato do enunciado")
    void deveGravarNoFormatoDoEnunciado() throws IOException {
        Path csv = pasta.resolve("validacao_emails.csv");

        new EscritorCsv().gravar(csv, List.of(
                new Resultado("teste@exemplo.com", Status.VALIDO, ""),
                new Resultado("invalido-email.com", Status.INVALIDO, "Sintaxe inválida: falta o @"),
                new Resultado("usuario@dominio.inexistente12345.com", Status.INVALIDO, "Domínio não encontrado")));

        assertThat(Files.readString(csv, StandardCharsets.UTF_8)).isEqualTo(
                "email,status,motivo\r\n"
                        + "teste@exemplo.com,Válido,\r\n"
                        + "invalido-email.com,Inválido,Sintaxe inválida: falta o @\r\n"
                        + "usuario@dominio.inexistente12345.com,Inválido,Domínio não encontrado\r\n");
    }

    @Test
    @DisplayName("Sem resultados, grava só o cabeçalho")
    void deveGravarSoOCabecalho() throws IOException {
        Path csv = pasta.resolve("vazio.csv");

        new EscritorCsv().gravar(csv, List.of());

        assertThat(Files.readString(csv, StandardCharsets.UTF_8)).isEqualTo("email,status,motivo\r\n");
    }

    @ParameterizedTest(name = "[{0}] -> [{1}]")
    @DisplayName("Escapa vírgulas, aspas e quebras de linha (RFC 4180)")
    @CsvSource(delimiter = '|', quoteCharacter = '`', textBlock = """
            teste@exemplo.com       | teste@exemplo.com
            "com,virgula"@x.com     | \"""com,virgula""@x.com"
            com,virgula@x.com       | "com,virgula@x.com"
            aspas"no@meio.com       | "aspas""no@meio.com"
            ``                      | ``
            """)
    void deveEscaparCampos(String valor, String esperado) {
        assertThat(EscritorCsv.campo(valor)).isEqualTo(esperado);
    }

    @Test
    @DisplayName("Campo com quebra de linha fica entre aspas")
    void deveEscaparQuebraDeLinha() {
        assertThat(EscritorCsv.campo("linha1\nlinha2")).isEqualTo("\"linha1\nlinha2\"");
    }
}
