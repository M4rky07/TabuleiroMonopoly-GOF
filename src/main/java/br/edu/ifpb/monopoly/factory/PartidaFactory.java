
package br.edu.ifpb.monopoly.factory;

import br.edu.ifpb.monopoly.application.service.GestorEconomia;
import br.edu.ifpb.monopoly.application.service.Partida;
import br.edu.ifpb.monopoly.domain.board.ConfiguracaoTabuleiro;
import br.edu.ifpb.monopoly.domain.board.Tabuleiro;
import br.edu.ifpb.monopoly.domain.model.Dados;
import br.edu.ifpb.monopoly.domain.model.Jogador;

/**
 * Fábrica responsável por criar partidas
 * com a configuração padrão do jogo.
 */
public final class PartidaFactory {

    private PartidaFactory() {
        // Impede a instanciação da fábrica.
    }

    public static Partida criarPartidaPadrao(
            Jogador jogador1,
            Jogador jogador2) {

        Tabuleiro tabuleiro = ConfiguracaoTabuleiro.criar();

        return new Partida(
            java.util.List.of(jogador1, jogador2),
            tabuleiro,
            new Dados(),
            new GestorEconomia(tabuleiro),
            BaralhoFactory.criarBaralhoPadrao()
        );
    }
}
