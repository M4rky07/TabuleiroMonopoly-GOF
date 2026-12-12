
package br.edu.ifpb.monopoly.application.dto;

import br.edu.ifpb.monopoly.domain.board.Propriedade;
import br.edu.ifpb.monopoly.domain.model.Jogador;

/**
 * Representa uma decisão que precisa ser respondida
 * pelo jogador durante a partida.
 */
public record DecisaoPendente(
    TipoDecisaoPendente tipo,
    Jogador jogador,
    Propriedade propriedade
) {

    public DecisaoPendente {
        if (tipo == null) {
            throw new IllegalArgumentException(
                "O tipo da decisão é obrigatório."
            );
        }

        if (jogador == null) {
            throw new IllegalArgumentException(
                "O jogador é obrigatório."
            );
        }

        if (propriedade == null) {
            throw new IllegalArgumentException(
                "A propriedade é obrigatória."
            );
        }

        if (tipo != TipoDecisaoPendente.COMPRA_PROPRIEDADE) {
            throw new IllegalArgumentException(
                "Tipo de decisão não suportado."
            );
        }
    }
}
