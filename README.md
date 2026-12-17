# Desafio técnico de QA

Entrega do desafio técnico para a vaga de Analista de Qualidade de Software, de Ronaldo Trindade Pinto. As seis partes do enunciado foram feitas. O código está em Java 21, num projeto Maven com um módulo por parte automatizada.

## Índice

| Parte | Tema | Onde está |
|---|---|---|
| 1 | Questões teóricas | [docs/respostas-parte1-e-parte6.md](docs/respostas-parte1-e-parte6.md) (também em [PDF](docs/respostas-parte1-e-parte6.pdf)) |
| 2 | Testes de API na DummyJSON, com REST Assured | [api-tests](api-tests) |
| 3 | Testes web no SauceDemo, com Selenium e Page Objects | [web-tests](web-tests) |
| 4 | Validador de e-mails com consulta de MX | [email-validator](email-validator) |
| 5 | Teste de carga no BlazeDemo, com JMeter | [performance](performance) |
| 6 | Cenários BDD da US-042 (PayPal) e priorização | [docs/parte6-pagamento-paypal.feature](docs/parte6-pagamento-paypal.feature) e a resposta da Parte 6 em [docs/respostas-parte1-e-parte6.md](docs/respostas-parte1-e-parte6.md) |

## Requisitos

- JDK 21 e Maven 3.9 (a entrega foi testada com o Maven 3.9.16).
- Google Chrome, para a Parte 3. O Selenium Manager baixa o driver compatível.
- JMeter 5.6.3, para a Parte 5.
- Acesso à internet: as Partes 2, 3 e 5 usam sites públicos, e a Parte 4 consulta o DNS.

## Como rodar

As Partes 2, 3 e 4 rodam juntas na raiz:

```
mvn test
```

**Parte 2.** `mvn -pl api-tests test`. A URL base pode ser trocada por `-Dapi.baseUrl=...` ou pela variável `API_BASE_URL`.

**Parte 3.** `mvn -pl web-tests test`. Localmente, o Chrome abre com janela; `-Dheadless=true` roda sem janela, que é o padrão quando a variável `CI` vale `true`. O Chrome sempre abre em janela anônima. Também é possível mudar a URL (`-Dweb.baseUrl`) e a espera máxima, em segundos (`-Dweb.timeout`, padrão 10).

**Parte 4.**

```
mvn -pl email-validator package
java -jar email-validator/target/email-validator-1.0.0.jar email-validator/exemplos/emails.txt
```

O resultado sai em `validacao_emails.csv`. As opções (`--saida`, `--dns`, `--sem-dns`) e os testes que consultam o DNS de verdade estão no [README da Parte 4](email-validator/README.md).

**Parte 5.** Com o JMeter no PATH:

```
jmeter -n -t performance/blazedemo.jmx -q performance/relatorio.properties -l performance/resultados.jtl -e -o performance/relatorio
```

Parâmetros de carga, resultado e análise estão no [README da Parte 5](performance/README.md).

## Execuções

| Parte | Resultado |
|---|---|
| 2 | 11 testes verdes (17/12/2026) |
| 3 | 6 testes verdes com janela e em headless (16/12/2026); de novo em headless em 17/12/2026 |
| 4 | 62 testes sem rede verdes (17/12/2026). Os 7 que consultam o DNS de verdade passaram em 5 de 6 rodadas (16/12/2026), por causa do roteador, descrito em Achados |
| 5 | 615 requisições em 180 s, 0 erros, mediana 415 ms, P95 2460 ms, P99 7156 ms, 3,37 req/s (16/12/2026) |

## Decisões de projeto

**Parte 2**

- **Service Object.** `ProdutoClient` e `CarrinhoClient` escondem os endpoints. O `BaseClient` concentra a URL base, o JSON e o log completo da requisição e da resposta, que só aparece quando uma validação falha.
- **Massa de dados** com Object Mother (`ProdutoFactory.notebook()`, `mouse()`) e Builder (`ProdutoFactory.umProduto().comPreco(...)`).
- **Contrato** validado com JSON Schema (`schemas/produto.json` e `schemas/carrinho.json`). Para confirmar que a validação não passa à toa, um campo obrigatório inexistente foi posto no schema, e o teste falhou.
- **O fluxo do enunciado** fica em `CarrinhoFluxoTest`, com os passos em ordem. Se um passo falha, os seguintes são ignorados (`assumeTrue`), em vez de falharem com um erro enganoso.
- **Testes de caracterização.** Onde a API só simula a gravação, o teste afirma o comportamento real (carrinho sem itens, 404 na consulta), e a mensagem da asserção diz o porquê. A correspondência dos itens e o DELETE são validados em `CarrinhoTest`, com produtos e carrinho que existem.

**Parte 3**

- **Page Object Model.** Uma classe por tela. As ações devolvem a página seguinte (`entrarComo` devolve `ProdutosPage`), e os Page Objects não fazem asserções.
- **Só esperas explícitas**, em `BasePage` (`WebDriverWait` com `ExpectedConditions`). Não há `Thread.sleep` nem espera implícita.
- **Seletores pelo atributo `data-test`**, que o SauceDemo publica para testes.
- **Um navegador por teste**, aberto no `@BeforeEach` e fechado no `@AfterEach`. Quando um teste falha, a tela é salva em `web-tests/target/screenshots`.

**Parte 4**

- **Sintaxe pragmática**, não a RFC 5322 completa: aspas na parte local, IP literal e domínios internacionalizados ficam de fora, de propósito.
- **Falha de DNS não invalida o e-mail.** Timeout sai como "Não verificado", e só um domínio inexistente (NXDOMAIN) sai como "Domínio não encontrado". Sem MX, vale o registro A ou AAAA (RFC 5321), e o MX nulo (RFC 7505) invalida.
- **O verificador de DNS é uma interface**, trocada por respostas fixas nos testes. A suíte padrão não depende de rede.
- **CSV pela RFC 4180**, em UTF-8 com CRLF, com vírgulas e aspas escapadas.

**Parte 5**

- **Dois grupos de usuários**, 8 na busca e 2 na reserva completa (80% e 20%), ajustáveis por propriedade.
- **Dados em CSV** (rotas e passageiros) e **correlação** do voo escolhido com o CSS Selector Extractor, que sorteia uma linha da lista de voos.
- **Asserção em cada passo** e pausa aleatória de 1 a 3 s entre as requisições.

## Achados

### DummyJSON: as gravações são simuladas

A [documentação de produtos](https://dummyjson.com/docs/products) e a [de carrinhos](https://dummyjson.com/docs/carts) avisam que POST, PUT/PATCH e DELETE são simulados. O código-fonte confirma ([commit `3d78fed`](https://github.com/Ovi/DummyJSON/tree/3d78fed5f35b7f1087db1c162edc412f2a736722)), e a execução também:

- **O id novo é o tamanho da coleção mais 1** ([`resource.js`, linha 52](https://github.com/Ovi/DummyJSON/blob/3d78fed5f35b7f1087db1c162edc412f2a736722/src/helpers/resource.js#L52)). Dois produtos cadastrados em sequência recebem o mesmo id, 195, e `GET /products/195` responde 404.
- **O carrinho ignora, sem erro, os produtos que não existem** ([`cart.js`, linhas 51 e 52](https://github.com/Ovi/DummyJSON/blob/3d78fed5f35b7f1087db1c162edc412f2a736722/src/controllers/cart.js#L51-L52)). O carrinho criado com os dois produtos novos volta com `products: []` e `total: 0`.
- **O carrinho criado não pode ser consultado.** `GET /carts/{id}` responde 404 com `Cart with id '209' not found`.

Por isso o fluxo do enunciado não consegue validar a correspondência dos itens com os produtos cadastrados. Essa validação é feita com os produtos 1 e 2, que existem: o preço do item é o do produto, o total do item é o preço vezes a quantidade, e o total do carrinho é a soma dos itens.

### DummyJSON: o desconto muda de nome e de precisão

| Endpoint | Campo do item | Exemplo | Desconto do carrinho |
|---|---|---|---|
| `POST /carts/add` | `discountedPrice`, inteiro | 9 para 9,99 com 10,48% | `discountedTotal` 42, inteiro |
| `GET /carts/1` | `discountedTotal`, com centavos | 105,41 | `discountedTotal` 11510,81 |

O `POST` arredonda o valor com desconto para inteiro ([`cart.js`, linha 58](https://github.com/Ovi/DummyJSON/blob/3d78fed5f35b7f1087db1c162edc412f2a736722/src/controllers/cart.js#L58)), e os carrinhos guardados trazem outro campo, com centavos. Um cliente que leia o mesmo campo nos dois endpoints quebra ou perde centavos. Nenhum teste cobre isso ainda.

### Chrome: modal de senha vazada (Parte 3)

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

### DNS lento para domínio inexistente (Parte 4)

O roteador de casa leva cerca de 3 s para responder que um domínio não existe, e os domínios que existem respondem em menos de 50 ms. Com espera de 2 s, a resposta se perdia. A espera inicial adotada é de 5 s, com 2 tentativas, e ainda assim uma de seis rodadas dos testes de rede saiu como "Não verificado", como previsto no desenho. Com `--dns 1.1.1.1`, a resposta volta em menos de 50 ms. Detalhes no [README da Parte 4](email-validator/README.md#comportamentos-observados).

### BlazeDemo (Parte 5)

- O `/purchase.php` ignora o voo escolhido e responde sempre o mesmo voo, e a confirmação é fixa (555 USD, cartão final 1111). Num sistema real, os dois seriam defeitos.
- Cada voo é um `<form>` entre `<tr>` e `<td>`, o que é HTML inválido. O seletor da correlação precisou ser `tr:has(form[name=...])`.
- Cerca de 4% das respostas levaram de 3 a 8 s. A demora está no servidor, até o primeiro byte, e já aparece com 2 usuários.

Os detalhes estão no [README da Parte 5](performance/README.md#comportamentos-do-blazedemo).

## Integração contínua

- **[`ci.yml`](.github/workflows/ci.yml)** roda a cada push na `main`, em pull requests e por disparo manual. São três jobs em paralelo, um por parte (API, web em headless e validador), com JDK 21 e cache do Maven. Os relatórios do Surefire são publicados como artefato, e as telas da web só quando há falha. O job do validador também roda a lista de exemplo e publica o CSV. Os testes que consultam o DNS de verdade ficam fora.
- **[`carga-blazedemo.yml`](.github/workflows/carga-blazedemo.yml)** roda o JMeter só por disparo manual, porque carga a cada push contra um site público não é adequado. Usuários, duração e limite de erros são parâmetros, com até 50 usuários. O pacote do JMeter é conferido pelo SHA-512, o job falha se a taxa de erros passar do limite, e o relatório HTML fica como artefato.

## Próximos passos

- Um teste de caracterização para a diferença do desconto, ou um contrato por endpoint, quando o comportamento esperado for definido.
- Rodar a Parte 3 também no Firefox e no Edge. O Selenium Manager já resolve os drivers.
- Na Parte 5, teste em degraus e requisitos de tempo como critério de aprovação, num ambiente próprio. Detalhes no [README da Parte 5](performance/README.md#próximos-passos).
