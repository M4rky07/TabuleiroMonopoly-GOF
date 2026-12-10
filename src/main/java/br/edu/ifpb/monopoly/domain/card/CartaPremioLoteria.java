package br.edu.ifpb.monopoly.domain.card;

public class CartaPremioLoteria extends CartaFinanceira {

    public CartaPremioLoteria() {
        super(
            "Você ganhou na loteria. Receba R$ 300.",
            30_000L,
            true
        );
    }
}