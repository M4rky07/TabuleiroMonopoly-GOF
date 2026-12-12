package br.edu.ifpb.monopoly.domain.card;

public class CartaInvestimento extends CartaFinanceira {

    public CartaInvestimento() {
        super(
            "Seu investimento foi bem-sucedido. Receba R$ 150.",
            15_000L,
            true
        );
    }
}