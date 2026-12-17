package br.desafio.qa.api.model;

import java.util.List;

/** Corpo enviado na criação do carrinho. */
public record NovoCarrinho(int userId, List<ItemNovoCarrinho> products) {
}
