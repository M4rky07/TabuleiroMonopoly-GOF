package br.edu.ifpb.monopoly.domain;

import br.edu.ifpb.monopoly.domain.model.Dados;
import br.edu.ifpb.monopoly.domain.model.ResultadoDados;
import org.junit.jupiter.api.Test;

import java.util.Random;

import static org.junit.jupiter.api.Assertions.*;

class DadosTest {

    @Test
    void deveLancarDoisDadosComValoresValidos() {
        Dados dados = new Dados(new Random(42));

        ResultadoDados resultado = dados.lancar();

        assertTrue(resultado.primeiroDado() >= 1);
        assertTrue(resultado.primeiroDado() <= 6);
        assertTrue(resultado.segundoDado() >= 1);
        assertTrue(resultado.segundoDado() <= 6);
    }

    @Test
    void devePermitirInjetarGeradorAleatorio() {
        Random random = new Random() {
            private int chamadas;

            @Override
            public int nextInt(int limite) {
                return chamadas++ == 0 ? 2 : 4;
            }
        };

        Dados dados = new Dados(random);

        ResultadoDados resultado = dados.lancar();

        assertEquals(3, resultado.primeiroDado());
        assertEquals(5, resultado.segundoDado());
        assertEquals(8, resultado.getTotal());
    }

    @Test
    void naoDeveAceitarGeradorAleatorioNulo() {
        assertThrows(IllegalArgumentException.class,
                () -> new Dados(null));
    }
}
