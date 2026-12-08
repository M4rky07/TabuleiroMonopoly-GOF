package br.edu.ifpb.monopoly.domain;

import br.edu.ifpb.monopoly.domain.board.Movimento;
import br.edu.ifpb.monopoly.domain.board.Tabuleiro;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class MovimentoTest {

    @Test
    void deveCalcularMovimentoCorretamente() {
        Tabuleiro tabuleiro = new Tabuleiro(40);

        Movimento movimento = tabuleiro.calcularMovimento(37, 5);

        assertEquals(37, movimento.posicaoOrigem());
        assertEquals(2, movimento.posicaoDestino());
        assertEquals(5, movimento.deslocamento());
        assertEquals(1, movimento.voltasCompletas());
    }

    @Test
    void deveCalcularMovimentoSemCompletarVolta() {
        Tabuleiro tabuleiro = new Tabuleiro(40);

        Movimento movimento = tabuleiro.calcularMovimento(10, 5);

        assertEquals(10, movimento.posicaoOrigem());
        assertEquals(15, movimento.posicaoDestino());
        assertEquals(0, movimento.voltasCompletas());
    }

    @Test
    void deveIdentificarDuasVoltasCompletas() {
        Tabuleiro tabuleiro = new Tabuleiro(40);

        Movimento movimento = tabuleiro.calcularMovimento(35, 50);

        assertEquals(5, movimento.posicaoDestino());
        assertEquals(2, movimento.voltasCompletas());
    }

    @Test
    void naoDeveAceitarPosicaoDeOrigemNegativa() {
        assertThrows(IllegalArgumentException.class,
                () -> new Movimento(-1, 5, 6, 0));
    }

    @Test
    void naoDeveAceitarDeslocamentoNegativo() {
        assertThrows(IllegalArgumentException.class,
                () -> new Movimento(0, 5, -1, 0));
    }
}

