package br.edu.ifpb.monopoly.domain;

import br.edu.ifpb.monopoly.domain.model.ResultadoDados;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class ResultadoDadosTest {

    @Test
    void deveCalcularTotalDosDados() {
        ResultadoDados resultado = new ResultadoDados(3, 5);

        assertEquals(8, resultado.getTotal());
    }

    @Test
    void deveIdentificarDadosIguais() {
        ResultadoDados resultado = new ResultadoDados(4, 4);

        assertTrue(resultado.saoIguais());
    }

    @Test
    void naoDeveIdentificarDadosDiferentesComoIguais() {
        ResultadoDados resultado = new ResultadoDados(2, 5);

        assertFalse(resultado.saoIguais());
    }

    @Test
    void naoDeveAceitarValorMenorQueUm() {
        assertThrows(IllegalArgumentException.class,
                () -> new ResultadoDados(0, 3));
    }

    @Test
    void naoDeveAceitarValorMaiorQueSeis() {
        assertThrows(IllegalArgumentException.class,
                () -> new ResultadoDados(3, 7));
    }
}
