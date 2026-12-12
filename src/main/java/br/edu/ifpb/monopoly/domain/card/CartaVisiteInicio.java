package br.edu.ifpb.monopoly.domain.card;

import br.edu.ifpb.monopoly.domain.model.Jogador;
import br.edu.ifpb.monopoly.domain.rule.ContextoDeJogo;

public class CartaVisiteInicio implements Carta {

    @Override
    public String descricao() {
        return "Visite o início e receba R$ 200.";
    }

    @Override
    public void aplicar(Jogador jogador, ContextoDeJogo contexto) {
        if (jogador == null || contexto == null) {
            throw new IllegalArgumentException(
                "Jogador e contexto são obrigatórios."
            );
        }

        contexto.visitarInicio(jogador);
    }
}