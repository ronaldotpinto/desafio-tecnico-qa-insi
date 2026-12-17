package br.desafio.qa.web.driver;

import br.desafio.qa.web.config.WebConfig;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;

import java.util.Map;

/**
 * Cria o Chrome usado nos testes. O driver compatível com a versão instalada do
 * navegador é baixado pelo Selenium Manager, sem configuração manual.
 *
 * Nenhuma espera implícita é configurada: as esperas são todas explícitas, nos
 * Page Objects. Misturar as duas deixa os tempos de espera imprevisíveis.
 */
public final class DriverFactory {

    private DriverFactory() {
    }

    public static WebDriver criar() {
        ChromeOptions opcoes = new ChromeOptions();
        // Com janela, depois do login com a senha pública "secret_sauce", o Chrome
        // abre o modal "Mude sua senha" (senha encontrada em vazamento de dados) sobre
        // a página, e os cliques seguintes não chegam à aplicação. Cada uma das duas
        // opções abaixo evita o modal sozinha; ficam as duas para uma cobrir a outra
        // se uma versão futura do Chrome deixar de respeitar alguma (medido no 159).
        // Desligar o gerenciador de senhas não resolve.
        opcoes.setExperimentalOption("prefs", Map.of(
                "profile.password_manager_leak_detection", false));
        opcoes.addArguments("--incognito", "--window-size=1920,1080");
        if (WebConfig.headless()) {
            opcoes.addArguments("--headless");
        }
        return new ChromeDriver(opcoes);
    }
}
