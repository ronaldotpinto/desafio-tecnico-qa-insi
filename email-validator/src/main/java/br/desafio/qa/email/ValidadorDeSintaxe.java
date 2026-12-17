package br.desafio.qa.email;

import java.util.Optional;
import java.util.regex.Pattern;

/**
 * Validação de sintaxe pragmática, não a RFC 5322 completa.
 *
 * Aceita o formato usado na prática: parte local com letras, dígitos, pontos e
 * os símbolos permitidos pela RFC 5322 (sem aspas nem comentários) e domínio em
 * ASCII com TLD alfabético. Ficam de fora, de propósito, parte local entre aspas,
 * domínio como IP literal e domínios internacionalizados (IDN). Os limites de
 * tamanho seguem a RFC 5321.
 */
public final class ValidadorDeSintaxe {

    private static final int MAX_ENDERECO = 254;
    private static final int MAX_PARTE_LOCAL = 64;
    private static final int MAX_DOMINIO = 253;
    private static final int MAX_ROTULO = 63;

    private static final Pattern CARACTERES_DA_PARTE_LOCAL =
            Pattern.compile("[A-Za-z0-9!#$%&'*+/=?^_`{|}~.-]+");
    private static final Pattern ROTULO_DO_DOMINIO =
            Pattern.compile("[A-Za-z0-9](?:[A-Za-z0-9-]*[A-Za-z0-9])?");
    private static final Pattern TLD = Pattern.compile("[A-Za-z]{2,}");

    /** Devolve o primeiro problema encontrado ou vazio, se a sintaxe for válida. */
    public Optional<String> problema(String email) {
        if (email.isEmpty()) {
            return Optional.of("endereço vazio");
        }
        if (email.length() > MAX_ENDERECO) {
            return Optional.of("endereço com mais de " + MAX_ENDERECO + " caracteres");
        }
        long arrobas = email.chars().filter(c -> c == '@').count();
        if (arrobas == 0) {
            return Optional.of("falta o @");
        }
        if (arrobas > 1) {
            return Optional.of("mais de um @");
        }

        String parteLocal = email.substring(0, email.indexOf('@'));
        String dominio = dominio(email);

        if (parteLocal.isEmpty()) {
            return Optional.of("parte local vazia");
        }
        if (parteLocal.length() > MAX_PARTE_LOCAL) {
            return Optional.of("parte local com mais de " + MAX_PARTE_LOCAL + " caracteres");
        }
        if (!CARACTERES_DA_PARTE_LOCAL.matcher(parteLocal).matches()) {
            return Optional.of("caractere não permitido na parte local");
        }
        if (pontoMalPosicionado(parteLocal)) {
            return Optional.of("ponto no início, no fim ou repetido na parte local");
        }

        if (dominio.isEmpty()) {
            return Optional.of("domínio vazio");
        }
        if (dominio.length() > MAX_DOMINIO) {
            return Optional.of("domínio com mais de " + MAX_DOMINIO + " caracteres");
        }
        if (pontoMalPosicionado(dominio)) {
            return Optional.of("ponto no início, no fim ou repetido no domínio");
        }
        String[] rotulos = dominio.split("\\.");
        if (rotulos.length < 2) {
            return Optional.of("domínio sem TLD");
        }
        for (String rotulo : rotulos) {
            if (rotulo.length() > MAX_ROTULO || !ROTULO_DO_DOMINIO.matcher(rotulo).matches()) {
                return Optional.of("parte do domínio inválida: " + rotulo);
            }
        }
        String tld = rotulos[rotulos.length - 1];
        if (!TLD.matcher(tld).matches()) {
            return Optional.of("TLD inválido: " + tld);
        }
        return Optional.empty();
    }

    /** Domínio de um endereço que já passou pela checagem do @. */
    public static String dominio(String email) {
        return email.substring(email.indexOf('@') + 1);
    }

    private static boolean pontoMalPosicionado(String texto) {
        return texto.startsWith(".") || texto.endsWith(".") || texto.contains("..");
    }
}
