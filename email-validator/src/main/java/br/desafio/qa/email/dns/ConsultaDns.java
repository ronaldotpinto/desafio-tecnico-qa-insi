package br.desafio.qa.email.dns;

/** Resultado da consulta de um domínio. O detalhe só é preenchido quando a consulta falha. */
public record ConsultaDns(SituacaoDoDominio situacao, String detalhe) {

    public static ConsultaDns recebeEmail() {
        return new ConsultaDns(SituacaoDoDominio.RECEBE_EMAIL, "");
    }

    public static ConsultaDns inexistente() {
        return new ConsultaDns(SituacaoDoDominio.INEXISTENTE, "");
    }

    public static ConsultaDns semRegistroDeEmail() {
        return new ConsultaDns(SituacaoDoDominio.SEM_REGISTRO_DE_EMAIL, "");
    }

    public static ConsultaDns naoRecebeEmail() {
        return new ConsultaDns(SituacaoDoDominio.NAO_RECEBE_EMAIL, "");
    }

    public static ConsultaDns naoVerificado(String detalhe) {
        return new ConsultaDns(SituacaoDoDominio.NAO_VERIFICADO, detalhe);
    }
}
