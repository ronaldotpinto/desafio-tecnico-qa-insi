# Parte 5: teste de carga no BlazeDemo (JMeter)

Plano em `blazedemo.jmx`, para o JMeter 5.6.3. São dois cenários, que rodam ao mesmo tempo:

| Cenário | Usuários (padrão) | Passos |
|---|---|---|
| Busca de voos (80%) | 8 | página inicial, lista de voos |
| Reserva completa (20%) | 2 | página inicial, lista de voos, escolha do voo, confirmação da compra |

## O que o plano faz

- **Dados parametrizados.** `dados/rotas.csv` tem 10 pares origem e destino, e um deles é "São Paolo", para conferir o acento de ponta a ponta. `dados/passageiros.csv` tem 5 passageiros fictícios. Os dois arquivos são compartilhados entre os usuários e recomeçam quando acabam.
- **Correlação.** Na lista de voos, um dos formulários é sorteado (CSS Selector Extractor, posição 0). Os campos `flight`, `price` e `airline` são lidos da mesma linha da tabela, para virem do mesmo voo, e seguem para o `/purchase.php`. O `_token` do formulário de compra vai para o `/confirmation.php`. O Id da compra é extraído da confirmação e gravado no resultado.
- **Asserções.** Cada passo confere um texto da página. A lista de voos confere a rota pesquisada (`Flights from ${fromPort} to ${toPort}`), e a confirmação confere "Thank you for your purchase today!". Os valores extraídos também são conferidos: número do voo, preço e Id.
- **Pausa** aleatória de 1 a 3 s antes de cada requisição (Uniform Random Timer).
- **Um erro encerra a iteração**, para a reserva não seguir com dados que faltaram. Os cookies são limpos a cada iteração: cada iteração é um visitante novo.
- **Só as páginas da aplicação.** CSS, JS e imagens não são baixados.
- **Validação do próprio plano.** O plano foi testado contra si mesmo com duas mutações: o texto da confirmação trocado e o padrão do número do voo trocado. As duas falharam com a mensagem esperada. O plano também foi aberto na interface do JMeter, sem erro de carregamento no log.

## Como rodar

Na raiz do repositório, com o JMeter 5.6.3 no PATH:

```
jmeter -n -t performance/blazedemo.jmx -q performance/relatorio.properties -l performance/resultados.jtl -e -o performance/relatorio
```

- **Antes de rodar de novo**, apague `performance/resultados.jtl` e `performance/relatorio/`. O JMeter acrescenta ao `.jtl` que já existe e recusa uma pasta `-o` com conteúdo.
- **Relatório:** abra `performance/relatorio/index.html`. O arquivo `relatorio.properties` grava a coluna `idCompra` no `.jtl` e deixa os gráficos com um ponto a cada 5 s.
- **Java no Windows:** o `jmeter.bat` usa o `java` do PATH, e não o `JAVA_HOME`.

A carga é ajustada por propriedades, por exemplo `-Jusuarios_busca=40 -Jusuarios_reserva=10`:

| Propriedade | Padrão | Uso |
|---|---|---|
| `usuarios_busca` | 8 | usuários do cenário de busca |
| `usuarios_reserva` | 2 | usuários do cenário de reserva |
| `rampa` | 30 | segundos até todos os usuários estarem ativos |
| `duracao` | 180 | duração do teste, em segundos |
| `pausa_min_ms` / `pausa_variacao_ms` | 1000 / 2000 | pausa entre requisições: de `min` a `min + variação` |
| `host` | blazedemo.com | servidor alvo (sempre HTTPS) |

## Resultado da execução de 16/12/2026

Execução com os valores padrão: 10 usuários por 3 min 04 s, a partir das 23:41:52 (horário de Brasília). O teste partiu de uma conexão doméstica, então os tempos incluem a rede até o site. Ambiente: JMeter 5.6.3, JDK 21.0.12, Windows 10. Os números abaixo vêm do relatório HTML, e `evidencias/statistics.json` é a cópia do arquivo de onde eles saíram. Tempos em milissegundos.

| Requisição | Amostras | Erros | Média | Mediana | P90 | P95 | P99 | Máx. | Vazão (req/s) |
|---|---|---|---|---|---|---|---|---|---|
| Busca 01 - Página inicial | 243 | 0 | 741 | 414 | 1203 | 2648 | 7360 | 8297 | 1,33 |
| Busca 02 - Lista de voos | 239 | 0 | 822 | 421 | 1385 | 2922 | 7530 | 8113 | 1,35 |
| Reserva 01 - Página inicial | 34 | 0 | 517 | 462 | 890 | 1201 | 1477 | 1477 | 0,19 |
| Reserva 02 - Lista de voos | 34 | 0 | 595 | 359 | 1162 | 1947 | 3316 | 3316 | 0,20 |
| Reserva 03 - Escolha do voo | 33 | 0 | 577 | 435 | 1166 | 1722 | 2423 | 2423 | 0,20 |
| Reserva 04 - Confirmação da compra | 32 | 0 | 574 | 431 | 861 | 1917 | 3580 | 3580 | 0,20 |
| **Total** | **615** | **0 (0%)** | **735** | **415** | **1194** | **2460** | **7156** | **8297** | **3,37** |

- **Apdex:** 0,78, com limite de satisfação de 500 ms e de tolerância de 1.500 ms.
- **Tráfego recebido:** 20,0 KB/s.
- **Mix real:**
  - nas requisições, 78,4% foram de busca e 21,6% de reserva;
  - nas iterações, 88% e 12%, porque a busca tem 2 passos e a reserva tem 4.

## Análise

- **Nenhum erro.** Todas as asserções passaram nas 615 requisições, e as 32 compras concluídas receberam 32 Ids diferentes.
- **A maior parte das respostas é rápida, mas a cauda é longa.**
  - Mediana de 0,4 s e P90 de 1,2 s.
  - P95 de 2,5 s, P99 de 7,2 s e máximo de 8,3 s.
  - 24 respostas (3,9%) passaram de 3 s.
- **A demora está na espera pela resposta, não na abertura da conexão nem no tamanho da página.**
  - Nas 24 respostas lentas, o tempo até o primeiro byte é praticamente o tempo total.
  - Só uma delas abriu conexão nova.
  - As páginas têm de 5 a 7 KB.
  - Entre as 30 requisições do teste que abriram conexão nova, a conexão levou 203 ms na mediana.
  - O tempo até o primeiro byte inclui a rede nos dois sentidos. Por isso esses dados não separam o servidor do caminho de rede até o site.
- **A cauda não foi causada pela carga do teste.**
  - Nas três rodadas de validação, com só 2 usuários, ela já aparecia: máximos de 6,5 a 8 s e de 4,5% a 6,8% das respostas acima de 3 s.
  - Na execução principal, depois da rampa, a mediana ficou entre 374 e 451 ms em todas as janelas de 30 s, com 3 a 5 respostas acima de 3 s por janela e sem tendência de piora.
  - A causa não foi confirmada. Na [segunda medição](#segunda-medição-17122026), a cauda não apareceu nem a partir da mesma conexão doméstica nem a partir da CI. Ela variou com o tempo e não é uma característica fixa da conexão usada, mas separar o site da rede exigiria métricas do servidor.
- **A vazão mostra a carga aplicada, não a capacidade do site.**
  - Com 10 usuários, cerca de 2 s de pausa e cerca de 0,7 s de resposta, o limite teórico é de uns 3,7 req/s. O medido foi de 3,5 a 3,8 req/s nas janelas depois da rampa e 3,37 req/s na média, que inclui a rampa.
  - Este teste é uma linha de base, e não mostra onde o site satura.
- **Na reserva, os percentis altos valem pouco.** São 32 a 34 amostras por requisição, e o P99 coincide com o máximo. Comparar a cauda entre os dois cenários exigiria mais amostras.

## Segunda medição (17/12/2026)

Para conferir a cauda, o mesmo teste rodou duas vezes com os padrões do workflow de carga (8+2 usuários por 60 s), com cinco minutos de diferença: primeiro na CI, por disparo manual, e depois a partir da mesma conexão doméstica da execução de 16/12. Os números vêm dos relatórios HTML, copiados em `evidencias/statistics-17-12-ci.json` e `evidencias/statistics-17-12-local.json`, e as colunas "Acima de 3 s" e "Conexão nova" foram contadas no `.jtl`. Tempos em milissegundos.

| Execução | Início (Brasília) | Amostras | Erros | Média | Mediana | P90 | P95 | P99 | Máx. | Acima de 3 s | Conexão nova (mediana) |
|---|---|---|---|---|---|---|---|---|---|---|---|
| 16/12, conexão doméstica, 10 usuários por 3 min | 23:41 | 615 | 0 | 735 | 415 | 1194 | 2460 | 7156 | 8297 | 24 | 203 |
| 17/12, CI do GitHub | 14:16 | 220 | 0 | 171 | 157 | 194 | 220 | 873 | 1255 | 0 | 70 |
| 17/12, conexão doméstica | 14:21 | 199 | 0 | 370 | 342 | 388 | 605 | 1245 | 1742 | 0 | 326 |

- **A cauda não se repetiu.** Nenhuma resposta passou de 3 s nas duas execuções de 17/12. Com a taxa de 16/12 (3,9%), seriam umas 8 em cada uma.
- **Em 17/12, só as respostas que abriram conexão passaram de 1 s.** Foram duas em cada execução. Com cerca de 200 amostras, são elas que deixam o P99 bem acima do P95.
- **A diferença constante entre a CI e a conexão doméstica é de rede.** A mediana foi de 157 contra 342 ms, e a conexão nova levou 70 contra 326 ms. A abertura da conexão é dominada pelo tempo de ida e volta até o site, então a CI estava mais perto dele.
- **O que fica:** a cauda de 16/12 foi real, porque apareceu nas quatro rodadas de 16/12, mas variou com o tempo. Com duas execuções curtas, não dá para dizer se, naquele horário, o problema estava no site ou na rede.

## Comportamentos do BlazeDemo

Conferidos com curl (três envios com dados diferentes para cada página) e na execução. O plano lida com cada um deles:

- **O `/purchase.php` ignora o voo enviado.** Para qualquer escolha, ele responde "TLV to SFO", United UA954, 400. Por isso a asserção desse passo confere a página, e não o voo escolhido. Num sistema real, isso seria um defeito.
- **A confirmação é fixa:** 555 USD, cartão `xxxxxxxxxxxx1111` e autorização 888888, para qualquer compra. A validade enviada não aparece na página.
  - O site aceita o número do cartão vazio, e por isso o plano não envia nenhum número, nem de teste.
  - O Id da compra é o horário da requisição em milissegundos. Por exemplo, 1797474276628 corresponde a 17/12/2026 02:24:36 UTC, a data mostrada na página. Duas compras no mesmo milissegundo receberiam o mesmo Id. Isso não aconteceu com 2 usuários comprando, mas o `.jtl` grava o Id de cada compra para conferir em cargas maiores.
- **O `_token` do formulário de compra vem sem valor.** A extração fica no plano para o teste continuar certo se o site passar a preenchê-lo.
- **Cada voo é um `<form>` entre `<tr>` e `<td>`**, o que é HTML inválido. O parser HTML5 fecha o formulário vazio e deixa os campos ocultos soltos na linha da tabela. Na primeira versão do plano, o seletor `form[name=...] input[name=flight]` não encontrava nada. O plano lê os campos com `tr:has(form[name=...])`, e isso foi conferido no Jsoup 1.17.1, o mesmo do JMeter.
- **O acento só volta certo se for enviado em UTF-8.** O site devolve o que recebe sem converter, e por isso as requisições usam UTF-8.

## Próximos passos

- **Teste em degraus** (aumentar os usuários aos poucos) para achar o ponto de saturação. Isso só faz sentido num ambiente próprio, ou com autorização de quem mantém o site: carga de capacidade num site público não é adequada.
- **Repetir a medição em horários diferentes**, da CI e da conexão doméstica ao mesmo tempo, para saber se a cauda de 16/12 volta e em que horário. Sem métricas do servidor, comparar duas origens no mesmo horário é o que melhor separa o site da rede.
- **Requisitos de tempo** como critério de aprovação, por exemplo P95 abaixo de 1,5 s e erros abaixo de 1%, para a execução falhar quando forem violados.
- **Transaction Controller** por cenário, se for preciso medir a jornada inteira, e download dos recursos embutidos, se o objetivo for o tempo de carregamento da página no navegador.
