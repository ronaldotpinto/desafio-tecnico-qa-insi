# Parte 3: testes web no SauceDemo

Testes de interface do [SauceDemo](https://www.saucedemo.com/), com Selenium, JUnit e AssertJ, no padrão Page Object Model. Cobrem o login, o carrinho e o checkout completo pedidos no enunciado.

Por que esta parte usa JUnit e a Parte 2 usa Gherkin: ver [Duas formas de escrever os testes](../README.md#duas-formas-de-escrever-os-testes).

## Como rodar

Na raiz do repositório, com o Google Chrome instalado:

```
mvn -pl web-tests test
```

- **Com ou sem janela.** Localmente, o Chrome abre com janela. `-Dheadless=true` roda sem janela, que é o padrão quando a variável `CI` vale `true`.
- **Sempre em janela anônima**, para não misturar os testes com os dados do navegador de quem roda.
- **Driver.** O Selenium Manager baixa o driver compatível com o Chrome instalado.
- **Outras propriedades:** `-Dweb.baseUrl` troca a URL, e `-Dweb.timeout` muda a espera máxima, em segundos (padrão 10).

Quando um teste falha, a tela é salva em `web-tests/target/screenshots`.

## O que os testes cobrem

| Classe | Testes |
|---|---|
| `LoginTest` | `standard_user` entra e é redirecionado para a página de produtos; `locked_out_user` não entra e vê a mensagem de bloqueio. |
| `CarrinhoTest` | Adicionar a mochila e a lanterna de bicicleta leva o contador do carrinho de 0 para 2; os dois produtos aparecem no carrinho. |
| `CheckoutTest` | Checkout completo (carrinho, Checkout, nome, sobrenome e CEP, Finish): o resumo lista os dois produtos, o subtotal é a soma dos preços, e a compra termina com "Thank you for your order!". Sem o CEP, o checkout não avança e mostra "Error: Postal Code is required". |

São 6 testes, verdes com janela e em headless em 16/12/2026, e de novo em headless em 17/12/2026.

## Decisões

- **Page Object Model.** Uma classe por tela. As ações devolvem a página seguinte (`entrarComo` devolve `ProdutosPage`), e os Page Objects não fazem asserções.
- **Só esperas explícitas**, em `BasePage` (`WebDriverWait` com `ExpectedConditions`). Não há `Thread.sleep` nem espera implícita.
- **Seletores pelo atributo `data-test`**, que o SauceDemo publica para testes.
- **Um navegador por teste**, aberto no `@BeforeEach` e fechado no `@AfterEach`, para um teste não herdar o estado de outro.

## Achado: modal de senha vazada do Chrome

- **Sintoma.** Com janela, depois do login com `secret_sauce`, o Chrome abre o modal "Mude sua senha" sobre a página. Os cliques seguintes não chegam à aplicação, e o checkout falha.
- **Causa.** A checagem de senhas vazadas do gerenciador de senhas do Chrome. A senha `secret_sauce` é pública.
- **Proteções adotadas** no `DriverFactory`: a preferência `profile.password_manager_leak_detection=false` e a janela anônima (`--incognito`). Cada uma resolve sozinha, e as duas ficam para uma cobrir a outra se uma versão do Chrome deixar de respeitar alguma. Desligar o gerenciador de senhas não resolve.

Medição no Chrome 159, em 16/12/2026, com o `CheckoutTest` (2 testes por rodada) e com janela, salvo indicação:

| Configuração | Checkouts com erro |
|---|---|
| Sem proteção | 6 de 6 (3 rodadas) |
| Gerenciador de senhas desligado (`credentials_enable_service` e `profile.password_manager_enabled`) | 5 de 6 (3 rodadas) |
| `--incognito` | 0 de 6 (3 rodadas) |
| `profile.password_manager_leak_detection=false` | 0 de 6 (3 rodadas) |
| As duas juntas, a configuração adotada | 0 de 10 (5 rodadas) |
| Sem proteção, em headless | 0 de 6 (3 rodadas) |

- **Se voltar a acontecer.** O sinal é o checkout falhar por timeout só com janela. Se o mesmo teste passar com `-Dheadless=true`, a causa provável é o modal, e vale conferir se a versão do Chrome ainda respeita as duas proteções.
- **Ponto cego.** A tela salva na falha não mostra o modal: o Selenium captura a página, e o modal pertence à interface do Chrome. Na falha sem proteção, a imagem salva pelo teste trazia só a página, enquanto a tela do computador mostrava o modal nessa mesma configuração.

## Próximos passos

- Rodar também no Firefox e no Edge. O Selenium Manager já resolve os drivers.
