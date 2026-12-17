package br.desafio.qa.api.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import java.math.BigDecimal;

/** Item de carrinho retornado pela API. */
@JsonIgnoreProperties(ignoreUnknown = true)
public record ItemCarrinho(Integer id, String title, BigDecimal price, Integer quantity, BigDecimal total) {
}
