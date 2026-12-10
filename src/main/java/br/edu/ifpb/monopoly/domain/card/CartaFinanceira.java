
package br.edu.ifpb.monopoly.domain.card;

import br.edu.ifpb.monopoly.domain.model.Jogador;
import br.edu.ifpb.monopoly.domain.rule.ContextoDeJogo;

/**
 * Representa uma carta que altera o saldo financeiro
 * de um jogador.
 */
public class CartaFinanceira implements Carta {

    private final String descricao;
    private final long valor;
    private final boolean positiva;

    public CartaFinanceira(
            String descricao,
            long valor,
            boolean positiva) {

        if (descricao == null || descricao.isBlank()) {
            throw new IllegalArgumentException(
                "A descrição é obrigatória."
            );
        }

        if (valor <= 0) {
            throw new IllegalArgumentException(
                "O valor deve ser positivo."
            );
        }

        this.descricao = descricao;
        this.valor = valor;
        this.positiva = positiva;
    }

    @Override
    public String descricao() {
        return descricao;
    }

    @Override
    public void aplicar(Jogador jogador, ContextoDeJogo contexto) {
        if (jogador == null || contexto == null) {
            throw new IllegalArgumentException(
                "Jogador e contexto são obrigatórios."
            );
        }

        if (positiva) {
            contexto.bonificar(jogador, valor);
        } else {
            contexto.cobrarImposto(jogador, valor);
        }
    }
}
