package br.desafio.qa.api.model;

/** Item enviado na criação do carrinho: id do produto e quantidade. */
public record ItemNovoCarrinho(int id, int quantity) {
}
