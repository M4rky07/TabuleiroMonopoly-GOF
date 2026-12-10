
package br.edu.ifpb.monopoly.application.service;

import br.edu.ifpb.monopoly.domain.board.ConfiguracaoTabuleiro;
import br.edu.ifpb.monopoly.domain.model.Dados;
import br.edu.ifpb.monopoly.domain.model.EstadoPartida;
import br.edu.ifpb.monopoly.domain.model.Jogador;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Random;

import static org.junit.jupiter.api.Assertions.*;

class PartidaTest {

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
    }

    @Test
    void deveIniciarNoEstadoNaoIniciada() {
        assertEquals(
            EstadoPartida.NAO_INICIADA,
            partida.getEstado()
        );
    }

    @Test
    void deveAlterarEstadoAoIniciarPartida() {
        partida.iniciar();

        assertEquals(
            EstadoPartida.EM_ANDAMENTO,
            partida.getEstado()
        );
    }

    @Test
    void deveDefinirPrimeiroJogadorAposIniciar() {
        partida.iniciar();

        assertTrue(partida.getJogadorAtual().isPresent());

        assertEquals(
            partida.getOrdemTurnos().get(0),
            partida.getJogadorAtual().orElseThrow()
        );
    }

    @Test
    void deveDefinirOrdemDeAcordoComResultadoDosDados() {
        Random aleatorioControlado = new Random() {
            private final int[] resultados = {5, 0, 1, 0};
            private int indice = 0;

            @Override
            public int nextInt(int limite) {
                return resultados[indice++];
            }
        };

        Partida partidaControlada = new Partida(
            List.of(jogador1, jogador2),
            ConfiguracaoTabuleiro.criar(),
            new Dados(aleatorioControlado),
            new GestorEconomia()
        );

        partidaControlada.iniciar();

        assertEquals(
            jogador1,
            partidaControlada.getJogadorAtual().orElseThrow()
        );

        assertEquals(
            List.of(jogador1, jogador2),
            partidaControlada.getOrdemTurnos()
        );
    }

    @Test
    void naoDevePermitirIniciarPartidaDuasVezes() {
        partida.iniciar();

        assertThrows(
            IllegalStateException.class,
            () -> partida.iniciar()
        );
    }

    @Test
    void naoDevePermitirPartidaComMenosDeDoisJogadores() {
        assertThrows(
            IllegalArgumentException.class,
            () -> new Partida(
                List.of(jogador1),
                ConfiguracaoTabuleiro.criar(),
                new Dados(),
                new GestorEconomia()
            )
        );
    }
}
