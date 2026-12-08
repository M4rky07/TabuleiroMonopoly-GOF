
package br.edu.ifpb.monopoly.domain.board;

import br.edu.ifpb.monopoly.domain.card.Carta;
import br.edu.ifpb.monopoly.domain.model.Jogador;
import br.edu.ifpb.monopoly.domain.rule.ContextoDeJogo;

/**
 * Representa uma casa que sorteia uma carta de Sorte ou Revés.
 */
public class CasaSorteReves extends Casa {

    public CasaSorteReves() {
        super("Sorte ou Revés");
    }

    @Override
    public void aoParar(Jogador jogador, ContextoDeJogo contexto) {
        Carta carta = contexto.sortearCarta();
        carta.aplicar(jogador, contexto);
    }
}
