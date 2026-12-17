# language: pt
@produtos
Funcionalidade: Produtos
  Cadastro e consulta de produtos.

  Cenário: Cadastrar um produto
    Quando eu cadastro o produto notebook
    Então o cadastro é aceito com status 200 ou 201
    E o produto devolvido tem um id e os dados enviados

  @contrato
  Cenário: Consultar um produto do catálogo
    Quando eu consulto o produto 1
    Então a resposta segue o contrato de produto
    E o produto tem título e preço maior que zero

  @caracterizacao
  Cenário: Produto cadastrado não é guardado
    O cadastro é simulado: o id devolvido é o total do catálogo mais 1, e a
    consulta desse id responde 404. Se este cenário falhar, a API mudou de
    comportamento e o README precisa ser revisto.

    Dado que o catálogo tem um total conhecido de produtos
    Quando eu cadastro o produto mouse
    Então o produto recebe o id igual ao total do catálogo mais 1
    Mas a consulta desse id responde que o produto não existe
