package br.edu.ifpb.monopoly.domain.card;

public class CartaMultaTransito extends CartaFinanceira {

    public CartaMultaTransito() {
        super(
            "Você recebeu uma multa de trânsito. Pague R$ 100.",
            10_000L,
            false
        );
    }
}