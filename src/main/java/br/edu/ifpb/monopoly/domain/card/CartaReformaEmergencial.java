package br.edu.ifpb.monopoly.domain.card;

public class CartaReformaEmergencial extends CartaFinanceira {

    public CartaReformaEmergencial() {
        super(
            "Você precisou fazer uma reforma emergencial. Pague R$ 200.",
            20_000L,
            false
        );
    }
}