# language: pt
@recurso-inexistente
Funcionalidade: Consulta de recurso inexistente
  Produto e carrinho seguem a mesma regra quando o id não existe.

  Esquema do Cenário: Consultar <recurso> que não existe
    Quando eu consulto o <recurso> 999999
    Então a API responde 404 com a mensagem "<mensagem>"

    Exemplos:
      | recurso  | mensagem                           |
      | produto  | Product with id '999999' not found |
      | carrinho | Cart with id '999999' not found    |
