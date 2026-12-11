
package br.edu.ifpb.monopoly.application.service;

import br.edu.ifpb.monopoly.domain.board.ConfiguracaoTabuleiro;
import br.edu.ifpb.monopoly.domain.model.Dados;
import br.edu.ifpb.monopoly.domain.model.EstadoPartida;
import br.edu.ifpb.monopoly.domain.model.Jogador;
import br.edu.ifpb.monopoly.domain.board.Propriedade;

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

        @Test
    void deveComprarPropriedadeQuandoJogadorAceitarComSaldoSuficiente() {
        partida.iniciar();

        Jogador comprador = partida.getJogadorAtual().orElseThrow();
        Propriedade propriedade = partida.getTabuleiro()
                .getPropriedades().get(0);

        long saldoInicial = comprador.getSaldo();
        long preco = propriedade.getPreco();

        partida.oferecerCompra(comprador, propriedade);
        partida.aceitarCompra();

        assertEquals(saldoInicial - preco, comprador.getSaldo());
        assertEquals(comprador, propriedade.getDono());
        assertTrue(partida.getDecisaoPendente().isEmpty());
        assertEquals(EstadoPartida.EM_ANDAMENTO, partida.getEstado());
        assertEquals(comprador, partida.getJogadorAtual().orElseThrow());
    }

    @Test
    void naoDeveComprarPropriedadeQuandoJogadorNaoPossuirSaldoSuficiente() {
        partida.iniciar();

        Jogador comprador = partida.getJogadorAtual().orElseThrow();
        Propriedade propriedade = partida.getTabuleiro()
                .getPropriedades().get(0);

        long preco = propriedade.getPreco();

        comprador.debitar(comprador.getSaldo() - (preco - 1));

        long saldoAntesDaCompra = comprador.getSaldo();

        partida.oferecerCompra(comprador, propriedade);

        assertThrows(
                IllegalStateException.class,
                () -> partida.aceitarCompra()
        );

        assertEquals(saldoAntesDaCompra, comprador.getSaldo());
        assertNull(propriedade.getDono());
        assertTrue(partida.getDecisaoPendente().isPresent());
        assertEquals(
                EstadoPartida.AGUARDANDO_DECISAO,
                partida.getEstado()
        );
        assertEquals(comprador, partida.getJogadorAtual().orElseThrow());
    }

    @Test
    void deveRecusarCompraSemAlterarSaldoOuPropriedade() {
        partida.iniciar();

        Jogador jogador = partida.getJogadorAtual().orElseThrow();
        Propriedade propriedade = partida.getTabuleiro()
                .getPropriedades().get(0);

        long saldoInicial = jogador.getSaldo();

        partida.oferecerCompra(jogador, propriedade);
        partida.recusarCompra();

        assertEquals(saldoInicial, jogador.getSaldo());
        assertNull(propriedade.getDono());
        assertTrue(partida.getDecisaoPendente().isEmpty());
        assertEquals(EstadoPartida.EM_ANDAMENTO, partida.getEstado());
        assertEquals(jogador, partida.getJogadorAtual().orElseThrow());
    }

    @Test
    void naoDeveAceitarCompraQuandoNaoExistirDecisaoPendente() {
        partida.iniciar();

        assertThrows(
                IllegalStateException.class,
                () -> partida.aceitarCompra()
        );
    }

    @Test
    void naoDeveRecusarCompraQuandoNaoExistirDecisaoPendente() {
        partida.iniciar();

        assertThrows(
                IllegalStateException.class,
                () -> partida.recusarCompra()
        );
    }
}
