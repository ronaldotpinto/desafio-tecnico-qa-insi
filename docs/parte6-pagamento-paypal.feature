# language: pt
@us-042 @pagamento @paypal
Funcionalidade: Pagamento de cursos com PayPal
  Como um aluno interessado em adquirir cursos na plataforma de ensino online
  Quero realizar o pagamento das minhas compras utilizando minha conta PayPal
  Para ter uma opção de pagamento rápida, segura e sem digitar os dados do cartão no site

  Contexto:
    Dado que o aluno está autenticado na plataforma
    E possui o curso "Fundamentos de Testes" no carrinho, no valor de R$ 199,90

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
    Quando a transação é <situacao> no PayPal
    Então deve ser redirecionado para a tela de checkout
    E deve ver uma mensagem amigável informando que o pagamento não foi concluído
    E o curso "Fundamentos de Testes" deve continuar no carrinho
    E o acesso ao curso não deve ser liberado

    Exemplos:
      | situacao                  |
      | recusada                  |
      | cancelada pelo usuário    |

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
    # A confirmar com o PO: o que a página de sucesso exibe nesse caso, e se a
    # plataforma deve consultar o status no PayPal depois de um prazo (reconciliação).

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

