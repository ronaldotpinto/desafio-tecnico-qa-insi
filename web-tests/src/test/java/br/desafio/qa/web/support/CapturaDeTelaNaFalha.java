package br.desafio.qa.web.support;

import org.junit.jupiter.api.extension.AfterTestExecutionCallback;
import org.junit.jupiter.api.extension.ExtensionContext;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebDriverException;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

/**
 * Salva um screenshot em target/screenshots quando o teste falha.
 *
 * Roda logo depois do método de teste e antes do @AfterEach, enquanto o
 * navegador ainda está aberto.
 */
public class CapturaDeTelaNaFalha implements AfterTestExecutionCallback {

    private static final Path PASTA = Path.of("target", "screenshots");

    @Override
    public void afterTestExecution(ExtensionContext contexto) {
        if (contexto.getExecutionException().isEmpty()
                || !(contexto.getRequiredTestInstance() instanceof ComNavegador teste)
                || teste.navegador() == null) {
            return;
        }
        String nome = contexto.getRequiredTestClass().getSimpleName()
                + "_" + contexto.getRequiredTestMethod().getName() + ".png";
        try {
            WebDriver navegador = teste.navegador();
            byte[] imagem = ((TakesScreenshot) navegador).getScreenshotAs(OutputType.BYTES);
            Files.createDirectories(PASTA);
            Files.write(PASTA.resolve(nome), imagem);
        } catch (WebDriverException | IOException e) {
            // A falha original do teste é o que importa; o screenshot é só evidência extra.
            System.err.println("Não foi possível salvar o screenshot " + nome + ": " + e.getMessage());
        }
    }
}
