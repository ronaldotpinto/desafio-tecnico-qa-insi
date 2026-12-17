package br.desafio.qa.email;

import br.desafio.qa.email.dns.VerificadorComCache;
import br.desafio.qa.email.dns.VerificadorDeDominio;
import br.desafio.qa.email.dns.VerificadorDnsJndi;

import java.io.IOException;
import java.io.PrintStream;
import java.nio.charset.CharacterCodingException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.InvalidPathException;
import java.nio.file.NoSuchFileException;
import java.nio.file.Path;
import java.time.Duration;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.Function;
import java.util.function.Predicate;
import java.util.stream.Collectors;

/**
 * Lê um arquivo com um e-mail por linha, classifica cada um e grava o CSV.
 *
 * Uso: java -jar email-validator.jar [--sem-dns | --dns servidor] [--saida arquivo.csv] arquivo-de-entrada
 */
public final class Aplicacao {

    static final int SUCESSO = 0;
    static final int ERRO_DE_ARQUIVO = 1;
    static final int ERRO_DE_USO = 2;

    static final String USO = """
            Uso: java -jar email-validator.jar [--sem-dns | --dns servidor] [--saida arquivo.csv] arquivo-de-entrada

              arquivo-de-entrada  um e-mail por linha, em UTF-8 (linhas em branco são ignoradas)
              --saida             caminho do CSV (padrão: validacao_emails.csv na pasta atual)
              --dns               servidor DNS a consultar, ex.: 1.1.1.1 (padrão: o do sistema)
              --sem-dns           valida só a sintaxe, sem consultar o domínio""";

    private static final String SAIDA_PADRAO = "validacao_emails.csv";

    // O DNS do roteador local levou cerca de 3 s para responder "domínio não
    // existe" (medido em 16/12/2026); com 2 s a resposta se perdia e o domínio
    // saía como "Não verificado". Pior caso com o servidor mudo: 5 s + 10 s.
    private static final Duration ESPERA_INICIAL_DO_DNS = Duration.ofSeconds(5);
    private static final int TENTATIVAS_DO_DNS = 2;

    private final PrintStream saida;
    private final PrintStream erros;

    Aplicacao(PrintStream saida, PrintStream erros) {
        this.saida = saida;
        this.erros = erros;
    }

    public static void main(String[] args) {
        int codigo = new Aplicacao(System.out, System.err).executar(args, servidor -> new VerificadorComCache(
                new VerificadorDnsJndi(ESPERA_INICIAL_DO_DNS, TENTATIVAS_DO_DNS, servidor.orElse(null))));
        // Só sai com System.exit em caso de erro: no "mvn exec:java" o programa
        // roda dentro da JVM do Maven, e um exit no sucesso encerraria o Maven.
        if (codigo != SUCESSO) {
            System.exit(codigo);
        }
    }

    /**
     * @param criarVerificador recebe o servidor DNS escolhido (vazio para o do sistema);
     *                         os testes passam um verificador falso
     */
    int executar(String[] args, Function<Optional<String>, VerificadorDeDominio> criarVerificador) {
        Opcoes opcoes;
        try {
            opcoes = Opcoes.ler(args);
        } catch (IllegalArgumentException e) {
            erros.println(e.getMessage());
            erros.println(USO);
            return ERRO_DE_USO;
        }
        if (opcoes.ajuda()) {
            saida.println(USO);
            return SUCESSO;
        }

        List<String> emails;
        try {
            emails = lerEmails(opcoes.entrada());
        } catch (NoSuchFileException e) {
            erros.println("Arquivo não encontrado: " + opcoes.entrada().toAbsolutePath());
            return ERRO_DE_ARQUIVO;
        } catch (CharacterCodingException e) {
            erros.println("O arquivo de entrada não está em UTF-8: " + opcoes.entrada().toAbsolutePath());
            return ERRO_DE_ARQUIVO;
        } catch (IOException e) {
            erros.println("Não foi possível ler " + opcoes.entrada().toAbsolutePath() + ": " + e.getMessage());
            return ERRO_DE_ARQUIVO;
        }

        ClassificadorDeEmail classificador = opcoes.semDns()
                ? ClassificadorDeEmail.semDns()
                : ClassificadorDeEmail.comDns(criarVerificador.apply(opcoes.servidorDns()));
        List<Resultado> resultados = emails.stream().map(classificador::classificar).toList();

        try {
            new EscritorCsv().gravar(opcoes.saida(), resultados);
        } catch (IOException e) {
            erros.println("Não foi possível gravar " + opcoes.saida().toAbsolutePath() + ": " + e.getMessage());
            return ERRO_DE_ARQUIVO;
        }

        Map<Status, Long> contagem = resultados.stream()
                .collect(Collectors.groupingBy(Resultado::status, Collectors.counting()));
        saida.printf("E-mails verificados: %d | Válidos: %d | Inválidos: %d | Não verificados: %d%n",
                resultados.size(),
                contagem.getOrDefault(Status.VALIDO, 0L),
                contagem.getOrDefault(Status.INVALIDO, 0L),
                contagem.getOrDefault(Status.NAO_VERIFICADO, 0L));
        if (opcoes.semDns()) {
            saida.println("DNS não consultado (--sem-dns): só a sintaxe foi validada.");
        }
        saida.println("CSV gravado em " + opcoes.saida().toAbsolutePath());
        return SUCESSO;
    }

    /** Uma linha por e-mail; ignora linhas em branco e a marca BOM que alguns editores gravam no início. */
    private static List<String> lerEmails(Path entrada) throws IOException {
        List<String> linhas = Files.readAllLines(entrada, StandardCharsets.UTF_8);
        if (!linhas.isEmpty() && linhas.getFirst().startsWith("﻿")) {
            linhas.set(0, linhas.getFirst().substring(1));
        }
        return linhas.stream().map(String::trim).filter(Predicate.not(String::isEmpty)).toList();
    }

    record Opcoes(Path entrada, Path saida, boolean semDns, Optional<String> servidorDns, boolean ajuda) {

        static Opcoes ler(String[] args) {
            Path entrada = null;
            Path saida = Path.of(SAIDA_PADRAO);
            boolean semDns = false;
            String servidorDns = null;
            for (int i = 0; i < args.length; i++) {
                switch (args[i]) {
                    case "--ajuda", "-h", "--help" -> {
                        return new Opcoes(null, saida, false, Optional.empty(), true);
                    }
                    case "--sem-dns" -> semDns = true;
                    case "--saida" -> saida = caminho(valorDe(args, ++i, "--saida"));
                    case "--dns" -> servidorDns = valorDe(args, ++i, "--dns");
                    default -> {
                        if (args[i].startsWith("--")) {
                            throw new IllegalArgumentException("Opção desconhecida: " + args[i]);
                        }
                        if (entrada != null) {
                            throw new IllegalArgumentException("Informe um único arquivo de entrada.");
                        }
                        entrada = caminho(args[i]);
                    }
                }
            }
            if (entrada == null) {
                throw new IllegalArgumentException("Informe o arquivo de entrada.");
            }
            if (semDns && servidorDns != null) {
                throw new IllegalArgumentException("Use --sem-dns ou --dns, não os dois.");
            }
            return new Opcoes(entrada, saida, semDns, Optional.ofNullable(servidorDns), false);
        }

        private static String valorDe(String[] args, int posicao, String opcao) {
            if (posicao >= args.length || args[posicao].isBlank() || args[posicao].startsWith("--")) {
                throw new IllegalArgumentException("Faltou o valor depois de " + opcao + ".");
            }
            return args[posicao];
        }

        private static Path caminho(String texto) {
            try {
                return Path.of(texto);
            } catch (InvalidPathException e) {
                throw new IllegalArgumentException("Caminho inválido: " + texto);
            }
        }
    }
}
