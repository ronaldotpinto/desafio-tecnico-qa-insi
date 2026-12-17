package br.desafio.qa.api.steps;

import br.desafio.qa.api.client.CarrinhoClient;
import br.desafio.qa.api.client.ProdutoClient;
import br.desafio.qa.api.model.Carrinho;
import br.desafio.qa.api.model.ItemCarrinho;
import br.desafio.qa.api.model.ItemNovoCarrinho;
import br.desafio.qa.api.model.NovoCarrinho;
import br.desafio.qa.api.model.Produto;
import io.cucumber.java.DataTableType;
import io.cucumber.java.pt.Dado;
import io.cucumber.java.pt.Entao;
import io.cucumber.java.pt.Quando;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

import static io.restassured.module.jsv.JsonSchemaValidator.matchesJsonSchemaInClasspath;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.within;

/** Passos de carrinho. O detalhe HTTP fica no CarrinhoClient (Service Object). */
public class CarrinhoSteps {

    private static final BigDecimal TOLERANCIA = new BigDecimal("0.05");

    private final CarrinhoClient carrinhos = new CarrinhoClient();
    private final ProdutoClient produtos = new ProdutoClient();
    private final ContextoDoCenario contexto;

    public CarrinhoSteps(ContextoDoCenario contexto) {
        this.contexto = contexto;
    }

    /** Cada linha da tabela "| produto | quantidade |" vira um item do carrinho. */
    @DataTableType
    public ItemNovoCarrinho itemDoCarrinho(Map<String, String> linha) {
        return new ItemNovoCarrinho(
                Integer.parseInt(linha.get("produto")),
                Integer.parseInt(linha.get("quantidade")));
    }

    @Dado("que eu criei um carrinho para o usuário {int} com os produtos cadastrados")
    public void queEuCrieiUmCarrinhoComOsProdutosCadastrados(int usuario) {
        euCrioUmCarrinhoComOsProdutosCadastrados(usuario);
        oCarrinhoECriadoParaOUsuario(usuario);
    }

    @Quando("eu crio um carrinho para o usuário {int} com os produtos:")
    public void euCrioUmCarrinhoComOsProdutos(int usuario, List<ItemNovoCarrinho> itens) {
        criar(usuario, itens);
    }

    @Quando("eu crio um carrinho para o usuário {int} com os produtos cadastrados")
    public void euCrioUmCarrinhoComOsProdutosCadastrados(int usuario) {
        List<ItemNovoCarrinho> itens = contexto.cadastros().stream()
                .map(cadastro -> new ItemNovoCarrinho(cadastro.resposta().as(Produto.class).id(), 1))
                .toList();
        criar(usuario, itens);
    }

    @Quando("eu consulto o carrinho {int}")
    public void euConsultoOCarrinho(int id) {
        contexto.registrarResposta(carrinhos.consultar(id));
    }

    @Quando("eu consulto o carrinho criado")
    public void euConsultoOCarrinhoCriado() {
        euConsultoOCarrinho(contexto.idDoCarrinhoCriado());
    }

    @Quando("eu removo o carrinho {int}")
    public void euRemovoOCarrinho(int id) {
        contexto.registrarResposta(carrinhos.remover(id));
    }

    @Entao("o carrinho é criado com um id para o usuário {int}")
    public void oCarrinhoECriadoParaOUsuario(int usuario) {
        Carrinho carrinho = contexto.ultimaResposta().then()
                .statusCode(StatusEsperado.CRIADO)
                .extract().as(Carrinho.class);

        assertThat(carrinho.id()).isNotNull().isPositive();
        assertThat(carrinho.userId()).isEqualTo(usuario);
        contexto.registrarCarrinhoCriado(carrinho.id());
    }

    @Entao("o carrinho volta sem itens")
    public void oCarrinhoVoltaSemItens() {
        Carrinho carrinho = carrinhoDaResposta();

        assertThat(carrinho.products())
                .as("a API ignora ids de produtos que não existem no catálogo")
                .isEmpty();
        assertThat(carrinho.totalProducts()).isZero();
    }

    @Entao("cada item tem o título e o preço do produto e a quantidade pedida")
    public void cadaItemCorrespondeAoProduto() {
        Carrinho carrinho = carrinhoDaResposta();
        Map<Integer, Integer> quantidades = contexto.itensPedidos().stream()
                .collect(Collectors.toMap(ItemNovoCarrinho::id, ItemNovoCarrinho::quantity));

        assertThat(carrinho.products()).extracting(ItemCarrinho::id)
                .containsExactlyInAnyOrderElementsOf(quantidades.keySet());

        Map<Integer, Produto> doCatalogo = quantidades.keySet().stream()
                .collect(Collectors.toMap(Function.identity(), this::produtoDoCatalogo));
        for (ItemCarrinho item : carrinho.products()) {
            Produto esperado = doCatalogo.get(item.id());
            assertThat(item.title()).as("título do item %s", item.id()).isEqualTo(esperado.title());
            assertThat(item.price()).as("preço do item %s", item.id()).isEqualByComparingTo(esperado.price());
            assertThat(item.quantity()).as("quantidade do item %s", item.id()).isEqualTo(quantidades.get(item.id()));
        }
    }

    @Entao("os totais do carrinho batem com os itens")
    public void osTotaisBatemComOsItens() {
        Carrinho carrinho = carrinhoDaResposta();
        List<ItemCarrinho> itens = carrinho.products();

        assertThat(carrinho.totalProducts()).isEqualTo(itens.size());
        assertThat(carrinho.totalQuantity())
                .isEqualTo(itens.stream().mapToInt(ItemCarrinho::quantity).sum());
        for (ItemCarrinho item : itens) {
            BigDecimal esperado = item.price().multiply(BigDecimal.valueOf(item.quantity()));
            assertThat(item.total()).as("total do item %s", item.id())
                    .isCloseTo(esperado, within(TOLERANCIA));
        }
        BigDecimal somaDosItens = itens.stream().map(ItemCarrinho::total)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        assertThat(carrinho.total()).isCloseTo(somaDosItens, within(TOLERANCIA));
    }

    @Entao("a resposta segue o contrato de carrinho")
    public void aRespostaSegueOContratoDeCarrinho() {
        contexto.ultimaResposta().then()
                .statusCode(200)
                .body(matchesJsonSchemaInClasspath("schemas/carrinho.json"));
    }

    @Entao("a API confirma a remoção do carrinho {int} com a data da remoção")
    public void aApiConfirmaARemocao(int id) {
        Carrinho removido = contexto.ultimaResposta().then()
                .statusCode(200)
                .extract().as(Carrinho.class);

        assertThat(removido.id()).isEqualTo(id);
        assertThat(removido.isDeleted()).isTrue();
        // A API devolve a data em ISO 8601, em UTC (ex.: 2026-12-17T15:14:20.492Z).
        assertThatCode(() -> Instant.parse(removido.deletedOn()))
                .as("deletedOn é uma data ISO 8601: %s", removido.deletedOn())
                .doesNotThrowAnyException();
    }

    @Entao("a API responde que o carrinho criado não existe")
    public void aApiRespondeQueOCarrinhoCriadoNaoExiste() {
        int id = contexto.idDoCarrinhoCriado();
        RespostaSteps.exigirNaoEncontrado(contexto.ultimaResposta(), "Cart with id '" + id + "' not found");
    }

    private void criar(int usuario, List<ItemNovoCarrinho> itens) {
        contexto.registrarItensPedidos(itens);
        contexto.registrarResposta(carrinhos.criar(new NovoCarrinho(usuario, itens)));
    }

    private Carrinho carrinhoDaResposta() {
        return contexto.ultimaResposta().as(Carrinho.class);
    }

    private Produto produtoDoCatalogo(int id) {
        return produtos.consultar(id).then().statusCode(200).extract().as(Produto.class);
    }
}
