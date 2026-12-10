package br.edu.ifpb.monopoly.domain.card;

public class CartaDespesasInesperadas extends CartaFinanceira {

    public CartaDespesasInesperadas() {
        super(
            "Você teve despesas inesperadas. Pague R$ 150.",
            15_000L,
            false
        );
    }
}