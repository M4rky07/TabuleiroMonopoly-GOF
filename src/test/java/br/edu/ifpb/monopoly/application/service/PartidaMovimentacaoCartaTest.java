
package br.edu.ifpb.monopoly.application.service;

import br.edu.ifpb.monopoly.domain.board.ConfiguracaoTabuleiro;
import br.edu.ifpb.monopoly.domain.card.CartaAvanceTres;
import br.edu.ifpb.monopoly.domain.card.CartaRetorneDuas;
import br.edu.ifpb.monopoly.domain.card.CartaVisiteInicio;
import br.edu.ifpb.monopoly.domain.card.CartaVaParaPrisao;
import br.edu.ifpb.monopoly.domain.model.Dados;
import br.edu.ifpb.monopoly.domain.model.Jogador;
import br.edu.ifpb.monopoly.domain.model.SituacaoJogador;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class PartidaMovimentacaoCartaTest {

    private Jogador jogador1;
    private Jogador jogador2;
    private Partida partida;

    @BeforeEach
    void configurar() {
        jogador1 = new Jogador("Arthur", "Carro", 150_000L);
        jogador2 = new Jogador("Pedro", "Chapéu", 150_000L);

        partida = new Partida(
            List.of(jogador1, jogador2),
            ConfiguracaoTabuleiro.criar(),
            new Dados(),
            new GestorEconomia()
        );

        partida.iniciar();
    }

    @Test
    void deveAvancarTresCasasSemExecutarEfeitosIntermediarios() {
        // Posição 9: avança até a posição 12.
        // Passa pelas casas 10 e 11, mas não executa seus efeitos.
        jogador1.atualizarPosicao(9);

        new CartaAvanceTres().aplicar(jogador1, partida);

        assertEquals(12, jogador1.getPosicao());
        assertEquals(150_000L, jogador1.getSaldo());
        assertTrue(partida.getDecisaoPendente().isEmpty());
    }

    @Test
    void deveRetornarDuasCasasSemExecutarEfeitosIntermediarios() {
        // Posição 14: retorna até a posição 12.
        // Passa pela casa 13, de Sorte ou Revés, sem sortear carta.
        jogador1.atualizarPosicao(14);

        new CartaRetorneDuas().aplicar(jogador1, partida);

        assertEquals(12, jogador1.getPosicao());
        assertEquals(150_000L, jogador1.getSaldo());
        assertTrue(partida.getDecisaoPendente().isEmpty());
    }

    @Test
    void deveReceberBonusAoAvancarExatamenteAteOInicio() {
        jogador1.atualizarPosicao(21);

        new CartaAvanceTres().aplicar(jogador1, partida);

        assertEquals(0, jogador1.getPosicao());
        assertEquals(170_000L, jogador1.getSaldo());
    }

    @Test
    void deveReceberBonusAoRetornarExatamenteAteOInicio() {
        jogador1.atualizarPosicao(2);

        new CartaRetorneDuas().aplicar(jogador1, partida);

        assertEquals(0, jogador1.getPosicao());
        assertEquals(170_000L, jogador1.getSaldo());
    }

    @Test
    void deveReceberBonusAoRetornarEPassarPeloInicio() {
        jogador1.atualizarPosicao(1);

        new CartaRetorneDuas().aplicar(jogador1, partida);

        assertEquals(23, jogador1.getPosicao());
        assertEquals(170_000L, jogador1.getSaldo());
        assertEquals(SituacaoJogador.PRESO, jogador1.getSituacao());
    }

    @Test
    void deveVisitarInicioEReceberBonus() {
        jogador1.atualizarPosicao(15);

        new CartaVisiteInicio().aplicar(jogador1, partida);

        assertEquals(0, jogador1.getPosicao());
        assertEquals(170_000L, jogador1.getSaldo());
    }

    @Test
    void deveEnviarJogadorParaPrisao() {
        jogador1.atualizarPosicao(10);

        new CartaVaParaPrisao().aplicar(jogador1, partida);

        assertEquals(23, jogador1.getPosicao());
        assertEquals(SituacaoJogador.PRESO, jogador1.getSituacao());
        assertEquals(150_000L, jogador1.getSaldo());
    }
}
