package br.desafio.qa.api.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import java.math.BigDecimal;

/** Produto retornado pela API. Campos não usados nos testes são ignorados. */
@JsonIgnoreProperties(ignoreUnknown = true)
public record Produto(Integer id, String title, String description, BigDecimal price, String category, String brand) {
}
