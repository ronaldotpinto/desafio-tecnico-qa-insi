package br.desafio.qa.email;

import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

/**
 * Grava o CSV em UTF-8 seguindo a RFC 4180: vírgula como separador, CRLF no fim
 * de cada linha e aspas em volta do campo que tiver vírgula, aspas ou quebra de
 * linha (aspas internas são duplicadas).
 */
public final class EscritorCsv {

    static final String CABECALHO = "email,status,motivo";
    private static final String FIM_DE_LINHA = "\r\n";

    public void gravar(Path destino, List<Resultado> resultados) throws IOException {
        try (BufferedWriter saida = Files.newBufferedWriter(destino, StandardCharsets.UTF_8)) {
            saida.write(CABECALHO + FIM_DE_LINHA);
            for (Resultado resultado : resultados) {
                saida.write(campo(resultado.email()) + ","
                        + campo(resultado.status().rotulo()) + ","
                        + campo(resultado.motivo()) + FIM_DE_LINHA);
            }
        }
    }

    static String campo(String valor) {
        boolean precisaDeAspas = valor.contains(",") || valor.contains("\"")
                || valor.contains("\n") || valor.contains("\r");
        return precisaDeAspas ? "\"" + valor.replace("\"", "\"\"") + "\"" : valor;
    }
}
