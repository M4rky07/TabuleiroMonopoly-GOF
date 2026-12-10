package br.edu.ifpb.monopoly.domain.card;

public class CartaDespesasMedicas extends CartaFinanceira {

    public CartaDespesasMedicas() {
        super(
            "Você teve despesas médicas. Pague R$ 250.",
            25_000L,
            false
        );
    }
}