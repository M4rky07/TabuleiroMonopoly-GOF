
package br.edu.ifpb.monopoly.domain;

import br.edu.ifpb.monopoly.domain.board.Casa;
import br.edu.ifpb.monopoly.domain.board.CasaDescanso;
import br.edu.ifpb.monopoly.domain.board.Movimento;
import br.edu.ifpb.monopoly.domain.board.Tabuleiro;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.stream.IntStream;

import static org.junit.jupiter.api.Assertions.*;

class MovimentoTest {

    private Tabuleiro criarTabuleiro(int quantidadeCasas) {
        List<Casa> casas = IntStream.range(0, quantidadeCasas)
                .mapToObj(posicao -> (Casa) new CasaDescanso("Casa " + posicao))
                .toList();

        return new Tabuleiro(casas);
    }

    @Test
    void deveCalcularMovimentoCorretamente() {
        Tabuleiro tabuleiro = criarTabuleiro(40);

        Movimento movimento = tabuleiro.calcularMovimento(37, 5);

        assertEquals(37, movimento.posicaoOrigem());
        assertEquals(2, movimento.posicaoDestino());
        assertEquals(5, movimento.deslocamento());
        assertEquals(1, movimento.voltasCompletas());
        assertEquals(List.of(38, 39, 0, 1), movimento.posicoesAtravessadas());
    }

    @Test
    void deveCalcularMovimentoSemCompletarVolta() {
        Tabuleiro tabuleiro = criarTabuleiro(40);

        Movimento movimento = tabuleiro.calcularMovimento(10, 5);

        assertEquals(10, movimento.posicaoOrigem());
        assertEquals(15, movimento.posicaoDestino());
        assertEquals(0, movimento.voltasCompletas());
        assertEquals(List.of(11, 12, 13, 14), movimento.posicoesAtravessadas());
    }

    @Test
    void deveIdentificarDuasVoltasCompletas() {
        Tabuleiro tabuleiro = criarTabuleiro(40);

        Movimento movimento = tabuleiro.calcularMovimento(35, 50);

        assertEquals(5, movimento.posicaoDestino());
        assertEquals(2, movimento.voltasCompletas());
        assertEquals(49, movimento.posicoesAtravessadas().size());
    }

    @Test
    void naoDeveAceitarPosicaoDeOrigemNegativa() {
        assertThrows(
                IllegalArgumentException.class,
                () -> new Movimento(-1, 5, 6, 0, List.of())
        );
    }

    @Test
    void naoDeveAceitarDeslocamentoNegativo() {
        assertThrows(
                IllegalArgumentException.class,
                () -> new Movimento(0, 5, -1, 0, List.of())
        );
    }

    @Test
    void naoDeveAceitarListaDePosicoesNula() {
        assertThrows(
                IllegalArgumentException.class,
                () -> new Movimento(0, 5, 5, 0, null)
        );
    }

    @Test
    void naoDevePermitirAlterarListaDePosicoesAtravessadas() {
        List<Integer> posicoes = new java.util.ArrayList<>(List.of(1, 2, 3));

        Movimento movimento = new Movimento(0, 4, 4, 0, posicoes);

        posicoes.add(5);

        assertEquals(List.of(1, 2, 3), movimento.posicoesAtravessadas());
    }
}
