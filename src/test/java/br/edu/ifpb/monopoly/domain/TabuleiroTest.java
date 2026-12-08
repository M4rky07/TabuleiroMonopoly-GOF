package br.edu.ifpb.monopoly.domain;

import br.edu.ifpb.monopoly.domain.board.Tabuleiro;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class TabuleiroTest {

    @Test
    void deveCriarTabuleiroComQuantidadeDeCasas() {
        Tabuleiro tabuleiro = new Tabuleiro(40);

        assertEquals(40, tabuleiro.getQuantidadeCasas());
    }

    @Test
    void naoDeveCriarTabuleiroComMenosDeDuasCasas() {
        assertThrows(IllegalArgumentException.class,
                () -> new Tabuleiro(1));
    }

    @Test
    void deveCalcularDestinoSemCompletarVolta() {
        Tabuleiro tabuleiro = new Tabuleiro(40);

        assertEquals(15, tabuleiro.calcularDestino(10, 5));
    }

    @Test
    void deveCalcularDestinoAoCompletarVolta() {
        Tabuleiro tabuleiro = new Tabuleiro(40);

        assertEquals(2, tabuleiro.calcularDestino(37, 5));
    }

    @Test
    void deveCalcularDestinoAoCompletarMaisDeUmaVolta() {
        Tabuleiro tabuleiro = new Tabuleiro(40);

        assertEquals(5, tabuleiro.calcularDestino(35, 50));
    }

    @Test
    void deveIdentificarUmaVoltaCompleta() {
        Tabuleiro tabuleiro = new Tabuleiro(40);

        assertEquals(1, tabuleiro.calcularCasasAtravessadas(35, 10));
    }

    @Test
    void deveIdentificarDuasVoltasCompletas() {
        Tabuleiro tabuleiro = new Tabuleiro(40);

        assertEquals(2, tabuleiro.calcularCasasAtravessadas(35, 50));
    }

    @Test
    void naoDeveAceitarPosicaoNegativa() {
        Tabuleiro tabuleiro = new Tabuleiro(40);

        assertThrows(IllegalArgumentException.class,
                () -> tabuleiro.calcularDestino(-1, 5));
    }

    @Test
    void naoDeveAceitarDeslocamentoNegativo() {
        Tabuleiro tabuleiro = new Tabuleiro(40);

        assertThrows(IllegalArgumentException.class,
                () -> tabuleiro.calcularDestino(10, -5));
    }
}
