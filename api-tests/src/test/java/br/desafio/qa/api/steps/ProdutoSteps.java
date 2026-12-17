package br.desafio.qa.api.steps;

import br.desafio.qa.api.client.ProdutoClient;
import br.desafio.qa.api.data.ProdutoFactory;
import br.desafio.qa.api.model.NovoProduto;
import br.desafio.qa.api.model.Produto;
import io.cucumber.java.ParameterType;
import io.cucumber.java.pt.Dado;
import io.cucumber.java.pt.Entao;
import io.cucumber.java.pt.Quando;

import static io.restassured.module.jsv.JsonSchemaValidator.matchesJsonSchemaInClasspath;
import static org.assertj.core.api.Assertions.assertThat;

/** Passos de produto. O detalhe HTTP fica no ProdutoClient (Service Object). */
public class ProdutoSteps {

    private final ProdutoClient produtos = new ProdutoClient();
    private final ContextoDoCenario contexto;

    public ProdutoSteps(ContextoDoCenario contexto) {
        this.contexto = contexto;
    }

    /** Os nomes usados nas funcionalidades viram produtos da ProdutoFactory, com título único. */
    @ParameterType("notebook|mouse")
    public NovoProduto produto(String nome) {
        return switch (nome) {
            case "notebook" -> ProdutoFactory.notebook();
            case "mouse" -> ProdutoFactory.mouse();
            default -> throw new IllegalArgumentException("Produto sem modelo na ProdutoFactory: " + nome);
        };
    }

    @Dado("que eu cadastrei os produtos {produto} e {produto}")
    public void queEuCadastreiOsProdutos(NovoProduto primeiro, NovoProduto segundo) {
        euCadastroOsProdutos(primeiro, segundo);
        osCadastrosSaoAceitos();
    }

    @Dado("que o catálogo tem um total conhecido de produtos")
    public void queOCatalogoTemUmTotalConhecido() {
        contexto.registrarTotalDoCatalogo(produtos.totalCadastrado());
    }

    @Quando("eu cadastro o produto {produto}")
    public void euCadastroOProduto(NovoProduto produto) {
        contexto.registrarCadastro(produto, produtos.cadastrar(produto));
    }

    @Quando("eu cadastro os produtos {produto} e {produto}")
    public void euCadastroOsProdutos(NovoProduto primeiro, NovoProduto segundo) {
        euCadastroOProduto(primeiro);
        euCadastroOProduto(segundo);
    }

    @Quando("eu consulto o produto {int}")
    public void euConsultoOProduto(int id) {
        contexto.registrarResposta(produtos.consultar(id));
    }

    @Entao("o cadastro é aceito com status 200 ou 201")
    @Entao("os dois cadastros são aceitos com status 200 ou 201")
    public void osCadastrosSaoAceitos() {
        for (ContextoDoCenario.Cadastro cadastro : contexto.cadastros()) {
            cadastro.resposta().then().statusCode(StatusEsperado.CRIADO);
        }
    }

    @Entao("o produto devolvido tem um id e os dados enviados")
    public void oProdutoDevolvidoTemUmIdEOsDadosEnviados() {
        ContextoDoCenario.Cadastro cadastro = contexto.cadastros().getLast();
        Produto devolvido = cadastro.resposta().as(Produto.class);

        assertThat(devolvido.id()).isNotNull().isPositive();
        assertThat(devolvido.title()).isEqualTo(cadastro.enviado().title());
        assertThat(devolvido.price()).isEqualByComparingTo(cadastro.enviado().price());
    }

    @Entao("cada produto recebe um id")
    public void cadaProdutoRecebeUmId() {
        for (ContextoDoCenario.Cadastro cadastro : contexto.cadastros()) {
            assertThat(cadastro.resposta().as(Produto.class).id())
                    .as("id do produto %s", cadastro.enviado().title())
                    .isNotNull().isPositive();
        }
        // Os ids não são comparados entre si: a API simula o cadastro e devolve
        // "total + 1" nos dois (ver a funcionalidade de produtos).
    }

    @Entao("a resposta segue o contrato de produto")
    public void aRespostaSegueOContratoDeProduto() {
        contexto.ultimaResposta().then()
                .statusCode(200)
                .body(matchesJsonSchemaInClasspath("schemas/produto.json"));
    }

    @Entao("o produto tem título e preço maior que zero")
    public void oProdutoTemTituloEPreco() {
        Produto produto = contexto.ultimaResposta().as(Produto.class);

        assertThat(produto.title()).isNotBlank();
        assertThat(produto.price()).isPositive();
    }

    @Entao("o produto recebe o id igual ao total do catálogo mais 1")
    public void oProdutoRecebeOProximoId() {
        Produto devolvido = contexto.cadastros().getLast().resposta().as(Produto.class);

        assertThat(devolvido.id())
                .as("id simulado = total de produtos + 1")
                .isEqualTo(contexto.totalDoCatalogo() + 1);
    }

    @Entao("a consulta desse id responde que o produto não existe")
    public void aConsultaDesseIdRespondeQueOProdutoNaoExiste() {
        int id = contexto.cadastros().getLast().resposta().as(Produto.class).id();
        euConsultoOProduto(id);

        RespostaSteps.exigirNaoEncontrado(contexto.ultimaResposta(), "Product with id '" + id + "' not found");
    }
}
