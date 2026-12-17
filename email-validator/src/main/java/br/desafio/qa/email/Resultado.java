package br.desafio.qa.email;

/** Uma linha do CSV. O motivo fica vazio quando o e-mail é válido e o domínio foi confirmado. */
public record Resultado(String email, Status status, String motivo) {
}
