package br.desafio.qa.web.support;

import org.openqa.selenium.WebDriver;

/** Teste que expõe o navegador em uso, para extensões como a captura de tela. */
public interface ComNavegador {

    WebDriver navegador();
}
