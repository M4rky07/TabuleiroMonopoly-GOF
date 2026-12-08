
package br.edu.ifpb.monopoly.domain.board;

import br.edu.ifpb.monopoly.domain.model.Jogador;
import br.edu.ifpb.monopoly.domain.rule.ContextoDeJogo;

/**
 * Representa a casa inicial do tabuleiro.
 * Concede uma bonificação quando o jogador completa uma volta.
 */
public class CasaInicio extends Casa {

    private static final long BONUS_POR_VOLTA = 20_000L;

    public CasaInicio() {
        super("Início");
    }

    @Override
    public void aoParar(Jogador jogador, ContextoDeJogo contexto) {
        // Parar na casa inicial não concede o bônus automaticamente.
    }

    @Override
    public void aoPassar(Jogador jogador, ContextoDeJogo contexto) {
        contexto.bonificar(jogador, BONUS_POR_VOLTA);
    }
}
