package br.desafio.qa.email;

import br.desafio.qa.email.dns.ConsultaDns;
import br.desafio.qa.email.dns.VerificadorDeDominio;

import java.util.Optional;

/**
 * Junta a sintaxe e a consulta do domínio numa linha do CSV. O DNS só é
 * consultado quando a sintaxe é válida.
 */
public class ClassificadorDeEmail {

    static final String DOMINIO_NAO_CONSULTADO = "Domínio não consultado";

    private final ValidadorDeSintaxe sintaxe = new ValidadorDeSintaxe();
    private final VerificadorDeDominio verificador;

    private ClassificadorDeEmail(VerificadorDeDominio verificador) {
        this.verificador = verificador;
    }

    public static ClassificadorDeEmail comDns(VerificadorDeDominio verificador) {
        return new ClassificadorDeEmail(verificador);
    }

    /** Só a sintaxe: e-mails bem formados saem como válidos, avisando que o domínio não foi consultado. */
    public static ClassificadorDeEmail semDns() {
        return new ClassificadorDeEmail(null);
    }

    public Resultado classificar(String linha) {
        String email = linha.trim();

        Optional<String> problema = sintaxe.problema(email);
        if (problema.isPresent()) {
            return new Resultado(email, Status.INVALIDO, "Sintaxe inválida: " + problema.get());
        }
        if (verificador == null) {
            return new Resultado(email, Status.VALIDO, DOMINIO_NAO_CONSULTADO);
        }

        ConsultaDns consulta = verificador.verificar(ValidadorDeSintaxe.dominio(email));
        return switch (consulta.situacao()) {
            case RECEBE_EMAIL -> new Resultado(email, Status.VALIDO, "");
            case INEXISTENTE -> new Resultado(email, Status.INVALIDO, "Domínio não encontrado");
            case SEM_REGISTRO_DE_EMAIL ->
                    new Resultado(email, Status.INVALIDO, "Domínio sem registro MX, A ou AAAA");
            case NAO_RECEBE_EMAIL ->
                    new Resultado(email, Status.INVALIDO, "Domínio não aceita e-mails (MX nulo)");
            case NAO_VERIFICADO ->
                    new Resultado(email, Status.NAO_VERIFICADO, "Falha na consulta DNS: " + consulta.detalhe());
        };
    }
}
