package br.edu.ifpb.monopoly.domain;

import br.edu.ifpb.monopoly.domain.model.Jogador;
import br.edu.ifpb.monopoly.domain.model.SituacaoJogador;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class JogadorTest {

    @Test
    void deveCriarJogadorComDadosIniciais() {
        Jogador jogador = new Jogador("Pedro", "Carro", 150000);

        assertEquals("Pedro", jogador.getNome());
        assertEquals("Carro", jogador.getPersonagem());
        assertEquals(150000, jogador.getSaldo());
        assertEquals(0, jogador.getPosicao());
        assertEquals(SituacaoJogador.ATIVO, jogador.getSituacao());
    }

    @Test
    void naoDeveCriarJogadorSemNome() {
        assertThrows(IllegalArgumentException.class,
                () -> new Jogador(" ", "Carro", 150000));
    }

    @Test
    void naoDeveCriarJogadorSemPersonagem() {
        assertThrows(IllegalArgumentException.class,
                () -> new Jogador("Pedro", "", 150000));
    }

    @Test
    void naoDeveCriarJogadorComSaldoNegativo() {
        assertThrows(IllegalArgumentException.class,
                () -> new Jogador("Pedro", "Carro", -100));
    }

    @Test
    void deveCreditarSaldo() {
        Jogador jogador = new Jogador("Pedro", "Carro", 10000);

        jogador.creditar(5000);

        assertEquals(15000, jogador.getSaldo());
    }

    @Test
    void deveDebitarSaldo() {
        Jogador jogador = new Jogador("Pedro", "Carro", 10000);

        jogador.debitar(3000);

        assertEquals(7000, jogador.getSaldo());
    }

    @Test
    void naoDeveDebitarComSaldoInsuficiente() {
        Jogador jogador = new Jogador("Pedro", "Carro", 10000);

        assertThrows(IllegalStateException.class,
                () -> jogador.debitar(15000));

        assertEquals(10000, jogador.getSaldo());
    }

    @Test
    void deveAtualizarPosicao() {
        Jogador jogador = new Jogador("Pedro", "Carro", 10000);

        jogador.atualizarPosicao(5);

        assertEquals(5, jogador.getPosicao());
    }

    @Test
    void deveAlterarSituacao() {
        Jogador jogador = new Jogador("Pedro", "Carro", 10000);

        jogador.alterarSituacao(SituacaoJogador.PRESO);

        assertEquals(SituacaoJogador.PRESO, jogador.getSituacao());
    }
}
