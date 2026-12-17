package br.desafio.qa.api;

import org.junit.platform.suite.api.IncludeEngines;
import org.junit.platform.suite.api.SelectPackages;
import org.junit.platform.suite.api.Suite;

/**
 * Ponto de entrada para o Maven: o Surefire não encontra arquivos .feature
 * sozinho, então esta suíte do JUnit Platform entrega as funcionalidades ao
 * motor do Cucumber. A configuração (steps, relatórios) está em
 * src/test/resources/junit-platform.properties.
 */
@Suite
@IncludeEngines("cucumber")
@SelectPackages("funcionalidades")
class FuncionalidadesTest {
}
