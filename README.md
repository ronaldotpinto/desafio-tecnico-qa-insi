# Desafio técnico de QA

Entrega do desafio técnico para a vaga de Analista de Qualidade de Software, de Ronaldo Trindade Pinto. As seis partes do enunciado foram feitas. O código está em Java 21, num projeto Maven com um módulo por parte automatizada.

Cada parte tem o seu README, com os detalhes: como rodar, decisões e achados. Este arquivo é o ponto de partida.

## Índice

| Parte | Tema | Onde está |
|---|---|---|
| 1 | Questões teóricas | [docs/respostas-parte1-e-parte6.md](docs/respostas-parte1-e-parte6.md) (também em [PDF](docs/respostas-parte1-e-parte6.pdf)) |
| 2 | Testes de API na DummyJSON, com REST Assured e Service Objects | [api-tests](api-tests/README.md) |
| 3 | Testes web no SauceDemo, com Selenium e Page Objects | [web-tests](web-tests/README.md) |
| 4 | Validador de e-mails com consulta de MX, em Java puro | [email-validator](email-validator/README.md) |
| 5 | Teste de carga no BlazeDemo, com JMeter | [performance](performance/README.md) |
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

Cada parte também roda sozinha:

| Parte | Comando |
|---|---|
| 2 | `mvn -pl api-tests test` |
| 3 | `mvn -pl web-tests test` (com janela; `-Dheadless=true` para rodar sem) |
| 4 | `mvn -pl email-validator package` e depois `java -jar email-validator/target/email-validator-1.0.0.jar email-validator/exemplos/emails.txt` |
| 5 | `jmeter -n -t performance/blazedemo.jmx -q performance/relatorio.properties -l performance/resultados.jtl -e -o performance/relatorio` |

As opções de cada uma estão no README da parte.

## Execuções

| Parte | Resultado |
|---|---|
| 2 | 11 testes verdes (17/12/2026) |
| 3 | 6 testes verdes com janela e em headless (16/12/2026); de novo em headless em 17/12/2026 |
| 4 | 62 testes sem rede verdes (17/12/2026). Os 7 que consultam o DNS de verdade passaram em 5 de 6 rodadas (16/12/2026), por causa do roteador |
| 5 | 615 requisições em 180 s, 0 erros, mediana 415 ms, P95 2460 ms, P99 7156 ms, 3,37 req/s (16/12/2026) |

## Achados

- **Parte 2: a DummyJSON só simula as gravações.** Dois produtos cadastrados em sequência recebem o mesmo id, o carrinho ignora sem erro os produtos que não existem, e o carrinho criado responde 404 na consulta. A documentação e o código-fonte confirmam. [Detalhes](api-tests/README.md#as-gravações-são-simuladas).
- **Parte 2: o desconto muda de nome e de precisão.** O `POST /carts/add` devolve `discountedPrice` arredondado para inteiro, e o `GET /carts/{id}` devolve `discountedTotal` com centavos. [Detalhes](api-tests/README.md#o-desconto-muda-de-nome-e-de-precisão).
- **Parte 3: o modal de senha vazada do Chrome bloqueia o checkout com janela.** A preferência `profile.password_manager_leak_detection=false` e a janela anônima evitam o modal, cada uma sozinha, e as duas ficaram. A medição e o diagnóstico estão no [README da Parte 3](web-tests/README.md#achado-modal-de-senha-vazada-do-chrome).
- **Parte 4: o roteador leva cerca de 3 s para responder que um domínio não existe.** A espera do DNS foi ajustada para isso, e uma falha de consulta sai como "Não verificado", sem invalidar o e-mail. [Detalhes](email-validator/README.md#comportamentos-observados).
- **Parte 5: o BlazeDemo ignora o voo escolhido e devolve uma confirmação fixa, e cerca de 4% das respostas levam de 3 a 8 s,** com a demora no servidor. [Detalhes](performance/README.md#comportamentos-do-blazedemo).

## Integração contínua

- **[`ci.yml`](.github/workflows/ci.yml)** roda a cada push na `main`, em pull requests e por disparo manual. São três jobs em paralelo, um por parte (API, web em headless e validador), com JDK 21 e cache do Maven. Os relatórios do Surefire são publicados como artefato, e as telas da web só quando há falha. O job do validador também roda a lista de exemplo e publica o CSV. Os testes que consultam o DNS de verdade ficam fora.
- **[`carga-blazedemo.yml`](.github/workflows/carga-blazedemo.yml)** roda o JMeter só por disparo manual, porque carga a cada push contra um site público não é adequado. Usuários, duração e limite de erros são parâmetros, com até 50 usuários. O pacote do JMeter é conferido pelo SHA-512, o job falha se a taxa de erros passar do limite, e o relatório HTML fica como artefato.
