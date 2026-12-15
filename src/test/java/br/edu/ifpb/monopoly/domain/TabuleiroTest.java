
package br.edu.ifpb.monopoly.domain;

import br.edu.ifpb.monopoly.domain.board.Casa;
import br.edu.ifpb.monopoly.domain.board.CasaDescanso;
import br.edu.ifpb.monopoly.domain.board.CasaInicio;
import br.edu.ifpb.monopoly.domain.board.Movimento;
import br.edu.ifpb.monopoly.domain.board.Tabuleiro;

import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class TabuleiroTest {

    private Tabuleiro criarTabuleiro(int quantidadeCasas) {
        List<Casa> casas = java.util.stream.IntStream
            .range(0, quantidadeCasas)
            .mapToObj(posicao ->
                (Casa) new CasaDescanso("Casa " + posicao)
            )
            .toList();

        return new Tabuleiro(casas);
    }

    @Test
    void deveCriarTabuleiroComQuantidadeDeCasas() {
        Tabuleiro tabuleiro = new Tabuleiro(40);

        assertEquals(40, tabuleiro.getQuantidadeCasas());
    }

    @Test
    void deveCriarTabuleiroComListaDeCasas() {
        List<Casa> casas = List.of(
            new CasaInicio(),
            new CasaDescanso("Descanso")
        );

        Tabuleiro tabuleiro = new Tabuleiro(casas);

        assertEquals(2, tabuleiro.getQuantidadeCasas());
        assertEquals(casas, tabuleiro.getCasas());
    }

    @Test
    void naoDeveCriarTabuleiroComMenosDeDuasCasas() {
        assertThrows(
            IllegalArgumentException.class,
            () -> new Tabuleiro(
                List.of(new CasaDescanso("Início"))
            )
        );
    }

    @Test
    void naoDeveCriarTabuleiroComQuantidadeMenorQueDuasCasas() {
        assertThrows(
            IllegalArgumentException.class,
            () -> new Tabuleiro(1)
        );
    }

    @Test
    void naoDeveCriarTabuleiroComListaNula() {
        assertThrows(
            IllegalArgumentException.class,
            () -> new Tabuleiro(null)
        );
    }

    @Test
    void naoDeveCriarTabuleiroComCasaNula() {
        assertThrows(
            IllegalArgumentException.class,
            () -> new Tabuleiro(
                Arrays.asList(
                    new CasaDescanso("Início"),
                    null
                )
            )
        );
    }

    @Test
    void deveRecuperarCasaPelaPosicao() {
        Tabuleiro tabuleiro = criarTabuleiro(40);

        assertEquals("Casa 5", tabuleiro.getCasa(5).getNome());
    }

    @Test
    void deveRetornarCasaPelaPosicao() {
        CasaInicio inicio = new CasaInicio();
        CasaDescanso descanso = new CasaDescanso("Descanso");

        Tabuleiro tabuleiro = new Tabuleiro(
            List.of(inicio, descanso)
        );

        assertSame(inicio, tabuleiro.getCasa(0));
        assertSame(descanso, tabuleiro.getCasa(1));
    }

    @Test
    void naoDeveRecuperarCasaEmPosicaoInvalida() {
        Tabuleiro tabuleiro = criarTabuleiro(40);

        assertThrows(
            IllegalArgumentException.class,
            () -> tabuleiro.getCasa(40)
        );
    }

    @Test
    void naoDevePermitirPosicaoInvalidaAoConsultarCasa() {
        Tabuleiro tabuleiro = new Tabuleiro(
            List.of(
                new CasaInicio(),
                new CasaDescanso("Descanso")
            )
        );

        assertThrows(
            IllegalArgumentException.class,
            () -> tabuleiro.getCasa(-1)
        );

        assertThrows(
            IllegalArgumentException.class,
            () -> tabuleiro.getCasa(2)
        );
    }

    @Test
    void naoDevePermitirConsultarCasasEmTabuleiroSemCasasConfiguradas() {
        Tabuleiro tabuleiro = new Tabuleiro(40);

        assertThrows(
            IllegalStateException.class,
            () -> tabuleiro.getCasa(0)
        );
    }

    @Test
    void naoDevePermitirAlterarListaDeCasasRetornada() {
        Tabuleiro tabuleiro = new Tabuleiro(
            List.of(
                new CasaInicio(),
                new CasaDescanso("Descanso")
            )
        );

        assertThrows(
            UnsupportedOperationException.class,
            () -> tabuleiro.getCasas().add(new CasaInicio())
        );
    }

    @Test
    void naoDevePermitirAlterarCasasDoTabuleiro() {
        List<Casa> casas = new ArrayList<>(
            List.of(
                new CasaDescanso("Início"),
                new CasaDescanso("Descanso")
            )
        );

        Tabuleiro tabuleiro = new Tabuleiro(casas);

        casas.add(new CasaDescanso("Casa extra"));

        assertEquals(2, tabuleiro.getQuantidadeCasas());
        assertEquals("Início", tabuleiro.getCasa(0).getNome());
    }

    @Test
    void deveCalcularDestinoSemCompletarVolta() {
        Tabuleiro tabuleiro = criarTabuleiro(40);

        assertEquals(15, tabuleiro.calcularDestino(10, 5));
    }

    @Test
    void deveCalcularDestinoAoCompletarVolta() {
        Tabuleiro tabuleiro = criarTabuleiro(40);

        assertEquals(2, tabuleiro.calcularDestino(37, 5));
    }

    @Test
    void deveCalcularDestinoAoCompletarMaisDeUmaVolta() {
        Tabuleiro tabuleiro = criarTabuleiro(40);

        assertEquals(5, tabuleiro.calcularDestino(35, 50));
    }

    @Test
    void deveIdentificarUmaVoltaCompleta() {
        Tabuleiro tabuleiro = criarTabuleiro(40);

        assertEquals(
            1,
            tabuleiro.calcularCasasAtravessadas(35, 10)
        );
    }

    @Test
    void deveIdentificarDuasVoltasCompletas() {
        Tabuleiro tabuleiro = criarTabuleiro(40);

        assertEquals(
            2,
            tabuleiro.calcularCasasAtravessadas(35, 50)
        );
    }

    @Test
    void deveCalcularMovimentoSemDeslocamento() {
        Tabuleiro tabuleiro = criarTabuleiro(40);

        Movimento movimento = tabuleiro.calcularMovimento(10, 0);

        assertEquals(10, movimento.posicaoDestino());
        assertEquals(0, movimento.voltasCompletas());
        assertTrue(movimento.posicoesAtravessadas().isEmpty());
    }

    @Test
    void deveCalcularMovimentoDeUmaCasa() {
        Tabuleiro tabuleiro = criarTabuleiro(40);

        Movimento movimento = tabuleiro.calcularMovimento(10, 1);

        assertEquals(11, movimento.posicaoDestino());
        assertEquals(List.of(), movimento.posicoesAtravessadas());
    }

    @Test
    void deveIdentificarPassagemPelaCasaInicial() {
        Tabuleiro tabuleiro = criarTabuleiro(40);

        Movimento movimento = tabuleiro.calcularMovimento(37, 5);

        assertTrue(movimento.posicoesAtravessadas().contains(0));
        assertEquals(2, movimento.posicaoDestino());
    }

    @Test
    void deveIdentificarChegadaExatamenteNaCasaInicial() {
        Tabuleiro tabuleiro = criarTabuleiro(40);

        Movimento movimento = tabuleiro.calcularMovimento(35, 5);

        assertEquals(0, movimento.posicaoDestino());
        assertEquals(1, movimento.voltasCompletas());
        assertFalse(movimento.posicoesAtravessadas().contains(0));
    }

    @Test
    void deveIdentificarMultiplasPassagensPelaCasaInicial() {
        Tabuleiro tabuleiro = criarTabuleiro(40);

        Movimento movimento = tabuleiro.calcularMovimento(35, 80);

        assertEquals(2, movimento.voltasCompletas());

        assertEquals(
            2,
            movimento.posicoesAtravessadas()
                .stream()
                .filter(posicao -> posicao == 0)
                .count()
        );
    }

    @Test
    void naoDeveAceitarPosicaoNegativa() {
        Tabuleiro tabuleiro = criarTabuleiro(40);

        assertThrows(
            IllegalArgumentException.class,
            () -> tabuleiro.calcularDestino(-1, 5)
        );
    }

    @Test
    void naoDeveAceitarDeslocamentoNegativo() {
        Tabuleiro tabuleiro = criarTabuleiro(40);

        assertThrows(
            IllegalArgumentException.class,
            () -> tabuleiro.calcularDestino(10, -5)
        );
    }
}
