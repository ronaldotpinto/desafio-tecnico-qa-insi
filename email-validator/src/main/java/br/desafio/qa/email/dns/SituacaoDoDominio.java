package br.desafio.qa.email.dns;

public enum SituacaoDoDominio {

    /** Tem MX, ou A/AAAA usado como MX implícito (RFC 5321, seção 5.1). */
    RECEBE_EMAIL,
    /** O DNS respondeu que o nome não existe (NXDOMAIN). */
    INEXISTENTE,
    /** O domínio existe, mas não tem MX, A nem AAAA. */
    SEM_REGISTRO_DE_EMAIL,
    /** Publica MX nulo ("0 ."): declara que não aceita e-mails (RFC 7505). */
    NAO_RECEBE_EMAIL,
    /** A consulta falhou (timeout, servidor indisponível): não há conclusão. */
    NAO_VERIFICADO
}
