
package br.edu.ifpb.monopoly.domain.card;

import static org.junit.jupiter.api.Assertions.*;

import java.util.Arrays;
import java.util.List;
import java.util.Random;

import org.junit.jupiter.api.Test;

class BaralhoTest {

    private Carta criarCarta(String descricao) {
        return new Carta() {
            @Override
            public String descricao() {
                return descricao;
            }

            @Override
            public void aplicar(
                br.edu.ifpb.monopoly.domain.model.Jogador jogador,
                br.edu.ifpb.monopoly.domain.rule.ContextoDeJogo contexto
            ) {
                // Não precisamos executar efeitos nos testes do baralho.
            }
        };
    }

    @Test
    void deveCriarBaralhoComCartasValidas() {
        List<Carta> cartas = List.of(
            criarCarta("Carta 1"),
            criarCarta("Carta 2")
        );

        Baralho baralho = new Baralho(cartas, new Random(1));

        assertEquals(2, baralho.getQuantidadeCartas());
    }

    @Test
    void deveImpedirCriacaoDeBaralhoComListaNula() {
        assertThrows(
            IllegalArgumentException.class,
            () -> new Baralho(null)
        );
    }

    @Test
    void deveImpedirCriacaoDeBaralhoVazio() {
        assertThrows(
            IllegalArgumentException.class,
            () -> new Baralho(List.of())
        );
    }

    @Test
    void deveImpedirCartasNulasNoBaralho() {
        List<Carta> cartas = Arrays.asList(
            criarCarta("Carta 1"),
            null
        );

        assertThrows(
            IllegalArgumentException.class,
            () -> new Baralho(cartas)
        );
    }

    @Test
    void deveImpedirGeradorAleatorioNulo() {
        List<Carta> cartas = List.of(
            criarCarta("Carta 1")
        );

        assertThrows(
            IllegalArgumentException.class,
            () -> new Baralho(cartas, null)
        );
    }

    @Test
    void deveSortearTodasAsCartasAntesDeRepetir() {
        Carta carta1 = criarCarta("Carta 1");
        Carta carta2 = criarCarta("Carta 2");
        Carta carta3 = criarCarta("Carta 3");

        List<Carta> cartas = List.of(carta1, carta2, carta3);

        Baralho baralho = new Baralho(cartas, new Random(1));

        Carta sorteada1 = baralho.sortearCarta();
        Carta sorteada2 = baralho.sortearCarta();
        Carta sorteada3 = baralho.sortearCarta();

        List<Carta> sorteadas = List.of(
            sorteada1,
            sorteada2,
            sorteada3
        );

        assertEquals(3, sorteadas.size());
        assertTrue(sorteadas.contains(carta1));
        assertTrue(sorteadas.contains(carta2));
        assertTrue(sorteadas.contains(carta3));
    }

    @Test
    void deveContinuarSorteandoDepoisDeEsgotarOBaralho() {
        Carta carta1 = criarCarta("Carta 1");
        Carta carta2 = criarCarta("Carta 2");

        Baralho baralho = new Baralho(
            List.of(carta1, carta2),
            new Random(1)
        );

        baralho.sortearCarta();
        baralho.sortearCarta();

        Carta novaCarta = baralho.sortearCarta();

        assertTrue(
            novaCarta == carta1 || novaCarta == carta2
        );
    }
}
