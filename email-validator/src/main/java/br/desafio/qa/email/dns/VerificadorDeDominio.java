package br.desafio.qa.email.dns;

/**
 * Consulta se um domínio pode receber e-mails. É uma interface para que os
 * testes usem respostas controladas, sem depender de rede.
 */
@FunctionalInterface
public interface VerificadorDeDominio {

    ConsultaDns verificar(String dominio);
}
