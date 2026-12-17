# language: pt
@enunciado
Funcionalidade: Carrinho com produtos recém-cadastrados
  Fluxo pedido no enunciado: cadastrar dois produtos, criar um carrinho com
  eles e consultar o carrinho.

  A DummyJSON só simula as gravações. Os produtos novos não entram no
  catálogo, então o carrinho os ignora e volta sem itens, e o carrinho criado
  também não pode ser consultado. A correspondência dos itens é conferida na
  funcionalidade de carrinhos, com produtos que existem.

  Cenário: Cadastrar dois produtos
    Quando eu cadastro os produtos notebook e mouse
    Então os dois cadastros são aceitos com status 200 ou 201
    E cada produto recebe um id

  @caracterizacao
  Cenário: Criar um carrinho com os produtos cadastrados
    Dado que eu cadastrei os produtos notebook e mouse
    Quando eu crio um carrinho para o usuário 1 com os produtos cadastrados
    Então o carrinho é criado com um id para o usuário 1
    Mas o carrinho volta sem itens

  @caracterizacao
  Cenário: Consultar o carrinho criado
    Dado que eu cadastrei os produtos notebook e mouse
    E que eu criei um carrinho para o usuário 1 com os produtos cadastrados
    Quando eu consulto o carrinho criado
    Então a API responde que o carrinho criado não existe
