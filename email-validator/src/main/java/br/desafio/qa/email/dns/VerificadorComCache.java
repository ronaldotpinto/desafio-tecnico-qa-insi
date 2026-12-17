package br.desafio.qa.email.dns;

import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

/**
 * Evita repetir a consulta do mesmo domínio numa execução (o DNS não diferencia
 * maiúsculas). Falhas de consulta não são guardadas, para que a próxima
 * ocorrência do domínio tente de novo.
 */
public class VerificadorComCache implements VerificadorDeDominio {

    private final VerificadorDeDominio verificador;
    private final Map<String, ConsultaDns> consultas = new HashMap<>();

    public VerificadorComCache(VerificadorDeDominio verificador) {
        this.verificador = verificador;
    }

    @Override
    public ConsultaDns verificar(String dominio) {
        String chave = dominio.toLowerCase(Locale.ROOT);
        ConsultaDns guardada = consultas.get(chave);
        if (guardada != null) {
            return guardada;
        }
        ConsultaDns consulta = verificador.verificar(dominio);
        if (consulta.situacao() != SituacaoDoDominio.NAO_VERIFICADO) {
            consultas.put(chave, consulta);
        }
        return consulta;
    }
}
