
package br.edu.ifpb.monopoly.domain.card;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;

import br.edu.ifpb.monopoly.application.service.GestorEconomia;
import br.edu.ifpb.monopoly.domain.model.Jogador;
import br.edu.ifpb.monopoly.domain.rule.ContextoDeJogo;

class CartaHerancaTest {

    @Test
    void deveConcederHerancaAoJogador() {
        Jogador jogador = new Jogador(
            "Arthur",
            "Carro",
            150_000L
        );

        ContextoDeJogo contexto = new ContextoDeJogo() {
            private final GestorEconomia economia =
                new GestorEconomia();

            @Override
            public void bonificar(Jogador j, long valor) {
                economia.bonificar(j, valor);
            }

            @Override
            public void cobrarImposto(Jogador j, long valor) {
                economia.cobrarImposto(j, valor);
            }

            @Override
            public void cobrarAluguel(
                Jogador pagador,
                Jogador recebedor,
                long valor
            ) {
                economia.cobrarAluguel(
                    pagador,
                    recebedor,
                    valor
                );
            }

            @Override
            public void oferecerCompra(
                Jogador j,
                br.edu.ifpb.monopoly.domain.board.Propriedade p
            ) {
                throw new UnsupportedOperationException();
            }

            @Override
            public int lancarDadosParaAluguel() {
                throw new UnsupportedOperationException();
            }

            @Override
            public int contarEmpresasDo(Jogador j) {
                throw new UnsupportedOperationException();
            }

            @Override
            public void enviarParaPrisao(Jogador j) {
                throw new UnsupportedOperationException();
            }

            @Override
            public Carta sortearCarta() {
                throw new UnsupportedOperationException();
            }
        };

        CartaHeranca carta = new CartaHeranca();

        carta.aplicar(jogador, contexto);

        assertEquals(170_000L, jogador.getSaldo());
    }

    @Test
    void deveRetornarDescricaoDaCarta() {
        CartaHeranca carta = new CartaHeranca();

        assertEquals(
            "Você recebeu uma herança inesperada. Receba R$ 200.",
            carta.descricao()
        );
    }

    @Test
    void naoDeveAceitarJogadorNulo() {
        CartaHeranca carta = new CartaHeranca();

        assertThrows(
            IllegalArgumentException.class,
            () -> carta.aplicar(null, null)
        );
    }
}
