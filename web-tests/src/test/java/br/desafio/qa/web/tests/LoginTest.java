package br.desafio.qa.web.tests;

import br.desafio.qa.web.data.Usuario;
import br.desafio.qa.web.pages.LoginPage;
import br.desafio.qa.web.pages.ProdutosPage;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

@DisplayName("Login")
class LoginTest extends BaseWebTest {

    @Test
    @DisplayName("Usuário padrão entra e é redirecionado para a página de produtos")
    void deveEntrarERedirecionarParaProdutos() {
        ProdutosPage produtos = telaDeLogin().entrarComo(Usuario.PADRAO);

        assertThat(produtos.urlAtual()).endsWith("/inventory.html");
        assertThat(produtos.titulo()).isEqualTo("Products");
    }

    @Test
    @DisplayName("Usuário bloqueado não entra e vê a mensagem de bloqueio")
    void deveRecusarUsuarioBloqueado() {
        LoginPage login = telaDeLogin().tentarEntrarComo(Usuario.BLOQUEADO);

        assertThat(login.mensagemDeErro())
                .isEqualTo("Epic sadface: Sorry, this user has been locked out.");
        assertThat(login.urlAtual()).doesNotContain("/inventory.html");
    }
}
