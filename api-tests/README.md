# Parte 2: testes de API na DummyJSON

Testes da API pública [DummyJSON](https://dummyjson.com), com REST Assured, JUnit e AssertJ, no padrão Service Object. Seguem o fluxo do enunciado: cadastrar dois produtos, criar um carrinho com eles, consultar o carrinho e, como etapa opcional, removê-lo.

## Como rodar

Na raiz do repositório:

```
mvn -pl api-tests test
```

A URL base pode ser trocada por `-Dapi.baseUrl=...` ou pela variável de ambiente `API_BASE_URL`. Os relatórios ficam em `api-tests/target/surefire-reports`.

## O que os testes cobrem

| Classe | Testes |
|---|---|
| `CarrinhoFluxoTest` | O fluxo do enunciado, em ordem: cadastrar dois produtos, criar o carrinho com os ids devolvidos e consultar o carrinho criado. |
| `CarrinhoTest` | Carrinho com produtos que existem devolve os itens e os totais certos; consulta de carrinho existente respeita o contrato, e os totais batem; remoção devolve `isDeleted: true`; carrinho inexistente responde 404. |
| `ProdutoTest` | Cadastro devolve 200 ou 201, um id e os dados enviados; consulta respeita o contrato; produto inexistente responde 404; produto cadastrado não é persistido. |

São 11 testes, verdes em 17/12/2026.

## Decisões

- **Service Object.** `ProdutoClient` e `CarrinhoClient` escondem os endpoints. O `BaseClient` concentra a URL base, o JSON e o log completo da requisição e da resposta, que só aparece quando uma validação falha.
- **Massa de dados** com Object Mother (`ProdutoFactory.notebook()`, `mouse()`) e Builder (`ProdutoFactory.umProduto().comPreco(...)`).
- **Contrato** validado com JSON Schema (`schemas/produto.json` e `schemas/carrinho.json`). Para confirmar que a validação não passa à toa, um campo obrigatório inexistente foi posto no schema, e o teste falhou.
- **O fluxo do enunciado** fica em `CarrinhoFluxoTest`, com os passos em ordem. Se um passo falha, os seguintes são ignorados (`assumeTrue`), em vez de falharem com um erro enganoso.
- **Testes de caracterização.** Onde a API só simula a gravação, o teste afirma o comportamento real (carrinho sem itens, 404 na consulta), e a mensagem da asserção diz o porquê. A correspondência dos itens e o DELETE são validados em `CarrinhoTest`, com produtos e carrinho que existem.
- **Status 200 ou 201** aceitos na criação, como diz o enunciado. A API responde 201.

## Achados

### As gravações são simuladas

A [documentação de produtos](https://dummyjson.com/docs/products) e a [de carrinhos](https://dummyjson.com/docs/carts) avisam que POST, PUT/PATCH e DELETE são simulados. O código-fonte confirma ([commit `3d78fed`](https://github.com/Ovi/DummyJSON/tree/3d78fed5f35b7f1087db1c162edc412f2a736722)), e a execução também:

- **O id novo é o tamanho da coleção mais 1** ([`resource.js`, linha 52](https://github.com/Ovi/DummyJSON/blob/3d78fed5f35b7f1087db1c162edc412f2a736722/src/helpers/resource.js#L52)). Dois produtos cadastrados em sequência recebem o mesmo id, 195, e `GET /products/195` responde 404.
- **O carrinho ignora, sem erro, os produtos que não existem** ([`cart.js`, linhas 51 e 52](https://github.com/Ovi/DummyJSON/blob/3d78fed5f35b7f1087db1c162edc412f2a736722/src/controllers/cart.js#L51-L52)). O carrinho criado com os dois produtos novos volta com `products: []` e `total: 0`.
- **O carrinho criado não pode ser consultado.** `GET /carts/{id}` responde 404 com `Cart with id '209' not found`.

Por isso o fluxo do enunciado não consegue validar a correspondência dos itens com os produtos cadastrados. Essa validação é feita com os produtos 1 e 2, que existem: o preço do item é o do produto, o total do item é o preço vezes a quantidade, e o total do carrinho é a soma dos itens.

### O desconto muda de nome e de precisão

| Endpoint | Campo do item | Exemplo | Desconto do carrinho |
|---|---|---|---|
| `POST /carts/add` | `discountedPrice`, inteiro | 9 para 9,99 com 10,48% | `discountedTotal` 42, inteiro |
| `GET /carts/1` | `discountedTotal`, com centavos | 105,41 | `discountedTotal` 11510,81 |

O `POST` arredonda o valor com desconto para inteiro ([`cart.js`, linha 58](https://github.com/Ovi/DummyJSON/blob/3d78fed5f35b7f1087db1c162edc412f2a736722/src/controllers/cart.js#L58)), e os carrinhos guardados trazem outro campo, com centavos. Um cliente que leia o mesmo campo nos dois endpoints quebra ou perde centavos. Nenhum teste cobre isso ainda.

## Próximos passos

- Um teste de caracterização para a diferença do desconto, ou um contrato por endpoint, quando o comportamento esperado for definido.
