
package br.edu.ifpb.monopoly.domain;

import br.edu.ifpb.monopoly.domain.board.*;
import br.edu.ifpb.monopoly.domain.card.Carta;
import br.edu.ifpb.monopoly.domain.model.Jogador;
import br.edu.ifpb.monopoly.domain.rule.ContextoDeJogo;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class CasasTest {

    @Test
    void deveValidarNomeDaCasa() {
        assertThrows(
            IllegalArgumentException.class,
            () -> new CasaDescanso("")
        );

        assertThrows(
            IllegalArgumentException.class,
            () -> new CasaDescanso(null)
        );
    }

    @Test
    void deveRetornarNomeDaCasa() {
        CasaDescanso casa = new CasaDescanso("Estacionamento");

        assertEquals("Estacionamento", casa.getNome());
    }

    @Test
    void passagemPadraoNaoDeveProduzirEfeito() {
        Casa casa = new Casa("Casa de teste") {
            @Override
            public void aoParar(Jogador jogador, ContextoDeJogo contexto) {
            }
        };

        ContextoFake contexto = new ContextoFake();
        Jogador jogador = criarJogador();

        casa.aoPassar(jogador, contexto);

        assertEquals(0, contexto.quantidadeBonificacoes);
    }

    @Test
    void casaInicioDeveBonificarAoPassar() {
        CasaInicio inicio = new CasaInicio();
        ContextoFake contexto = new ContextoFake();
        Jogador jogador = criarJogador();

        inicio.aoPassar(jogador, contexto);

        assertEquals(1, contexto.quantidadeBonificacoes);
        assertEquals(20_000L, contexto.valorBonificacao);
        assertEquals(jogador, contexto.jogadorBonificado);
    }

    @Test
    void casaInicioNaoDeveBonificarAoParar() {
        CasaInicio inicio = new CasaInicio();
        ContextoFake contexto = new ContextoFake();

        inicio.aoParar(criarJogador(), contexto);

        assertEquals(0, contexto.quantidadeBonificacoes);
    }

    @Test
    void casaDescansoNaoDeveProduzirEfeitos() {
        CasaDescanso descanso = new CasaDescanso("Descanso");
        ContextoFake contexto = new ContextoFake();

        descanso.aoParar(criarJogador(), contexto);

        assertEquals(0, contexto.quantidadeBonificacoes);
        assertEquals(0, contexto.quantidadeImpostos);
        assertEquals(0, contexto.quantidadeEnviosPrisao);
    }

    @Test
    void casaImpostoDeveCobrarValorConfigurado() {
        CasaImposto imposto = new CasaImposto("Imposto", 5_000L);
        ContextoFake contexto = new ContextoFake();
        Jogador jogador = criarJogador();

        imposto.aoParar(jogador, contexto);

        assertEquals(1, contexto.quantidadeImpostos);
        assertEquals(5_000L, contexto.valorImposto);
        assertEquals(jogador, contexto.jogadorCobrado);
    }

    @Test
    void casaImpostoDeveRejeitarValorInvalido() {
        assertThrows(
            IllegalArgumentException.class,
            () -> new CasaImposto("Imposto", 0L)
        );

        assertThrows(
            IllegalArgumentException.class,
            () -> new CasaImposto("Imposto", -100L)
        );
    }

    @Test
    void casaPrisaoDeveEnviarJogadorParaPrisao() {
        CasaPrisao prisao = new CasaPrisao();
        ContextoFake contexto = new ContextoFake();
        Jogador jogador = criarJogador();

        prisao.aoParar(jogador, contexto);

        assertEquals(1, contexto.quantidadeEnviosPrisao);
        assertEquals(jogador, contexto.jogadorEnviadoPrisao);
    }

    @Test
    void casaSorteRevesDeveSortearEAplicarCarta() {
        CasaSorteReves casa = new CasaSorteReves();
        ContextoFake contexto = new ContextoFake();
        Jogador jogador = criarJogador();

        Carta carta = new Carta() {
            @Override
            public String descricao() {
                return "Receba R$ 100";
            }

            @Override
            public void aplicar(
                Jogador jogador,
                ContextoDeJogo contexto
            ) {
                contexto.bonificar(jogador, 10_000L);
            }
        };

        contexto.cartaSorteada = carta;

        casa.aoParar(jogador, contexto);

        assertEquals(1, contexto.quantidadeSorteios);
        assertEquals(1, contexto.quantidadeBonificacoes);
        assertEquals(10_000L, contexto.valorBonificacao);
        assertEquals(jogador, contexto.jogadorBonificado);
    }

    private Jogador criarJogador() {
        return new Jogador("Artur", "Carro", 1_000_000L);
    }

    private static class ContextoFake implements ContextoDeJogo {

        int quantidadeBonificacoes;
        int quantidadeImpostos;
        int quantidadeEnviosPrisao;
        int quantidadeSorteios;

        long valorBonificacao;
        long valorImposto;

        Jogador jogadorBonificado;
        Jogador jogadorCobrado;
        Jogador jogadorEnviadoPrisao;

        Carta cartaSorteada;

        @Override
        public void bonificar(Jogador jogador, long valor) {
            quantidadeBonificacoes++;
            valorBonificacao = valor;
            jogadorBonificado = jogador;
        }

        @Override
        public void cobrarImposto(Jogador jogador, long valor) {
            quantidadeImpostos++;
            valorImposto = valor;
            jogadorCobrado = jogador;
        }

        @Override
        public void cobrarAluguel(
            Jogador pagador,
            Jogador recebedor,
            long valor
        ) {
        }

        @Override
        public void oferecerCompra(
            Jogador jogador,
            Propriedade propriedade
        ) {
        }

        @Override
        public int lancarDadosParaAluguel() {
            return 0;
        }

        @Override
        public int contarEmpresasDo(Jogador jogador) {
            return 0;
        }

        @Override
        public void enviarParaPrisao(Jogador jogador) {
            quantidadeEnviosPrisao++;
            jogadorEnviadoPrisao = jogador;
        }

        @Override
        public Carta sortearCarta() {
            quantidadeSorteios++;
            return cartaSorteada;
        }
    }
}
