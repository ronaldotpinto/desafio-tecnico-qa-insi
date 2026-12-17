package br.desafio.qa.api.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import java.math.BigDecimal;
import java.util.List;

/** Carrinho retornado pela API. isDeleted e deletedOn só aparecem na remoção. */
@JsonIgnoreProperties(ignoreUnknown = true)
public record Carrinho(
        Integer id,
        Integer userId,
        List<ItemCarrinho> products,
        BigDecimal total,
        Integer totalProducts,
        Integer totalQuantity,
        Boolean isDeleted,
        String deletedOn) {
}
