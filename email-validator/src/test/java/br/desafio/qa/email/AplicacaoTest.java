package br.desafio.qa.email;

import br.desafio.qa.email.dns.ConsultaDns;
import br.desafio.qa.email.dns.VerificadorDeDominio;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;

/** Do arquivo de entrada ao CSV, com o DNS substituído por respostas fixas. */
@DisplayName("Aplicação de linha de comando")
class AplicacaoTest {

    @TempDir
    Path pasta;

    private final ByteArrayOutputStream saida = new ByteArrayOutputStream();
    private final ByteArrayOutputStream erros = new ByteArrayOutputStream();
    private final List<String> consultasDns = new ArrayList<>();
    private final List<Optional<String>> servidoresPedidos = new ArrayList<>();

    /** Responde como o DNS real respondeu para os domínios do enunciado. */
    private final VerificadorDeDominio dnsFalso = dominio -> {
        consultasDns.add(dominio);
        return dominio.equals("dominio.inexistente12345.com")
                ? ConsultaDns.inexistente()
                : ConsultaDns.recebeEmail();
    };

    @Test
    @DisplayName("Reproduz o exemplo do enunciado")
    void deveReproduzirOExemploDoEnunciado() throws IOException {
        Path entrada = arquivo("teste@exemplo.com", "invalido-email.com", "usuario@dominio.inexistente12345.com");
        Path csv = pasta.resolve("validacao_emails.csv");

        int codigo = executar(entrada.toString(), "--saida", csv.toString());

        assertThat(codigo).isEqualTo(Aplicacao.SUCESSO);
        assertThat(Files.readAllLines(csv, StandardCharsets.UTF_8)).containsExactly(
                "email,status,motivo",
                "teste@exemplo.com,Válido,",
                "invalido-email.com,Inválido,Sintaxe inválida: falta o @",
                "usuario@dominio.inexistente12345.com,Inválido,Domínio não encontrado");
        assertThat(texto(saida)).contains("E-mails verificados: 3 | Válidos: 1 | Inválidos: 2 | Não verificados: 0");
    }

    @Test
    @DisplayName("Ignora linhas em branco e o BOM no início do arquivo")
    void deveIgnorarLinhasEmBrancoEBom() throws IOException {
        Path entrada = pasta.resolve("com-bom.txt");
        Files.writeString(entrada, "﻿teste@exemplo.com\n\n   \nnome@gmail.com\n", StandardCharsets.UTF_8);
        Path csv = pasta.resolve("saida.csv");

        executar(entrada.toString(), "--saida", csv.toString());

        assertThat(Files.readAllLines(csv, StandardCharsets.UTF_8)).containsExactly(
                "email,status,motivo",
                "teste@exemplo.com,Válido,",
                "nome@gmail.com,Válido,");
    }

    @Test
    @DisplayName("Com --sem-dns, não consulta o DNS")
    void naoDeveConsultarDnsComSemDns() throws IOException {
        Path entrada = arquivo("usuario@dominio.inexistente12345.com");
        Path csv = pasta.resolve("saida.csv");

        executar("--sem-dns", entrada.toString(), "--saida", csv.toString());

        assertThat(consultasDns).isEmpty();
        assertThat(servidoresPedidos).isEmpty();
        assertThat(Files.readAllLines(csv, StandardCharsets.UTF_8))
                .contains("usuario@dominio.inexistente12345.com,Válido,Domínio não consultado");
        assertThat(texto(saida)).contains("DNS não consultado (--sem-dns)");
    }

    @Test
    @DisplayName("Sem --dns, usa o DNS do sistema; com --dns, repassa o servidor")
    void deveRepassarOServidorDns() throws IOException {
        Path entrada = arquivo("teste@exemplo.com");
        String csv = pasta.resolve("saida.csv").toString();

        executar(entrada.toString(), "--saida", csv);
        executar("--dns", "1.1.1.1", entrada.toString(), "--saida", csv);

        assertThat(servidoresPedidos).containsExactly(Optional.empty(), Optional.of("1.1.1.1"));
    }

    @Test
    @DisplayName("--sem-dns e --dns juntos são recusados")
    void deveRecusarSemDnsComDns() throws IOException {
        int codigo = executar("--sem-dns", "--dns", "1.1.1.1", arquivo("a@b.com").toString());

        assertThat(codigo).isEqualTo(Aplicacao.ERRO_DE_USO);
        assertThat(texto(erros)).contains("Use --sem-dns ou --dns, não os dois.");
    }

    @Test
    @DisplayName("Opção sem valor é recusada")
    void deveRecusarOpcaoSemValor() throws IOException {
        int codigo = executar(arquivo("a@b.com").toString(), "--saida");

        assertThat(codigo).isEqualTo(Aplicacao.ERRO_DE_USO);
        assertThat(texto(erros)).contains("Faltou o valor depois de --saida.");
    }

    @Test
    @DisplayName("Caminho inválido é recusado com mensagem clara")
    void deveRecusarCaminhoInvalido() {
        int codigo = executar("emails\0.txt");

        assertThat(codigo).isEqualTo(Aplicacao.ERRO_DE_USO);
        assertThat(texto(erros)).contains("Caminho inválido:");
    }

    @Test
    @DisplayName("Sem arquivo de entrada, mostra o uso e sai com código 2")
    void deveMostrarOUsoSemEntrada() {
        int codigo = executar();

        assertThat(codigo).isEqualTo(Aplicacao.ERRO_DE_USO);
        assertThat(texto(erros)).contains("Informe o arquivo de entrada.", "Uso:");
    }

    @Test
    @DisplayName("Opção desconhecida é recusada")
    void deveRecusarOpcaoDesconhecida() throws IOException {
        int codigo = executar("--rapido", arquivo("a@b.com").toString());

        assertThat(codigo).isEqualTo(Aplicacao.ERRO_DE_USO);
        assertThat(texto(erros)).contains("Opção desconhecida: --rapido");
    }

    @Test
    @DisplayName("Arquivo inexistente sai com código 1 e mensagem clara")
    void deveAvisarArquivoInexistente() {
        int codigo = executar(pasta.resolve("nao-existe.txt").toString());

        assertThat(codigo).isEqualTo(Aplicacao.ERRO_DE_ARQUIVO);
        assertThat(texto(erros)).contains("Arquivo não encontrado");
    }

    @Test
    @DisplayName("Arquivo fora de UTF-8 sai com código 1 e mensagem clara")
    void deveAvisarArquivoForaDeUtf8() throws IOException {
        Path entrada = pasta.resolve("latin1.txt");
        Files.write(entrada, "joão@exemplo.com".getBytes(StandardCharsets.ISO_8859_1));

        int codigo = executar(entrada.toString(), "--saida", pasta.resolve("saida.csv").toString());

        assertThat(codigo).isEqualTo(Aplicacao.ERRO_DE_ARQUIVO);
        assertThat(texto(erros)).contains("não está em UTF-8");
    }

    private int executar(String... args) {
        return new Aplicacao(utf8(saida), utf8(erros)).executar(args, servidor -> {
            servidoresPedidos.add(servidor);
            return dnsFalso;
        });
    }

    private Path arquivo(String... linhas) throws IOException {
        Path entrada = pasta.resolve("emails.txt");
        Files.write(entrada, List.of(linhas), StandardCharsets.UTF_8);
        return entrada;
    }

    private static PrintStream utf8(ByteArrayOutputStream destino) {
        return new PrintStream(destino, true, StandardCharsets.UTF_8);
    }

    private static String texto(ByteArrayOutputStream origem) {
        return origem.toString(StandardCharsets.UTF_8);
    }
}
