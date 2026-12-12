
package br.edu.ifpb.monopoly.domain.card;

import br.edu.ifpb.monopoly.application.service.GestorEconomia;
import br.edu.ifpb.monopoly.domain.exception.PagamentoInsuficienteException;
import br.edu.ifpb.monopoly.domain.model.Jogador;
import br.edu.ifpb.monopoly.domain.rule.ContextoDeJogo;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class CartaFinanceiraTest {

    private Jogador jogador;
    private ContextoDeJogo contexto;

    @BeforeEach
    void configurar() {
        jogador = new Jogador("Arthur", "Carro", 150_000L);

        GestorEconomia gestor = new GestorEconomia();

        contexto = new ContextoDeJogo() {
            @Override
            public void bonificar(Jogador jogador, long valor) {
                gestor.bonificar(jogador, valor);
            }

            @Override
            public void cobrarImposto(Jogador jogador, long valor) {
                gestor.cobrarImposto(jogador, valor);
            }

            @Override
            public void cobrarAluguel(
                    Jogador pagador,
                    Jogador recebedor,
                    long valor) {
                gestor.cobrarAluguel(pagador, recebedor, valor);
            }

            @Override
            public void oferecerCompra(
                    Jogador jogador,
                    br.edu.ifpb.monopoly.domain.board.Propriedade propriedade) {
                throw new UnsupportedOperationException();
            }

            @Override
            public int lancarDadosParaAluguel() {
                throw new UnsupportedOperationException();
            }

            @Override
            public int contarEmpresasDo(Jogador jogador) {
                throw new UnsupportedOperationException();
            }

            @Override
            public void enviarParaPrisao(Jogador jogador) {
                throw new UnsupportedOperationException();
            }

            @Override
            public Carta sortearCarta() {
                throw new UnsupportedOperationException();
            }
        };
    }

    @Test
    void deveReceberPremioDeLoteria() {
        new CartaPremioLoteria().aplicar(jogador, contexto);

        assertEquals(180_000L, jogador.getSaldo());
    }

    @Test
    void deveReceberValorDoInvestimento() {
        new CartaInvestimento().aplicar(jogador, contexto);

        assertEquals(165_000L, jogador.getSaldo());
    }

    @Test
    void deveReceberRestituicaoDeImposto() {
        new CartaRestituicaoImposto().aplicar(jogador, contexto);

        assertEquals(160_000L, jogador.getSaldo());
    }

    @Test
    void devePagarDespesasInesperadas() {
        new CartaDespesasInesperadas().aplicar(jogador, contexto);

        assertEquals(135_000L, jogador.getSaldo());
    }

    @Test
    void devePagarReformaEmergencial() {
        new CartaReformaEmergencial().aplicar(jogador, contexto);

        assertEquals(130_000L, jogador.getSaldo());
    }

    @Test
    void devePagarMultaDeTransito() {
        new CartaMultaTransito().aplicar(jogador, contexto);

        assertEquals(140_000L, jogador.getSaldo());
    }

    @Test
    void devePagarDespesasMedicas() {
        new CartaDespesasMedicas().aplicar(jogador, contexto);

        assertEquals(125_000L, jogador.getSaldo());
    }

    @Test
    void naoDevePermitirPagamentoComSaldoInsuficiente() {
        jogador.debitar(145_000L);

        assertThrows(
            PagamentoInsuficienteException.class,
            () -> new CartaDespesasMedicas().aplicar(jogador, contexto)
        );

        assertEquals(5_000L, jogador.getSaldo());
    }

    @Test
    void naoDeveAplicarCartaComJogadorNulo() {
        assertThrows(
            IllegalArgumentException.class,
            () -> new CartaPremioLoteria().aplicar(null, contexto)
        );
    }

    @Test
    void naoDeveAplicarCartaComContextoNulo() {
        assertThrows(
            IllegalArgumentException.class,
            () -> new CartaPremioLoteria().aplicar(jogador, null)
        );
    }

    @Test
    void naoDeveCriarCartaFinanceiraComDescricaoVazia() {
        assertThrows(
            IllegalArgumentException.class,
            () -> new CartaFinanceira("", 10_000L, true)
        );
    }

    @Test
    void naoDeveCriarCartaFinanceiraComValorZero() {
        assertThrows(
            IllegalArgumentException.class,
            () -> new CartaFinanceira("Carta inválida", 0L, true)
        );
    }
}
