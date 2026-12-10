
package br.edu.ifpb.monopoly.domain.card;

import br.edu.ifpb.monopoly.domain.model.Jogador;
import br.edu.ifpb.monopoly.domain.rule.ContextoDeJogo;

/**
 * Representa uma carta que concede uma herança
 * ao jogador.
 */
public class CartaHeranca implements Carta {

    private static final long VALOR_HERANCA = 20_000L;

    @Override
    public String descricao() {
        return "Você recebeu uma herança inesperada. Receba R$ 200.";
    }

    @Override
    public void aplicar(Jogador jogador, ContextoDeJogo contexto) {
        if (jogador == null || contexto == null) {
            throw new IllegalArgumentException(
                "Jogador e contexto são obrigatórios."
            );
        }

        contexto.bonificar(jogador, VALOR_HERANCA);
    }
}
