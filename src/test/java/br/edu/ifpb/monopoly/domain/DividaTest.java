
package br.edu.ifpb.monopoly.domain;

import br.edu.ifpb.monopoly.domain.model.Divida;
import br.edu.ifpb.monopoly.domain.model.Jogador;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class DividaTest {

    @Test
    void deveCriarDividaComValorOriginalEValorRestanteIguais() {
        Jogador devedor = new Jogador("Pedro", "Navio", 100_000L);
        Jogador credor = new Jogador("Ana", "Carro", 100_000L);

        Divida divida = new Divida(
            devedor,
            credor,
            50_000L,
            "Aluguel"
        );

        assertEquals(devedor, divida.getDevedor());
        assertEquals(credor, divida.getCredor());
        assertEquals(50_000L, divida.getValorOriginal());
        assertEquals(50_000L, divida.getValorRestante());
        assertEquals("Aluguel", divida.getMotivo());
        assertFalse(divida.estaQuitada());
    }

    @Test
    void devePermitirDividaComBancoComoCredor() {
        Jogador devedor = new Jogador("Pedro", "Navio", 100_000L);

        Divida divida = new Divida(
            devedor,
            null,
            30_000L,
            "Imposto"
        );

        assertNull(divida.getCredor());
        assertEquals(30_000L, divida.getValorRestante());
    }

    @Test
    void deveRegistrarPagamentoParcial() {
        Jogador devedor = new Jogador("Pedro", "Navio", 100_000L);

        Divida divida = new Divida(
            devedor,
            null,
            100_000L,
            "Imposto"
        );

        divida.registrarPagamento(30_000L);

        assertEquals(100_000L, divida.getValorOriginal());
        assertEquals(70_000L, divida.getValorRestante());
        assertFalse(divida.estaQuitada());
    }

    @Test
    void deveReconhecerDividaQuitada() {
        Jogador devedor = new Jogador("Pedro", "Navio", 100_000L);

        Divida divida = new Divida(
            devedor,
            null,
            50_000L,
            "Imposto"
        );

        divida.registrarPagamento(50_000L);

        assertEquals(0L, divida.getValorRestante());
        assertTrue(divida.estaQuitada());
    }

    @Test
    void naoDeveAceitarPagamentoMaiorQueDividaRestante() {
        Jogador devedor = new Jogador("Pedro", "Navio", 100_000L);

        Divida divida = new Divida(
            devedor,
            null,
            50_000L,
            "Imposto"
        );

        assertThrows(
            IllegalArgumentException.class,
            () -> divida.registrarPagamento(60_000L)
        );
    }

    @Test
    void naoDeveAceitarPagamentoInvalido() {
        Jogador devedor = new Jogador("Pedro", "Navio", 100_000L);

        Divida divida = new Divida(
            devedor,
            null,
            50_000L,
            "Imposto"
        );

        assertThrows(
            IllegalArgumentException.class,
            () -> divida.registrarPagamento(0L)
        );

        assertThrows(
            IllegalArgumentException.class,
            () -> divida.registrarPagamento(-1L)
        );
    }

    @Test
    void naoDeveCriarDividaComDadosInvalidos() {
        Jogador devedor = new Jogador("Pedro", "Navio", 100_000L);
        Jogador credor = new Jogador("Ana", "Carro", 100_000L);

        assertThrows(
            IllegalArgumentException.class,
            () -> new Divida(null, credor, 50_000L, "Aluguel")
        );

        assertThrows(
            IllegalArgumentException.class,
            () -> new Divida(devedor, devedor, 50_000L, "Aluguel")
        );

        assertThrows(
            IllegalArgumentException.class,
            () -> new Divida(devedor, credor, 0L, "Aluguel")
        );

        assertThrows(
            IllegalArgumentException.class,
            () -> new Divida(devedor, credor, 50_000L, "")
        );
    }
}
