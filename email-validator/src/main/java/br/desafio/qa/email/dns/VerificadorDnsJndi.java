package br.desafio.qa.email.dns;

import javax.naming.CommunicationException;
import javax.naming.Context;
import javax.naming.NameNotFoundException;
import javax.naming.NamingException;
import javax.naming.ServiceUnavailableException;
import javax.naming.directory.Attribute;
import javax.naming.directory.DirContext;
import javax.naming.directory.InitialDirContext;
import java.time.Duration;
import java.util.ArrayList;
import java.util.Hashtable;
import java.util.List;

/**
 * Consulta o DNS pelo provedor JNDI que vem no JDK (módulo jdk.naming.dns). Não
 * depende de biblioteca externa. Sem servidor informado, usa os do sistema.
 *
 * Ordem: MX; sem MX, A e AAAA (MX implícito da RFC 5321). Falha de rede ou timeout
 * vira NAO_VERIFICADO: sem resposta do DNS não há evidência para dizer que o
 * domínio não existe.
 */
public class VerificadorDnsJndi implements VerificadorDeDominio {

    private final Hashtable<String, String> ambiente = new Hashtable<>();

    /**
     * Medido em 16/12/2026 no JDK 21: a propriedade "retries" do provedor conta
     * tentativas (com 0 a consulta falha sem ir à rede) e cada tentativa espera o
     * dobro da anterior. Com 1 s e 3 tentativas, um servidor mudo custou 7 s.
     *
     * @param esperaInicial espera da primeira tentativa
     * @param tentativas    total de tentativas por consulta, no mínimo 1
     * @param servidor      endereço do servidor DNS (ex.: 1.1.1.1); nulo para usar os do sistema
     */
    public VerificadorDnsJndi(Duration esperaInicial, int tentativas, String servidor) {
        if (tentativas < 1) {
            throw new IllegalArgumentException("São necessárias pelo menos 1 tentativa de consulta DNS.");
        }
        ambiente.put(Context.INITIAL_CONTEXT_FACTORY, "com.sun.jndi.dns.DnsContextFactory");
        ambiente.put("com.sun.jndi.dns.timeout.initial", String.valueOf(esperaInicial.toMillis()));
        ambiente.put("com.sun.jndi.dns.timeout.retries", String.valueOf(tentativas));
        if (servidor != null) {
            ambiente.put(Context.PROVIDER_URL, "dns://" + servidor);
        }
    }

    @Override
    public ConsultaDns verificar(String dominio) {
        DirContext contexto = null;
        try {
            contexto = new InitialDirContext(ambiente);
            List<String> mx = registros(contexto, dominio, "MX");
            if (!mx.isEmpty()) {
                return mx.stream().allMatch(VerificadorDnsJndi::ehMxNulo)
                        ? ConsultaDns.naoRecebeEmail()
                        : ConsultaDns.recebeEmail();
            }
            if (!registros(contexto, dominio, "A").isEmpty()
                    || !registros(contexto, dominio, "AAAA").isEmpty()) {
                return ConsultaDns.recebeEmail();
            }
            return ConsultaDns.semRegistroDeEmail();
        } catch (NameNotFoundException e) {
            return ConsultaDns.inexistente();
        } catch (CommunicationException e) {
            return ConsultaDns.naoVerificado("sem resposta do servidor DNS");
        } catch (ServiceUnavailableException e) {
            return ConsultaDns.naoVerificado("servidor DNS indisponível");
        } catch (NamingException e) {
            return ConsultaDns.naoVerificado("erro na consulta DNS (" + e.getClass().getSimpleName() + ")");
        } finally {
            fechar(contexto);
        }
    }

    private static List<String> registros(DirContext contexto, String dominio, String tipo)
            throws NamingException {
        Attribute atributo = contexto.getAttributes(dominio, new String[]{tipo}).get(tipo);
        List<String> valores = new ArrayList<>();
        if (atributo != null) {
            for (int i = 0; i < atributo.size(); i++) {
                valores.add(String.valueOf(atributo.get(i)).trim());
            }
        }
        return valores;
    }

    /** MX nulo (RFC 7505): preferência 0 e servidor ".". */
    private static boolean ehMxNulo(String registroMx) {
        String[] partes = registroMx.split("\\s+");
        return partes.length == 2 && partes[1].equals(".");
    }

    private static void fechar(DirContext contexto) {
        if (contexto != null) {
            try {
                contexto.close();
            } catch (NamingException ignorada) {
                // nada a liberar além do que o provedor já descarta
            }
        }
    }
}
