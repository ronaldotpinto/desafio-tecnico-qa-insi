package br.desafio.qa.api.tests;

import org.hamcrest.Matcher;

import static org.hamcrest.Matchers.anyOf;
import static org.hamcrest.Matchers.is;

/**
 * O enunciado aceita 200 ou 201 nas criações. A DummyJSON respondeu 201 em
 * /products/add e /carts/add na execução de 16/12/2026; o matcher segue o
 * enunciado e aceita os dois.
 */
final class StatusEsperado {

    static final Matcher<Integer> CRIADO = anyOf(is(200), is(201));

    private StatusEsperado() {
    }
}
