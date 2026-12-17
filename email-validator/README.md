# Parte 4: validador de e-mails

Lê um arquivo com um e-mail por linha, valida a sintaxe, consulta o domínio no DNS (registros MX) e grava `validacao_emails.csv` com o cabeçalho `email,status,motivo`, como no enunciado. É Java puro (JDK 21), sem dependência de execução. JUnit e AssertJ só entram nos testes.

## Como rodar

Na raiz do repositório:

```
mvn -pl email-validator package
java -jar email-validator/target/email-validator-1.0.0.jar email-validator/exemplos/emails.txt --saida email-validator/target/validacao_emails.csv
```

Ou, sem gerar o jar:

```
mvn -pl email-validator compile exec:java "-Dexec.args=email-validator/exemplos/emails.txt --saida email-validator/target/validacao_emails.csv"
```

Os dois comandos gravam o CSV em `email-validator/target/`, junto dos outros arquivos gerados pela build, para não deixar o arquivo solto na raiz; o `mvn clean` o apaga. Sem `--saida`, o CSV sai na pasta de onde o programa foi chamado, como se espera de uma ferramenta de linha de comando.

| Opção | Efeito |
|---|---|
| `--saida arquivo.csv` | caminho do CSV (padrão: `validacao_emails.csv` na pasta atual) |
| `--dns servidor` | consulta esse servidor DNS (ex.: `1.1.1.1`) em vez do configurado no sistema |
| `--sem-dns` | valida só a sintaxe |
| `--ajuda` | mostra o uso |

Linhas em branco e espaços nas bordas são ignorados. O arquivo de entrada precisa estar em UTF-8 (com ou sem BOM).

Códigos de saída do `java -jar`: 0 para sucesso, 1 para erro de leitura ou gravação de arquivo e 2 para erro de uso. Pelo Maven no Windows, qualquer erro sai como 1, porque o `mvn.cmd` converte o código.

## Resultado

O CSV sai em UTF-8 sem BOM, com CRLF no fim de cada linha e aspas quando o campo tem vírgula, aspas ou quebra de linha (RFC 4180). `exemplos/resultado-exemplo.csv` é a saída real de `exemplos/emails.txt`, gerada em 16/12/2026 com o DNS do sistema.

| Status | Motivo | Quando |
|---|---|---|
| Válido | (vazio) | sintaxe válida e o domínio recebe e-mail |
| Válido | Domínio não consultado | sintaxe válida, com `--sem-dns` |
| Inválido | Sintaxe inválida: *detalhe* | a sintaxe falhou; o DNS nem é consultado |
| Inválido | Domínio não encontrado | o DNS respondeu que o nome não existe (NXDOMAIN) |
| Inválido | Domínio não aceita e-mails (MX nulo) | o domínio publica MX `0 .` (RFC 7505), como o `example.com` |
| Inválido | Domínio sem registro MX, A ou AAAA | o nome existe, mas não tem como receber e-mail |
| Não verificado | Falha na consulta DNS: *detalhe* | timeout ou servidor indisponível |

As três linhas do exemplo do enunciado saem iguais, com uma diferença: o motivo da sintaxe traz o detalhe (`Sintaxe inválida: falta o @`). Com isso, quem lê o CSV sabe o que corrigir.

## Decisões

- **Sintaxe pragmática, não a RFC 5322 completa.** As regras:
  - um único `@`;
  - parte local entre 1 e 64 caracteres, só com letras, dígitos e ``!#$%&'*+/=?^_`{|}~.-``;
  - domínio com até 253 caracteres e rótulos de 1 a 63 caracteres, com letras, dígitos e hífen, sem hífen nas pontas;
  - TLD só com letras, de 2 ou mais;
  - nenhum ponto no início, no fim ou repetido;
  - endereço inteiro com até 254 caracteres.

  Ficam de fora, de propósito, três formatos que a RFC aceita mas que quase nenhum cadastro aceita: parte local entre aspas (`"com,virgula"@exemplo.com` sai como inválido), domínio como IP literal e domínios internacionalizados.
- **Sem MX, vale A ou AAAA.** Pela RFC 5321, o endereço do próprio domínio funciona como MX implícito.
- **Falha de DNS não invalida o e-mail.** Timeout ou servidor fora do ar não provam que o domínio não existe. Nesses casos o e-mail sai como "Não verificado", e só NXDOMAIN vira "Domínio não encontrado".
- **DNS pelo JNDI do próprio JDK** (`com.sun.jndi.dns.DnsContextFactory`), sem biblioteca externa. A consulta de cada domínio é guardada durante a execução. As falhas não são guardadas, para que a próxima ocorrência do domínio tente de novo.
- **O verificador de DNS é uma interface.** Nos testes, ele é trocado por respostas fixas, e a suíte padrão não depende de rede.

## Testes

```
mvn -pl email-validator test
```

São 62 testes sem rede, que cobrem a sintaxe (com testes parametrizados para cada regra e para os limites de tamanho), a classificação, o CSV, o cache e a linha de comando de ponta a ponta. A linha de comando roda com arquivos temporários e DNS falso. Os testes com DNS real têm a tag `rede` e ficam fora da execução padrão:

```
mvn -pl email-validator test -Dgroups=rede -DexcludedGroups=nenhum
```

## Comportamentos observados

Medido em 16/12/2026, no JDK 21, na rede de casa:

- **O roteador demora cerca de 3 s para responder NXDOMAIN.** Os domínios que existem respondem em menos de 50 ms. Com espera de 2 s, o JNDI perdia a resposta, e `dominio.inexistente12345.com` saía como "Não verificado". Por isso a espera inicial é de 5 s, com 2 tentativas. Mesmo assim, em uma de seis execuções dos testes de rede, o roteador não respondeu em 15 s, e o domínio saiu como "Não verificado", como previsto. Com `--dns 1.1.1.1`, o NXDOMAIN voltou em menos de 50 ms.
- **A propriedade `com.sun.jndi.dns.timeout.retries` conta tentativas, não repetições.** Com 0, a consulta falha sem ir à rede, e cada tentativa espera o dobro da anterior. Contra um servidor que não responde, a espera foi de 1 s com 1 tentativa, 3 s com 2 e 7 s com 3. Com a configuração adotada, o pior caso é 15 s por domínio. Para listas grandes sem rede, use `--sem-dns`.
- **Alguns provedores reescrevem NXDOMAIN** e devolvem um endereço próprio. Nesse caso, um domínio inexistente passaria como válido. Isso não foi observado aqui, mas é o motivo da opção `--dns`.
- **Acentos no console.** No terminal, o resumo sai com os acentos corretos. Com a saída redirecionada para um arquivo ou pipe, o Java usa a codificação nativa do Windows (Cp1252). Para gravar em UTF-8, use `java -Dstdout.encoding=UTF-8 -jar ...`. O CSV sai sempre em UTF-8.
