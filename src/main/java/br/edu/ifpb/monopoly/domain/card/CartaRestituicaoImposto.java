package br.edu.ifpb.monopoly.domain.card;

public class CartaRestituicaoImposto extends CartaFinanceira {

    public CartaRestituicaoImposto() {
        super(
            "Você recebeu uma restituição de imposto. Receba R$ 100.",
            10_000L,
            true
        );
    }
}