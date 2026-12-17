package br.desafio.qa.web.tests;

import br.desafio.qa.web.driver.DriverFactory;
import br.desafio.qa.web.pages.LoginPage;
import br.desafio.qa.web.support.CapturaDeTelaNaFalha;
import br.desafio.qa.web.support.ComNavegador;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.extension.ExtendWith;
import org.openqa.selenium.WebDriver;

/** Cada teste recebe um navegador novo, fechado ao final, para não haver estado compartilhado. */
@ExtendWith(CapturaDeTelaNaFalha.class)
abstract class BaseWebTest implements ComNavegador {

    protected WebDriver driver;

    @BeforeEach
    void abrirNavegador() {
        driver = DriverFactory.criar();
    }

    @AfterEach
    void fecharNavegador() {
        if (driver != null) {
            driver.quit();
        }
    }

    @Override
    public WebDriver navegador() {
        return driver;
    }

    protected LoginPage telaDeLogin() {
        return new LoginPage(driver).abrir();
    }
}
