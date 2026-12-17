# Parte 2: testes de API na DummyJSON

Cenários da API pública [DummyJSON](https://dummyjson.com) escritos em Gherkin, em português, e executados pelo Cucumber, com REST Assured e AssertJ, no padrão Service Object. Seguem o fluxo do enunciado: cadastrar dois produtos, criar um carrinho com eles, consultar o carrinho e, como etapa opcional, removê-lo.

Por que esta parte usa Gherkin e a Parte 3 não: ver [Duas formas de escrever os testes](../README.md#duas-formas-de-escrever-os-testes).

## Como rodar

Na raiz do repositório:

```
mvn -pl api-tests test
```

- **Só uma parte dos cenários**, por tag: `mvn -pl api-tests test "-Dcucumber.filter.tags=@caracterizacao"`. Os outros cenários aparecem como ignorados.
- **Relatório HTML** em `api-tests/target/cucumber/relatorio.html`, com cada passo. Num cenário que falha, a última resposta da API vai anexada.
- **URL base:** pode ser trocada por `-Dapi.baseUrl=...` ou pela variável de ambiente `API_BASE_URL`.

## Organização

| Onde | O quê |
|---|---|
| `src/test/resources/funcionalidades` | As funcionalidades em Gherkin |
| `steps` | As definições dos passos e o `ContextoDoCenario`, que guarda o estado de cada cenário |
| `client` | Os Service Objects: `ProdutoClient`, `CarrinhoClient` e o `BaseClient` |
| `data`, `model` e `resources/schemas` | A massa de dados, os records das requisições e respostas e os JSON Schemas |
| `FuncionalidadesTest` | A suíte do JUnit Platform que entrega as funcionalidades ao Cucumber, porque o Surefire não encontra arquivos `.feature` sozinho |

## O que os cenários cobrem

| Funcionalidade | Cenários |
|---|---|
| [Carrinho com produtos recém-cadastrados](src/test/resources/funcionalidades/fluxo-do-enunciado.feature) | O fluxo do enunciado: cadastrar dois produtos, criar o carrinho com eles e consultar o carrinho criado. |
| [Produtos](src/test/resources/funcionalidades/produtos.feature) | Cadastro aceito com 200 ou 201, com id e os dados enviados; consulta segue o contrato; produto cadastrado não é guardado. |
| [Carrinhos](src/test/resources/funcionalidades/carrinhos.feature) | Carrinho com produtos do catálogo devolve os itens e os totais certos; consulta segue o contrato; remoção devolve `isDeleted: true` e a data. |
| [Consulta de recurso inexistente](src/test/resources/funcionalidades/recurso-inexistente.feature) | Produto e carrinho inexistentes respondem 404 com a mensagem exata, num Esquema do Cenário. |

São 11 cenários, verdes em 17/12/2026. As tags marcam só o que atravessa as funcionalidades, já que a área de cada cenário é o próprio arquivo: `@enunciado` marca os cenários pedidos no enunciado, `@caracterizacao` os que afirmam um comportamento da API diferente do esperado, e `@contrato` os que validam o JSON Schema.

## Decisões

- **Cada cenário monta o próprio estado.** Os passos "Dado" garantem a pré-condição (por exemplo, "Dado que eu cadastrei os produtos notebook e mouse"), e o estado vive no `ContextoDoCenario`, criado de novo a cada cenário pelo PicoContainer. Antes da conversão, o fluxo do enunciado eram três testes JUnit que dependiam da ordem de execução.
- **Passos em linguagem de negócio.** O caminho e o método HTTP ficam nos Service Objects. O status só aparece no texto quando ele é a regra testada: o 200 ou 201 da criação, que o enunciado pede, e o 404 do recurso inexistente.
- **Recursos do Gherkin usados onde ajudam:** tabela de dados para os itens do carrinho, Esquema do Cenário com Exemplos para a regra do 404, e um tipo de parâmetro (`{produto}`) que transforma "notebook" e "mouse" em produtos da `ProdutoFactory`.
- **Service Object.** `ProdutoClient` e `CarrinhoClient` escondem os endpoints. O `BaseClient` concentra a URL base, o JSON e o log completo da requisição e da resposta quando uma validação do REST Assured falha.
- **Massa de dados** com Object Mother (`ProdutoFactory.notebook()`, `mouse()`) e Builder (`ProdutoFactory.umProduto().comPreco(...)`), com título único em cada produto.
- **Contrato** validado com JSON Schema (`schemas/produto.json` e `schemas/carrinho.json`).
- **Cenários de caracterização.** Onde a API só simula a gravação, o cenário afirma o comportamento real (carrinho sem itens, 404 na consulta), e a descrição da funcionalidade explica o porquê. A correspondência dos itens e a remoção são conferidas com produtos e carrinho que existem.

**Conferido em 17/12/2026:**
- uma mensagem esperada errada fez o cenário falhar mostrando o esperado e o recebido, e o relatório HTML trouxe a resposta da API anexada;
- um passo sem definição quebrou o build, em vez de ser ignorado;
- um campo obrigatório inexistente no schema fez o cenário de contrato falhar com `missing: ["campoInexistente"]`;
- o relatório de passos não usados do Cucumber apontou zero definições sem uso.

## Achados

### As gravações são simuladas

A [documentação de produtos](https://dummyjson.com/docs/products) e a [de carrinhos](https://dummyjson.com/docs/carts) avisam que POST, PUT/PATCH e DELETE são simulados. O código-fonte confirma ([commit `3d78fed`](https://github.com/Ovi/DummyJSON/tree/3d78fed5f35b7f1087db1c162edc412f2a736722)), e a execução também:

- **O id novo é o tamanho da coleção mais 1** ([`resource.js`, linha 52](https://github.com/Ovi/DummyJSON/blob/3d78fed5f35b7f1087db1c162edc412f2a736722/src/helpers/resource.js#L52)). Dois produtos cadastrados em sequência recebem o mesmo id, 195, e `GET /products/195` responde 404.
- **O carrinho ignora, sem erro, os produtos que não existem** ([`cart.js`, linhas 51 e 52](https://github.com/Ovi/DummyJSON/blob/3d78fed5f35b7f1087db1c162edc412f2a736722/src/controllers/cart.js#L51-L52)). O carrinho criado com os dois produtos novos volta com `products: []` e `total: 0`.
- **O carrinho criado não pode ser consultado.** `GET /carts/{id}` responde 404 com `Cart with id '209' not found`.

Por isso o fluxo do enunciado não consegue conferir a correspondência dos itens com os produtos cadastrados. Essa conferência é feita com os produtos 1 e 2, que existem: o título e o preço do item são os do produto, o total do item é o preço vezes a quantidade, e o total do carrinho é a soma dos itens.

### O desconto muda de nome e de precisão

| Endpoint | Campo do item | Exemplo | Desconto do carrinho |
|---|---|---|---|
| `POST /carts/add` | `discountedPrice`, inteiro | 9 para 9,99 com 10,48% | `discountedTotal` 42, inteiro |
| `GET /carts/1` | `discountedTotal`, com centavos | 105,41 | `discountedTotal` 11510,81 |

O `POST` arredonda o valor com desconto para inteiro ([`cart.js`, linha 58](https://github.com/Ovi/DummyJSON/blob/3d78fed5f35b7f1087db1c162edc412f2a736722/src/controllers/cart.js#L58)), e os carrinhos guardados trazem outro campo, com centavos. Um cliente que leia o mesmo campo nos dois endpoints quebra ou perde centavos. Nenhum cenário cobre isso ainda.

## Próximos passos

- Um cenário de caracterização para a diferença do desconto, ou um contrato por endpoint, quando o comportamento esperado for definido.
