package br.desafio.qa.api.model;

import com.fasterxml.jackson.annotation.JsonInclude;

import java.math.BigDecimal;

/** Corpo enviado no cadastro de produto. Campos nulos não são enviados. */
@JsonInclude(JsonInclude.Include.NON_NULL)
public record NovoProduto(String title, String description, BigDecimal price, String category, String brand) {
}
