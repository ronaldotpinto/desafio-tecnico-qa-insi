**Desafio Técnico para Analista de Qualidade de Software**

*Documento de Avaliação de Competências em QA - Versão Atualizada V3*

Este documento apresenta o desafio técnico para candidatos à vaga de Analista de Qualidade de Software. O objetivo é avaliar as habilidades de teste, planejamento, arquitetura de automação, análise e comunicação dos candidatos.

**Instruções Gerais**

- Leia atentamente todas as instruções e requisitos do desafio.

- Responda a todas as perguntas de forma clara e concisa, justificando suas respostas e trazendo sua experiência de nível Sênior.

- Tente responder às questões que não tiver domínio pleno; a lógica do raciocínio e respostas parciais serão consideradas.

- Utilize as ferramentas e recursos que julgar necessários.

- As ferramentas para automação são a critério do candidato.

- Entre os Desafios 2, 3, 4, 5 e 6 estima-se que o candidato complete pelo menos 2.

- O tempo estimado para completar o desafio é de 2 a 3 horas.

**Onde estão as respostas**

As respostas das Partes 1 e 6 estão neste documento. As Partes 2 a 5 pedem código e estão no repositório, uma pasta por parte. Cada pasta tem um README que explica como rodar, o que os testes cobrem, as decisões tomadas e os achados. O [README da raiz do repositório](../README.md) é o índice de tudo.

- **Parte 2:** pasta [api-tests](../api-tests/README.md). Testes da API DummyJSON em Gherkin, em português, executados pelo Cucumber, com REST Assured no padrão Service Object.

- **Parte 3:** pasta [web-tests](../web-tests/README.md). Testes do SauceDemo em JUnit, com Selenium no padrão Page Object Model e apenas esperas explícitas.

- **Parte 4:** pasta [email-validator](../email-validator/README.md). Programa em Java puro que valida a sintaxe dos e-mails, consulta os registros MX no DNS e gera o arquivo validacao_emails.csv.

- **Parte 5:** pasta [performance](../performance/README.md). Plano do JMeter para o BlazeDemo (blazedemo.jmx), com os dois cenários na proporção de 80% e 20%, dados em CSV e a análise do relatório com os números da execução.

- **Parte 6:** arquivo [docs/parte6-pagamento-paypal.feature](parte6-pagamento-paypal.feature), com os mesmos oito cenários da resposta deste documento.

A integração contínua, em [.github/workflows](../.github/workflows), roda as Partes 2, 3 e 4 a cada push na branch main e em cada pull request. O teste de carga da Parte 5 só roda por disparo manual, para não gerar carga num site público a cada alteração.

**Parte 1: Questões Teóricas sobre as Competências da Vaga**

- **Questão 1:** Qual é o principal objetivo da análise de risco no processo de teste?

  O principal objetivo é direcionar o esforço de teste para onde uma falha custaria mais, combinando a probabilidade de ocorrência com o impacto no negócio. Como testar tudo é inviável, a análise de risco define o que testar primeiro, com que profundidade e em qual camada (unidade, API ou E2E), e deixa explícito o risco residual que o time aceita ao liberar.

  Na prática, faço essa análise no refinamento: uso as sessões de Três Amigos para levantar os riscos de cada história e alimentar uma matriz de probabilidade × impacto. Na Contabilizei, era a partir dela que eu definia com os times a estratégia de testes por camada.

- **Questão 2:** O que é um teste baseado em requisitos? Cite exemplos.

  É uma abordagem baseada em especificação (caixa-preta), na qual os casos de teste são derivados diretamente das especificações, histórias de usuário, critérios de aceite e regras de negócio, para garantir que o sistema entrega o que foi solicitado. Cada critério de aceite deve gerar ao menos um caso de teste rastreável, e ambiguidades no requisito devem ser apontadas antes do desenvolvimento, quando corrigir é mais barato.

- Exemplos: validar se o sistema bloqueia o acesso após 3 tentativas incorretas de senha, conforme especificado; testar se o cálculo de frete aplica isenção para compras acima de R\$ 200,00, incluindo os valores-limite (R\$ 199,99, R\$ 200,00 e R\$ 200,01); verificar se um campo de e-mail rejeita formatos inválidos.

- **Questão 3:** O que é um teste unitário e quem os realiza? Cite exemplos.

  É o nível mais granular de teste: valida de forma isolada a menor unidade testável do código (uma função, método ou classe), geralmente com mocks ou stubs no lugar das dependências externas. É escrito e executado pelos desenvolvedores durante a implementação. O QA contribui definindo critérios de cobertura, sugerindo casos de borda e revisando se os testes têm valor real.

- Exemplos: testar uma função calcularDesconto(valor, cupom) com cupons válidos, expirados e valores negativos; validar um método que verifica o dígito verificador de um CPF.

  Na Contabilizei, construí um agente de IA que corrige e amplia testes unitários e de integração com base em cobertura de sentença e de decisão. A mediana de cobertura nos repositórios priorizados foi de 80% para 92% em cerca de 90 dias, e 90% passou a ser gate de qualidade no SonarQube. Como cobertura alta não garante qualidade sozinha, o agente também corrigia ou removia testes sem valor real e substituía testes instáveis.

- **Questão 4:** O que é um teste de Integração e quem os realiza? Cite exemplos.

  É o nível que fica entre o teste unitário e o teste de sistema. Seu objetivo é validar a comunicação, o fluxo de dados e as interfaces entre unidades, módulos ou sistemas funcionando em conjunto. O ISTQB divide esse conceito em dois escopos, para não confundi-lo com o teste de sistema (que avalia uma aplicação de ponta a ponta):

- Integração de componentes (nível de código): valida a interação entre módulos e camadas internas da mesma aplicação. É realizado principalmente pelos desenvolvedores.

- Integração de sistemas (nível de serviços): valida contratos e a troca real de dados entre sistemas distintos, APIs externas, filas e bancos de dados. Conta com a atuação conjunta de QAs e desenvolvedores.

  **Exemplos:**

- Componentes: testar a comunicação entre a camada de regra de negócio (Service) e a camada de acesso a dados (Repository), ou a integração entre os módulos de pedido e estoque.

- Sistemas: validar a troca de mensagens e contratos entre uma API de checkout e um gateway de pagamento externo, ou com uma fila de mensageria (Kafka/RabbitMQ).

  Na Jazz, uma plataforma de banking as a service, boa parte desse trabalho era validar a integração entre a nossa API, os eventos no Kafka e o parceiro que processava as transações, incluindo o comportamento em timeouts e eventos que não chegavam.

- **Questão 5:** Testes de Performance para aplicação web de rotas de entrega (20 milhões de entregas/dia). Conceitos e tipos de testes?

  **Premissas (a confirmar com dados de produção):**

- Entrega não é requisição: cada entrega gera várias chamadas (cálculo e recálculo de rota, atualização de posição, consulta de status). 20 milhões de entregas por dia equivalem a cerca de 231 entregas por segundo numa média de 24 horas, mas o volume de requisições é um múltiplo disso.

- O tráfego não é uniforme: se ele se concentra em cerca de 12 horas, a média já dobra, e os picos podem chegar a várias vezes a média. O multiplicador real deve vir do histórico de produção, não de suposição.

  **Conceitos considerados:**

- Throughput (vazão): requisições por segundo sustentadas no pico esperado, com margem de segurança.

- Latência por percentis (p95/p99), e não pela média, comparada a um SLO acordado (por exemplo, p95 do cálculo de rota abaixo de um limite definido com o negócio).

- Taxa de erro sob carga, como critério de aprovação junto com a latência.

- Concorrência: milhares de usuários solicitando e recalculando rotas ao mesmo tempo.

- Saturação de recursos e gargalos: CPU, memória, pool de conexões do banco, filas e limites (rate limit) de APIs externas de mapas e geolocalização.

- Baseline: medir o comportamento atual antes de qualquer mudança, para comparar versões com o mesmo critério.

  **Tipos de testes de performance:**

- Carga (load): simular o volume esperado, inclusive nos horários de pico, para validar estabilidade e tempo de resposta.

- Pico (spike): simular aumentos súbitos e extremos de demanda (ex.: chuva forte no horário de maior movimento) e verificar se o auto-scaling responde sem derrubar o serviço.

- Estresse (stress): elevar a carga além da capacidade projetada para descobrir o ponto de ruptura (breakpoint) e como o sistema se recupera.

- Resistência (soak/endurance): manter carga alta por várias horas para detectar vazamento de memória e degradação gradual.

- Volume: com 20 milhões de novos registros por dia, validar consultas e índices com a base no tamanho real, e não com a base pequena de homologação.

- Escalabilidade: verificar se dobrar as instâncias se aproxima de dobrar a vazão, e a partir de que ponto o ganho para.

  Atuei com testes de carga em Gatling no processamento de pagamentos do PagBank. Rodaria esses testes num ambiente com infraestrutura próxima à de produção e acompanharia, lado a lado, as métricas da ferramenta de carga e as de aplicação e infraestrutura na ferramenta de observabilidade.

- **Questão 6:** O que é CI e CD (Continuous Integration e Continuous Delivery/Deployment)? Cite exemplos práticos aplicados ao QA.

- CI (Integração Contínua): prática em que os desenvolvedores integram código com frequência num repositório compartilhado, disparando build e testes automatizados a cada commit ou Pull Request.

- CD (Entrega Contínua / Implantação Contínua): automação do fluxo de entrega depois do CI. Na entrega contínua (Continuous Delivery), a versão fica pronta e validada para ir à produção mediante uma aprovação explícita; na implantação contínua (Continuous Deployment), o deploy em produção acontece automaticamente depois de passar por todos os critérios de qualidade.

  **Exemplos práticos no QA:**

- A cada Pull Request: testes unitários, de contrato e análise estática, com quality gate. Na Contabilizei, 90% de cobertura passou a ser gate no SonarQube.

- A cada merge ou deploy em homologação: smoke tests e testes críticos de API.

- Na branch principal: suíte ampla; e regressão completa agendada, priorizada por um mapa de calor que cruza uso em produção com histórico de defeitos.

- Bloqueio automático da esteira caso algum teste crítico falhe.

- Depois do deploy: monitoramento de erros e latência com alertas, para detectar rapidamente o que escapou.

  Trabalhei com pipelines no Jenkins (Getnet) e no GitHub Actions (Jazz), e dei suporte à pipeline no Bitbucket e no GitLab (Contabilizei).

- **Questão 7:** Qual tipo de teste foca no comportamento interno do software?

  Teste caixa-branca (white-box), também conhecido como teste estrutural. Ele avalia a estrutura interna do código: fluxos de controle, condições, ramificações (branches) e caminhos lógicos. Usa critérios como cobertura de sentença, de decisão e de condição, e costuma ser aplicado nos testes unitários e de integração de componentes.

- **Questão 8:** Qual tipo de teste foca no comportamento externo do software?

  Teste caixa-preta (black-box), também chamado de teste baseado em especificação ou comportamental. Ele avalia entradas e saídas com base nos requisitos, sem olhar o código-fonte. Vale tanto para testes funcionais quanto para não funcionais: um teste de performance ou de segurança também pode ser caixa-preta. As técnicas mais usadas são partição de equivalência, análise de valor-limite, tabela de decisão e transição de estados.

- **Questão 9:** Cite a importância dos testes Exploratórios.

  No teste exploratório, o QA projeta e executa os testes ao mesmo tempo, guiado pelo que aprende sobre o sistema. Ele é essencial porque encontra falhas complexas de fluxo, problemas de usabilidade e cenários de borda que roteiros fixos e scripts automatizados não preveem, aproveitando o senso crítico e o conhecimento de negócio de quem testa.

  Para não virar teste aleatório, uso sessões com objetivo definido (charter), tempo limitado e registro do que foi coberto e encontrado. Os achados alimentam a análise de risco e indicam o que vale a pena automatizar depois.

- **Questão 10**: Quais são os benefícios de termos uma automação de testes funcionais?

- Execução rápida e repetível da regressão a cada nova entrega.

- Feedback rápido para os desenvolvedores na esteira de CI/CD.

- Redução de erros em verificações repetitivas, que cansam e distraem quem as executa.

- Mais combinações de dados e cenários cobertos em menos tempo.

- Documentação viva do comportamento esperado do sistema.

- Liberação das pessoas de QA para teste exploratório, análise de risco e melhoria contínua.

  Esses benefícios dependem do custo de manutenção. Testes instáveis ou mal escolhidos geram falso alarme e fazem o time perder a confiança na suíte. Por isso automatizo o que é estável, frequente e crítico, na camada mais baixa possível, e trato teste instável (flaky) como defeito.

- **Questão 11:** Em qual etapa do projeto o QA deve ser envolvido?

  Seguindo a abordagem shift-left, desde o início: concepção, refinamento das histórias e definição de arquitetura. Atuar antes da codificação permite identificar ambiguidades nos requisitos, falhas de regra de negócio e riscos técnicos quando o custo de correção ainda é mínimo. E o envolvimento continua depois da entrega, acompanhando o comportamento em produção (shift-right).

  Na Jazz, desenhei um workflow de qualidade shift-left e implantei parte dele com os times: Três Amigos, Definition of Ready, Definition of Done e validação dos critérios de aceite.

- **Questão 12:** Como manter um trabalho ágil como um todo?

- Promover colaboração contínua entre Produto, Desenvolvimento e QA, como nas sessões de Três Amigos.

- Quebrar as entregas em histórias pequenas e incrementais.

- Aplicar shift-left e automação na pipeline, para que a regressão não se acumule no fim da sprint.

- Limitar o trabalho em progresso (WIP), para que o time ajude a destravar gargalos antes de começar novas tarefas.

- Medir o fluxo (por exemplo, o tempo que as histórias ficam paradas em cada etapa) e usar esses dados nas retrospectivas.

- **Questão 13:** Na sua visão, a Qualidade do Software é uma responsabilidade apenas do QA? Justifique sua resposta.

  Não. A qualidade é responsabilidade compartilhada por todo o time. O QA atua como facilitador, estrategista e especialista em testes, mas não consegue "injetar" qualidade sozinho num produto mal especificado ou mal codificado. Desenvolvedores garantem código limpo e testes unitários; POs garantem regras de negócio claras; designers garantem uma boa experiência. Sem essa cultura coletiva, o QA vira um gargalo que só detecta defeitos tarde.

  Na Contabilizei, parte do meu papel era justamente essa: consultorias e treinamentos para que os times assumissem a qualidade como parte do próprio trabalho.

- **Questão 14:** Indique uma ou mais formas de executar testes não funcionais, e explique a importância dos mesmos.

  **Formas de execução:**

- Com ferramentas especializadas: scripts e scanners para simular cenários difíceis de reproduzir por pessoas, como gerar carga e estresse com k6, JMeter ou Gatling, rodar varreduras dinâmicas de vulnerabilidade (DAST) com OWASP ZAP ou auditorias automatizadas de desempenho e acessibilidade.

- Integrada à esteira de CI/CD: execuções recorrentes com limites aceitáveis (thresholds) na pipeline, barrando entregas que degradem tempo de resposta, consumo de recursos ou segurança antes de chegar à produção.

- Conduzida por pessoas (exploratória e centrada no usuário): testes de usabilidade com usuários reais, validação de acessibilidade com navegação por teclado e leitores de tela, e testes de compatibilidade em diferentes dispositivos, navegadores e condições de rede.

- Em ambientes próximos à produção e por auditorias: testes em homologação com infraestrutura semelhante à de produção, ou pentests conduzidos por especialistas. Como complemento preventivo, análise estática (SAST, SonarQube) antes da execução dinâmica.

- Em produção (shift-right): monitoramento e alertas de disponibilidade, latência e erros. Na Contabilizei, implantei com o time alertas automáticos obrigatórios para incidentes, com Uptime Kuma e Datadog.

  **Importância:**

  Os testes funcionais garantem o que o sistema faz; os não funcionais garantem como ele se comporta no mundo real. Um software pode estar funcionalmente correto e ainda assim fracassar em produção por cair no pico, ser lento, ter brechas de segurança ou excluir pessoas com deficiência. Executá-los protege estabilidade, confiabilidade, SLAs e o cumprimento de normas regulatórias, evitando perda de receita, abandono de usuários e danos à reputação.

- **Questão 15:** Indique maneiras de dar visibilidade das tarefas do QA pro time como um todo.

- Colunas dedicadas no quadro Kanban/Scrum (ex.: Em Teste, Aguardando Correção) ou subtarefas de QA vinculadas às histórias.

- Métricas objetivas e acessíveis a todos: bugs escapados para produção, bugs abertos vs. resolvidos, tempo na fila de testes, estabilidade da automação.

- Andamento e impedimentos reportados nas dailies.

- Relatórios automatizados (Allure, ReportPortal) publicados nos canais do time (Slack/Teams).

- Bug bashes e apresentação dos cenários validados nas sprint reviews.

  Na Contabilizei, montamos um dashboard no Metabase com uma consulta JQL que media o tempo dos cards na fila de testes de cada time. Isso tornou o gargalo visível para todos e permitiu medir a melhoria depois: a mediana caiu de 7 para 4 dias.

- **Questão 16:** Explique as vantagens dos testes manuais e dos automatizados, dê exemplos de aplicação de cada um e seus devidos benefícios.

  No dia a dia, usamos "teste manual" e "teste automatizado" para diferenciar duas frentes complementares. Gosto de uma distinção proposta por James Bach e Michael Bolton (Rapid Software Testing): testar é sempre uma atividade humana, que envolve curiosidade, aprendizado sobre o produto e julgamento; a automação executa checagens, isto é, verificações mecânicas de comportamentos que já conhecemos. Por isso prefiro falar em testes conduzidos por pessoas e checagens automatizadas.

  Olhando por esse lado, cada frente tem suas próprias forças:

  **Testes conduzidos por pessoas (o que costuma se chamar de "teste manual"):**

- Vantagens: unem técnicas formais de projeto de teste (partição de equivalência, valor-limite, tabela de decisão, transição de estados) à capacidade de aprender com o sistema, adaptar a estratégia ao contexto e avaliar aspectos que exigem empatia e julgamento, como usabilidade, fluidez e impacto real para o usuário.

- Exemplos de aplicação: modelagem de cenários com regras de negócio complexas, sessões exploratórias guiadas por charters e heurísticas, validação de UX/UI e investigação de riscos em funcionalidades recém-criadas.

- Benefícios: cobertura inteligente, sem depender de tentativa e erro, e descoberta de riscos e problemas que nenhum script foi programado para procurar.

  **Checagens automatizadas ("testes automatizados"):**

- Vantagens: velocidade, consistência e alta repetibilidade, executando muitas combinações de dados, muitas vezes derivadas de testes que o QA já modelou, sem cansaço ou distração.

- Exemplos de aplicação: suítes de regressão dos fluxos principais, smoke tests logo após o deploy, checagens de contrato de API e validações rápidas na esteira de CI/CD.

- Benefícios: feedback rápido quando algo que já funcionava quebra, e mais tempo para o QA se dedicar ao que exige olhar humano: modelar bem os testes, investigar e avaliar os riscos do produto.

- **Questão 17:** Na sua visão, o que a IA pode colaborar para os testes de software? Cite exemplos que possam ajudar no dia a dia.

  A IA acelera o trabalho de QA, mas não substitui o julgamento humano nem o conhecimento do negócio. Usei IA em produção em dois pontos na Contabilizei:

- Um agente que corrige e amplia testes unitários e de integração. A mediana de cobertura nos repositórios priorizados foi de 80% para 92% em cerca de 90 dias.

- Um harness para o GitHub Copilot que busca a história no Jira via MCP, consulta a base de conhecimento de qualidade da empresa via RAG e gera a estratégia de testes. A mediana de tempo na fila de testes caiu de 7 para 4 dias em cerca de 4 meses, sem aumento de bugs ou de incidentes.

  Dois cuidados foram decisivos. A revisão humana era obrigatória: cada QE revisava a estratégia gerada para os seus times, e foi nessa revisão que percebemos o RAG reduzindo as alucinações. E o uso de dados era restrito: a ferramenta trabalhava só com dados de desenvolvimento e homologação.

  **Outros usos úteis no dia a dia:**

- Geração de casos de teste e cenários em Gherkin a partir de requisitos, sempre revisados.

- Massa de dados sintética e casos de borda.

- Apoio na escrita e refatoração de scripts de automação.

- Sumarização e análise de logs extensos para acelerar a investigação de causa raiz.

- **Questão 18:** Cite exemplos da importância da rastreabilidade nos testes.

  A rastreabilidade liga requisitos, casos de teste, execuções e defeitos encontrados.

  **Exemplos de importância:**

- Comprovar que os requisitos críticos têm cobertura de teste.

- Fazer análise de impacto rápida quando uma regra muda, identificando exatamente quais testes precisam ser ajustados.

- Atender a exigências de auditoria e compliance, comuns nos setores bancário, de saúde e de aviação. No setor financeiro, em que atuei a maior parte da carreira, essa evidência é cobrada.

- Dar transparência real sobre o nível de risco de cada entrega.

- Investigar um defeito em produção: saber qual requisito ele quebra, se havia teste para aquele cenário e por que não foi detectado.

- **Questão 19:** Na sua visão, quando os testes são o suficiente?

  Quando os critérios de saída combinados pelo time (Definition of Done, critérios de aceite) são atingidos e o risco residual está num patamar aceitável para o negócio. Na prática: fluxos críticos e critérios de aceite validados, regressão sem falhas graves, bugs bloqueantes e críticos resolvidos e métricas acordadas atingidas.

  Essa decisão não é só do QA: o risco residual deve ficar explícito e ser aceito junto com o PO. Depois da entrega, acompanhar os bugs escapados para produção mostra se o critério de "suficiente" estava bem calibrado.

- **Questão 20:** 2 cenários não ideais (1: QA sozinho na squad, DEVs entregam rápido; 2: Equipe de QA suficiente, DEVs entregam tudo no final da sprint). Qual é o pior e por quê? Como atuaria?

  O Cenário 2 é o pior. Entregar tudo no fim da sprint cria uma "cascata dentro da sprint": mesmo com vários QAs, não há tempo para testar, abrir bugs, corrigir e retestar antes do fim do ciclo. O resultado é estresse, queda de qualidade ou entregas incompletas. No Cenário 1, o fluxo é contínuo, e o QA consegue gerenciar o ritmo por prioridade.

  **Como atuaria:**

- No Cenário 2: quebrar as histórias em entregas menores ao longo da sprint; estabelecer limites de WIP para que os desenvolvedores ajudem a finalizar e testar o que está parado antes de puxar novas tarefas; aplicar shift-left, definindo os cenários antes do desenvolvimento e combinando com os desenvolvedores os testes unitários e de integração.

- No Cenário 1: priorizar por análise de risco, capacitar os desenvolvedores para compartilharem a escrita de testes automatizados (unitários e de API) e automatizar a regressão, eliminando o gargalo das verificações repetitivas.

  Vivi uma versão do Cenário 1 na Contabilizei: os QAs não conseguiam acompanhar todas as histórias, e a mediana de tempo dos cards na fila de testes era de 7 dias. Criei um harness com IA que gera a estratégia de testes a partir da história no Jira, com revisão obrigatória do QA, e a mediana caiu para 4 dias em cerca de 4 meses, sem aumento de bugs.

- **Questão 21:** Diferencie teste estático e dinâmico.

  Teste estático: avalia o software ou seus artefatos sem executar o código. Foca em prevenir defeitos, com revisão de requisitos, revisão de código, inspeção de arquitetura e ferramentas de análise estática, como SonarQube e ESLint. Na Jazz, eu participava da revisão de código das features, o que antecipava problemas antes da fase de testes.

  Teste dinâmico: avalia o comportamento do software executando o código, com dados de entrada e validação das saídas. Inclui testes unitários, funcionais, exploratórios e de performance, entre outros.

- **Questão 22:** Diferencie teste alfa e beta.

  Teste alfa: realizado antes do lançamento, em ambiente controlado dentro da própria empresa, por equipes internas ou um grupo restrito de usuários simulando o uso real.

  Teste beta: realizado depois do alfa, no ambiente real dos usuários, por um grupo selecionado de usuários finais externos. O objetivo é coletar feedback sobre usabilidade, desempenho e falhas em condições reais e variadas antes da liberação geral.

- **Questão 23:** O que é Splunk? Ele pode ser usado por QAs? Se sim, cite exemplos práticos.

  O Splunk é uma plataforma de observabilidade e análise de dados de máquina: coleta, indexa e pesquisa grandes volumes de logs e métricas em tempo real e gera painéis e alertas. Sim, pode e deve ser usado por QAs.

  Exemplos práticos: rastrear o traceId de uma requisição por vários microsserviços para encontrar a causa raiz de um bug; acompanhar taxas de erro HTTP (4xx/5xx) e latência durante testes de carga; validar se logs de auditoria e eventos de negócio estão sendo gravados como esperado; acompanhar a estabilidade de uma nova versão logo após o deploy em produção.

  Na Jazz e na Contabilizei, usei o Datadog com esse mesmo objetivo: investigar falhas a partir de logs e acompanhar erros e incidentes.

- **Questão 24:** Cite exemplos de como a AWS (ou serviços de Nuvem) pode ser usada no trabalho do QA.

- Ambientes efêmeros (EC2, ECS, EKS): subir ambientes isolados sob demanda para validar cada Pull Request e desligá-los depois do teste, otimizando custos.

- Testes de performance distribuídos: usar várias instâncias EC2 ou AWS Fargate para gerar carga a partir de diferentes regiões.

- Testes mobile (AWS Device Farm): executar testes exploratórios e automatizados em aparelhos físicos reais (Android e iOS) hospedados na nuvem.

- Logs e artefatos (CloudWatch e S3): consultar logs de Lambdas e contêineres no CloudWatch e guardar vídeos, screenshots e relatórios de teste no S3.

- **Questão 25:** Exemplo de linha de comando para executar um script de Performance (ex: JMeter não-GUI ou k6).

- Exemplo com k6:

  *k6 run --vus 100 --duration 5m --out json=resultados.json script_performance.js*

- Exemplo com Apache JMeter (modo não-GUI, gerando o relatório HTML):

  *jmeter -n -t plano_de_teste.jmx -l resultados.jtl -e -o ./relatorio_dashboard*

  No JMeter, a pasta indicada em -o precisa estar vazia ou ainda não existir; caso contrário, a geração do relatório falha.

- **Questão 26:** QA especialista em Performance com 2 clientes: Uma grande indústria de carros e um programa de TV com vários patrocinadores. Qual necessita mais de teste performático e por quê?

  O programa de TV com vários patrocinadores, considerando a plataforma digital associada a ele (votação, aplicativo de segunda tela ou site promocional exibido durante a transmissão).

  Por quê: programas de TV geram picos de tráfego súbitos, extremos e simultâneos (spike) no segundo em que o apresentador anuncia uma votação ou promoção ao vivo. Se o sistema cair nesse instante, há perda imediata de receita, descumprimento contratual com os patrocinadores e crise de imagem ao vivo, sem margem para correção depois. Já a indústria automotiva costuma ter demanda mais previsível e gradual em seus sistemas corporativos e fabris, salvo num evento de lançamento transmitido ao vivo. Antes de fechar a resposta com um cliente real, eu confirmaria qual sistema está em jogo e o padrão de tráfego dele.

- **Questão 27:** Estratégia para convencer gestores e empresa com resistência a aderir à automação de testes.

- Começar medindo a dor: quanto tempo a regressão repetitiva consome hoje, quantos releases atrasam e quantos bugs críticos chegam à produção. Na Contabilizei, foi um dashboard no Metabase medindo o tempo na fila de testes que deu base para a mudança.

- Traduzir tecnologia em ROI e redução de risco, com esses números, na linguagem da gestão.

- Fazer uma prova de conceito curta e focada: escolher um fluxo crítico e repetitivo (o smoke test ou o fluxo principal de vendas), automatizá-lo em poucos dias e mostrar o ganho concreto (ex.: horas de regressão reduzidas a minutos).

- Alinhar expectativas com a pirâmide de testes: o objetivo não é automatizar 100% da interface, que é cara e frágil, mas construir uma base sólida de testes de unidade e de API, mais os fluxos essenciais, que se pagam rápido.

- Envolver os desenvolvedores como aliados: a automação protege o código contra regressões e dá segurança para entregas mais frequentes.

- **Questão 28:** O que é teste de confiabilidade?

  É um tipo de teste não funcional que avalia a capacidade do software de operar sem falhas, mantendo o desempenho esperado, sob condições específicas e durante um período de tempo. Na ISO/IEC 25010, a confiabilidade inclui, entre outras subcaracterísticas, disponibilidade, tolerância a falhas e recuperabilidade. Por isso, além de medir disponibilidade e MTBF (tempo médio entre falhas), o teste também verifica como o sistema se recupera, com indicadores como o MTTR (tempo médio de recuperação).

- **Questão 29:** O que é teste de portabilidade?

  É um teste não funcional que verifica a capacidade e a facilidade de o software ser transferido, instalado, configurado e executado com sucesso em diferentes ambientes: sistemas operacionais, navegadores, dispositivos, resoluções de tela, bancos de dados ou provedores de nuvem. Na revisão de 2023 da ISO/IEC 25010, essa característica passou a se chamar "flexibilidade" (Flexibility).

- **Questão 30**: O que é teste de segurança?

  É um teste não funcional que busca vulnerabilidades e brechas no sistema para garantir confidencialidade, integridade e disponibilidade das informações, prevenindo acessos não autorizados, vazamento de dados e ataques como SQL Injection, Cross-Site Scripting (XSS) e falhas de autenticação. Tão importante quanto a autenticação é a autorização: verificar se um usuário autenticado consegue acessar o recurso de outro trocando um ID na requisição. Essa falha lidera o OWASP API Security Top 10 e é crítica em sistemas financeiros, como os que testei a maior parte da carreira.

**Parte 2: Automação de Testes de API (DummyJSON API)**

API sob Teste: https://dummyjson.com

Nesta questão você irá utilizar uma API pública para automatizar o fluxo de testes de produtos e carrinho de compras.

| **Ação**                  | **Método** | **Endpoint**   | **Exemplo completo**               |
|---------------------------|------------|----------------|------------------------------------|
| Cadastrar produto         | POST       | /products/add  | https://dummyjson.com/products/add |
| Consultar produto         | GET        | /products/{id} | https://dummyjson.com/products/1   |
| Criar carrinho de compras | POST       | /carts/add     | https://dummyjson.com/carts/add    |
| Consultar carrinho        | GET        | /carts/{id}    | https://dummyjson.com/carts/1      |
| Remover carrinho          | DELETE     | /carts/{id}    | https://dummyjson.com/carts/1      |

**Cenários de Teste Automatizados:**

- **1.** Cadastrar dois novos produtos: POST em /products/add enviando produtos distintos e validar Status 200/201 e obtenção dos IDs.

- **2.** Criar um carrinho com os produtos: POST em /carts/add enviando userId e os IDs dos produtos retornados na etapa anterior. Validar Status 200/201 e retorno do ID do carrinho.

- **3.** Consultar carrinho e validar os itens: GET em /carts/{id}. Validar retorno do carrinho e correspondência dos dados.

- **4.** Remover carrinho (opcional): DELETE em /carts/{id} para simular a lógica de exclusão (validando isDeleted: true).

**Parte 3: Automação de Testes Web (UI - Swag Labs / SauceDemo)**

Aplicação sob Teste: https://www.saucedemo.com/

Este teste cobre o fluxo principal de autenticação, adição de produtos e checkout E2E em um e-commerce interativo (isento de propagandas e instabilidades).

**Cenários de Teste a implementar:**

- Login com sucesso: Acessar a aplicação, realizar login com o usuário standard_user e senha secret_sauce. Validar o redirecionamento para a página de produtos.

- Adição de Produtos ao Carrinho: Selecionar pelo menos 2 produtos da lista, adicionar ao carrinho e validar o contador no ícone do carrinho.

- Fluxo de Checkout Completo:  
  • Navegar até a tela do carrinho.  
  • Avançar para Checkout.  
  • Preencher os dados de entrega (First Name, Last Name, Zip/Postal Code).  
  • Finalizar a compra e validar a mensagem de confirmação (ex: 'Thank you for your order!').

**Atenção:** Requisitos Técnicos: Estruturar o projeto com o padrão Page Object Model (POM), sem utilizar esperas fixas (sleeps) e com asserções limpas.

**Parte 4: Scripting - Validação de E-mails e Geração de CSV**

Crie um script (Python, JavaScript/Node.js ou Java) que receba uma lista de e-mails, valide a sintaxe de cada um (e opcionalmente verifique a existência do domínio via consulta DNS registros MX) e gere ao final um arquivo CSV (validacao_emails.csv).

**Estrutura Esperada do CSV:**

email,status,motivo  
teste@exemplo.com,Válido,  
invalido-email.com,Inválido,Sintaxe inválida  
usuario@dominio.inexistente12345.com,Inválido,Domínio não encontrado

**Parte 5: Teste de Performance com JMeter (BlazeDemo)**

Aplicação sob Teste: http://blazedemo.com/

**Requisitos do Teste:**

- Desenvolver os scripts no JMeter (.jmx) para dois cenários:  
  • Navegação e Busca de Voos (80% do tráfego).  
  • Reserva Completa de Voo (20% do tráfego).

- Parametrizar os dados via CSV e implementar correlação de dados dinâmicos.

- Executar o teste via linha de comando (modo não-GUI) e analisar o relatório HTML gerado, interpretando métricas como Tempo Médio de Resposta, Throughput, Percentis (P90/P95/P99) e Taxa de Erros.

**Parte 6: Engenharia de Requisitos & Modelagem de Cenários de Testes (PayPal em Vendas de Cursos)**

Nesta etapa você irá atuar na modelagem de testes a partir de uma História de Usuário (User Story) para a integração de um novo meio de pagamento.

**User Story (História de Usuário):**

**US-042:** Como um aluno interessado em adquirir cursos na plataforma de ensino online,  
Quero realizar o pagamento das minhas compras utilizando minha conta PayPal,  
Para que eu tenha uma opção de pagamento rápida, segura e sem a necessidade de digitar os dados do meu cartão diretamente no site.

**Critérios de Aceite (Acceptance Criteria):**

- Na tela de Checkout de um curso, deve ser exibida a opção 'PayPal' ao lado dos demais métodos de pagamento (Cartão de Crédito e Pix).

- Ao selecionar PayPal e clicar em 'Concluir Compra', o usuário deve ser redirecionado para o ambiente seguro do PayPal em uma nova janela/pop-up.

- Após autenticação e confirmação de pagamento no PayPal, o usuário deve ser redirecionado para a página de sucesso da plataforma com o status 'Pagamento Aprovado'.

- A liberação do acesso ao curso online deve ser imediata após a confirmação via webhook/IPN (Instant Payment Notification) do PayPal.

- Caso a transação seja recusada ou cancelada pelo usuário no PayPal, a plataforma deve redirecionar para a tela de Checkout exibindo uma mensagem amigável e mantendo os itens no carrinho.

- A transação deve registrar corretamente na plataforma os dados da compra: ID do pedido, ID da transação PayPal, valor, moeda (BRL) e data/hora.

**Tarefa para o Candidato:**

Com base na User Story e nos Critérios de Aceite acima, especifique a suíte de cenários de testes cobrindo os seguintes aspectos:

- Mapear pelo menos 5 a 8 cenários de testes fundamentais (Caminho Feliz, Fluxos de Exceção/Falha, Cancelamento, Concorrência e Notificação Assíncrona via Webhook/IPN).

- Apresentar os cenários de testes utilizando a sintaxe BDD / Gherkin (Dado/Quando/Então ou Given/When/Then).

- Indicar quais desses cenários você priorizaria para automatizar na pipeline de CI/CD e justificar a escolha.

**Resposta — Parte 6**

Os cenários abaixo cobrem os critérios de aceite da US-042 e os aspectos pedidos: caminho feliz (C01, C02), exceção e cancelamento (C03), notificação assíncrona via webhook/IPN (C04, C05, C06) e concorrência (C07). Incluí também um cenário de segurança que considero indispensável em pagamentos (C08). Os cenários marcados com @a-confirmar dependem de definição do PO, porque os critérios de aceite não cobrem esse comportamento.

\# language: pt

@us-042 @pagamento @paypal

Funcionalidade: Pagamento de cursos com PayPal

Como um aluno interessado em adquirir cursos na plataforma de ensino online

Quero realizar o pagamento das minhas compras utilizando minha conta PayPal

Para ter uma opção de pagamento rápida, segura e sem digitar os dados do cartão no site

Contexto:

Dado que o aluno está autenticado na plataforma

E possui o curso "Fundamentos de Testes" no carrinho, no valor de R\$ 199,90

@C01 @smoke @ui

Cenário: Opção PayPal exibida no checkout

Quando o aluno acessa a tela de checkout

Então deve ver as opções de pagamento "Cartão de Crédito", "Pix" e "PayPal"

@C02 @caminho-feliz @critico

Cenário: Pagamento aprovado e acesso liberado após confirmação do PayPal

Dado que o aluno selecionou "PayPal" no checkout

Quando clica em "Concluir Compra"

E autentica e confirma o pagamento no ambiente do PayPal

E a plataforma recebe do PayPal a notificação de pagamento confirmado

Então deve ser redirecionado para a página de sucesso com o status "Pagamento Aprovado"

E o acesso ao curso "Fundamentos de Testes" deve ser liberado imediatamente

E o pedido deve ser registrado com o ID do pedido, o ID da transação PayPal, o valor 199.90, a moeda "BRL" e a data/hora

@C03 @excecao @cancelamento

Esquema do Cenário: Pagamento não concluído no PayPal mantém o carrinho

Dado que o aluno selecionou "PayPal" e clicou em "Concluir Compra"

Quando a transação é \<situacao\> no PayPal

Então deve ser redirecionado para a tela de checkout

E deve ver uma mensagem amigável informando que o pagamento não foi concluído

E o curso "Fundamentos de Testes" deve continuar no carrinho

E o acesso ao curso não deve ser liberado

Exemplos:

\| situacao \|

\| recusada \|

\| cancelada pelo usuário \|

@C04 @webhook @idempotencia @critico

Cenário: Notificação de pagamento recebida em duplicidade

Dado que o pagamento da transação PayPal "PAY-123" já foi confirmado e o acesso já foi liberado

Quando a plataforma recebe novamente a notificação de pagamento confirmado da transação "PAY-123"

Então nenhum novo pedido ou registro de pagamento deve ser criado

E o acesso ao curso deve permanecer liberado uma única vez, sem duplicidade

@C05 @webhook @assincrono @critico

Cenário: Notificação do PayPal chega antes do retorno do aluno à plataforma

Dado que o aluno confirmou o pagamento no PayPal

E a notificação de pagamento confirmado chegou antes do redirecionamento do aluno

Quando o aluno é redirecionado para a plataforma

Então deve ver a página de sucesso com o status "Pagamento Aprovado"

E o acesso ao curso deve estar liberado

@C06 @webhook @assincrono @a-confirmar

Cenário: Aluno retorna com sucesso, mas a notificação do PayPal não chega

Dado que o aluno confirmou o pagamento no PayPal e foi redirecionado para a plataforma

Mas a notificação de pagamento confirmado não foi recebida

Então o acesso ao curso não deve ser liberado

E o pedido deve permanecer pendente de confirmação

\# A confirmar com o PO: o que a página de sucesso exibe nesse caso, e se a

\# plataforma deve consultar o status no PayPal depois de um prazo (reconciliação).

@C07 @concorrencia @critico

Cenário: Clique repetido em "Concluir Compra" não gera cobrança duplicada

Dado que o aluno selecionou "PayPal" no checkout

Quando clica em "Concluir Compra" duas vezes em sequência rápida

Então apenas um pedido deve ser criado

E apenas uma transação deve ser iniciada no PayPal

@C08 @seguranca @webhook @a-confirmar

Cenário: Notificação não autêntica é rejeitada

Dado que existe um pedido pendente para a transação PayPal "PAY-456"

Quando a plataforma recebe uma notificação de pagamento confirmado que não passa na verificação de autenticidade do PayPal

Então a notificação deve ser rejeitada

E o acesso ao curso não deve ser liberado

E o evento deve ser registrado para análise

**Priorização para a pipeline de CI/CD**

Critério: automatizar cada cenário na camada mais baixa possível e separar o que depende só do nosso código do que depende de um serviço externo. As regras de notificação são o maior risco (dinheiro e liberação de acesso) e ficam inteiramente do nosso lado, então podem ser testadas na API com notificações simuladas, de forma rápida e determinística.

- A cada Pull Request (gate): C04, C05 e C08 no nível de API, enviando notificações simuladas ao endpoint de webhook; e C03, validando o retorno ao checkout com o carrinho preservado e o acesso bloqueado.

- Na branch principal: C07, disparando requisições simultâneas e repetindo a execução, porque condições de corrida são probabilísticas; e C02 no nível de API, com o PayPal simulado.

- Agendado (diário ou antes de cada release): C02 de ponta a ponta no sandbox do PayPal e C01 na interface. Dependem de serviço externo e de UI, são mais lentos e sujeitos a instabilidades que não vêm do nosso código; num gate de PR, gerariam falsos negativos.

- C06: automatizar depois da definição do PO.

Simular o PayPal não substitui o teste com o serviço real: a simulação cobre os modos de falha difíceis de provocar no sandbox (duplicidade, ordem invertida, notificação ausente), e a validação de ponta a ponta continua no ciclo agendado. Esse cuidado vem da prática: na Jazz, investiguei transações processadas em duplicidade por causa de timeouts e eventos que não chegavam do parceiro. A correção foi confirmar o status na fonte da verdade antes de reprocessar, o mesmo raciocínio dos cenários C04 a C06.

**Pontos a esclarecer com o PO (Três Amigos)**

- Os critérios 3 e 4 podem entrar em conflito: o aluno vê "Pagamento Aprovado" ao retornar do PayPal, mas o acesso só é liberado após a notificação. O que a página exibe se a notificação ainda não chegou, e a plataforma deve consultar o status no PayPal após um prazo (C06)?

- "Liberação imediata" precisa de um prazo mensurável (por exemplo, em até X segundos após a notificação) para o critério ser testável.

- Comportamento quando o navegador bloqueia o pop-up ou quando o aluno fecha a janela do PayPal sem concluir.

- Regras de autenticidade da notificação (C08) e o que fazer se o valor confirmado pelo PayPal divergir do valor do pedido.

- Fora do escopo desta história, mas com impacto no acesso: estorno e contestação (chargeback) devem revogar o acesso ao curso?
