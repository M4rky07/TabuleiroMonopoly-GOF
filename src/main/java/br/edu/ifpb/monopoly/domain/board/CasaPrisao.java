
package br.edu.ifpb.monopoly.domain.board;

import br.edu.ifpb.monopoly.domain.model.Jogador;
import br.edu.ifpb.monopoly.domain.rule.ContextoDeJogo;

/**
 * Representa a casa responsável por enviar o jogador à prisão.
 */
public class CasaPrisao extends Casa {

    public CasaPrisao() {
        super("Prisão");
    }

    @Override
    public void aoParar(Jogador jogador, ContextoDeJogo contexto) {
        contexto.enviarParaPrisao(jogador);
    }
}
