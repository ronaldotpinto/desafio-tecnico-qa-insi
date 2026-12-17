package br.desafio.qa.api.data;

import br.desafio.qa.api.model.NovoProduto;

import java.math.BigDecimal;
import java.util.UUID;

/**
 * Massa de dados: Object Mother (produtos prontos) + Builder (variações).
 * Cada produto recebe um título único para os testes não dependerem uns dos outros.
 */
public final class ProdutoFactory {

    private ProdutoFactory() {
    }

    public static NovoProduto notebook() {
        return umProduto()
                .comTitulo("Notebook QA " + sufixoUnico())
                .comPreco(new BigDecimal("3499.90"))
                .comCategoria("laptops")
                .build();
    }

    public static NovoProduto mouse() {
        return umProduto()
                .comTitulo("Mouse QA " + sufixoUnico())
                .comPreco(new BigDecimal("89.90"))
                .comCategoria("mobile-accessories")
                .build();
    }

    public static Builder umProduto() {
        return new Builder();
    }

    private static String sufixoUnico() {
        return UUID.randomUUID().toString().substring(0, 8);
    }

    public static final class Builder {
        private String titulo = "Produto QA " + sufixoUnico();
        private String descricao = "Produto criado por teste automatizado";
        private BigDecimal preco = new BigDecimal("10.00");
        private String categoria = "laptops";
        private String marca = "Marca QA";

        public Builder comTitulo(String titulo) {
            this.titulo = titulo;
            return this;
        }

        public Builder comDescricao(String descricao) {
            this.descricao = descricao;
            return this;
        }

        public Builder comPreco(BigDecimal preco) {
            this.preco = preco;
            return this;
        }

        public Builder comCategoria(String categoria) {
            this.categoria = categoria;
            return this;
        }

        public Builder comMarca(String marca) {
            this.marca = marca;
            return this;
        }

        public NovoProduto build() {
            return new NovoProduto(titulo, descricao, preco, categoria, marca);
        }
    }
}
