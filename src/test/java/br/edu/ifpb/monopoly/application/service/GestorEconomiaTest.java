
package br.edu.ifpb.monopoly.application.service;

import br.edu.ifpb.monopoly.domain.exception.PagamentoInsuficienteException;
import br.edu.ifpb.monopoly.domain.model.Jogador;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class GestorEconomiaTest {

    private GestorEconomia gestor;
    private Jogador jogador1;
    private Jogador jogador2;

    @BeforeEach
    void configurar() {
        gestor = new GestorEconomia();

        jogador1 = new Jogador("Arthur", "Carro", 100_000L);
        jogador2 = new Jogador("Pedro", "Chapéu", 100_000L);
    }

    @Test
    void deveBonificarJogador() {
        gestor.bonificar(jogador1, 20_000L);

        assertEquals(120_000L, jogador1.getSaldo());
    }

    @Test
    void deveCobrarImposto() {
        gestor.cobrarImposto(jogador1, 10_000L);

        assertEquals(90_000L, jogador1.getSaldo());
    }

    @Test
    void deveTransferirAluguelEntreJogadores() {
        gestor.cobrarAluguel(jogador1, jogador2, 30_000L);

        assertEquals(70_000L, jogador1.getSaldo());
        assertEquals(130_000L, jogador2.getSaldo());
    }

    @Test
    void deveRejeitarPagamentoComSaldoInsuficiente() {
        assertThrows(
            PagamentoInsuficienteException.class,
            () -> gestor.cobrarImposto(jogador1, 150_000L)
        );

        assertEquals(100_000L, jogador1.getSaldo());
    }

    @Test
    void deveRejeitarAluguelComSaldoInsuficiente() {
        assertThrows(
            PagamentoInsuficienteException.class,
            () -> gestor.cobrarAluguel(
                jogador1,
                jogador2,
                150_000L
            )
        );

        assertEquals(100_000L, jogador1.getSaldo());
        assertEquals(100_000L, jogador2.getSaldo());
    }

    @Test
    void deveRejeitarBonificacaoComValorInvalido() {
        assertThrows(
            IllegalArgumentException.class,
            () -> gestor.bonificar(jogador1, 0)
        );

        assertThrows(
            IllegalArgumentException.class,
            () -> gestor.bonificar(jogador1, -100)
        );
    }

    @Test
    void deveRejeitarImpostoComValorInvalido() {
        assertThrows(
            IllegalArgumentException.class,
            () -> gestor.cobrarImposto(jogador1, 0)
        );
    }

    @Test
    void deveRejeitarAluguelComValorInvalido() {
        assertThrows(
            IllegalArgumentException.class,
            () -> gestor.cobrarAluguel(jogador1, jogador2, 0)
        );
    }

    @Test
    void deveRejeitarJogadoresNulos() {
        assertThrows(
            IllegalArgumentException.class,
            () -> gestor.bonificar(null, 100)
        );

        assertThrows(
            IllegalArgumentException.class,
            () -> gestor.cobrarImposto(null, 100)
        );

        assertThrows(
            IllegalArgumentException.class,
            () -> gestor.cobrarAluguel(jogador1, null, 100)
        );
    }

    @Test
    void deveRejeitarPagamentoEntreOMesmoJogador() {
        assertThrows(
            IllegalArgumentException.class,
            () -> gestor.cobrarAluguel(jogador1, jogador1, 10_000L)
        );

        assertEquals(100_000L, jogador1.getSaldo());
    }

    @Test
    void deveEvitarTransferenciaQuandoCreditoCausariaEstouro() {
        Jogador recebedor = new Jogador(
            "Maria",
            "Navio",
            Long.MAX_VALUE
        );

        assertThrows(
            ArithmeticException.class,
            () -> gestor.cobrarAluguel(
                jogador1,
                recebedor,
                10_000L
            )
        );

        assertEquals(100_000L, jogador1.getSaldo());
        assertEquals(Long.MAX_VALUE, recebedor.getSaldo());
    }
}
