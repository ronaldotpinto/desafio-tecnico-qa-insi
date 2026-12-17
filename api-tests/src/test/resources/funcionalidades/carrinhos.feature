# language: pt
@carrinhos
Funcionalidade: Carrinhos
  Criação, consulta e remoção de carrinhos com produtos e carrinhos que
  existem na API, o que permite conferir a correspondência dos dados.

  Cenário: Carrinho com produtos do catálogo devolve os itens correspondentes
    Quando eu crio um carrinho para o usuário 1 com os produtos:
      | produto | quantidade |
      | 1       | 2          |
      | 2       | 1          |
    Então o carrinho é criado com um id para o usuário 1
    E cada item tem o título e o preço do produto e a quantidade pedida
    E os totais do carrinho batem com os itens

  @contrato
  Cenário: Consultar um carrinho existente
    Quando eu consulto o carrinho 1
    Então a resposta segue o contrato de carrinho
    E os totais do carrinho batem com os itens

  @enunciado
  Cenário: Remover um carrinho existente
    Quando eu removo o carrinho 1
    Então a API confirma a remoção do carrinho 1 com a data da remoção
