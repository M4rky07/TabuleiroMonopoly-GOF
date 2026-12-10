
package br.edu.ifpb.monopoly.domain;

import br.edu.ifpb.monopoly.domain.board.Empresa;
import br.edu.ifpb.monopoly.domain.board.Propriedade;
import br.edu.ifpb.monopoly.domain.card.Carta;
import br.edu.ifpb.monopoly.domain.model.Jogador;
import br.edu.ifpb.monopoly.domain.rule.ContextoDeJogo;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class PropriedadeTest {

    @Test
    void deveOferecerCompraQuandoPropriedadeNaoTemDono() {
        Empresa empresa = new Empresa("Companhia de Energia", 150_000L);
        Jogador jogador = new Jogador("Artur", "Carro", 1_000_000L);
        ContextoFake contexto = new ContextoFake();

        empresa.aoParar(jogador, contexto);

        assertEquals(1, contexto.quantidadeOfertas);
        assertEquals(empresa, contexto.propriedadeOferecida);
        assertEquals(0, contexto.quantidadeCobrancas);
    }

    @Test
    void naoDeveCobrarAluguelDoProprioDono() {
        Empresa empresa = new Empresa("Companhia de Energia", 150_000L);
        Jogador jogador = new Jogador("Artur", "Carro", 1_000_000L);
        ContextoFake contexto = new ContextoFake();

        empresa.definirDono(jogador);
        empresa.aoParar(jogador, contexto);

        assertEquals(0, contexto.quantidadeCobrancas);
    }

    @Test
    void deveCobrarAluguelQuandoPropriedadePertenceAOutroJogador() {
        Empresa empresa = new Empresa("Companhia de Energia", 150_000L);
        Jogador dono = new Jogador("Pedro", "Navio", 1_000_000L);
        Jogador visitante = new Jogador("Artur", "Carro", 1_000_000L);
        ContextoFake contexto = new ContextoFake();

        empresa.definirDono(dono);
        contexto.somaDados = 7;
        contexto.quantidadeEmpresas = 1;

        empresa.aoParar(visitante, contexto);

        assertEquals(1, contexto.quantidadeCobrancas);
        assertEquals(28L, contexto.valorCobrado);
        assertEquals(visitante, contexto.pagador);
        assertEquals(dono, contexto.recebedor);
    }

    @Test
    void deveMultiplicarPorDezQuandoDonoPossuiDuasEmpresas() {
        Empresa empresa = new Empresa("Companhia de Energia", 150_000L);
        Jogador dono = new Jogador("Pedro", "Navio", 1_000_000L);
        Jogador visitante = new Jogador("Artur", "Carro", 1_000_000L);
        ContextoFake contexto = new ContextoFake();

        empresa.definirDono(dono);
        contexto.somaDados = 8;
        contexto.quantidadeEmpresas = 2;

        empresa.aoParar(visitante, contexto);

        assertEquals(80L, contexto.valorCobrado);
    }

    @Test
    void deveUsarNovoLancamentoDosDadosParaCalcularAluguel() {
        Empresa empresa = new Empresa("Companhia de Energia", 150_000L);
        Jogador dono = new Jogador("Pedro", "Navio", 1_000_000L);
        Jogador visitante = new Jogador("Artur", "Carro", 1_000_000L);
        ContextoFake contexto = new ContextoFake();

        empresa.definirDono(dono);


        // Resultado do novo lançamento para calcular o aluguel.
        contexto.somaDados = 9;
        contexto.quantidadeEmpresas = 1;

        empresa.aoParar(visitante, contexto);

        assertEquals(36L, contexto.valorCobrado);
        assertEquals(1, contexto.quantidadeLancamentosAluguel);
    }

    @Test
    void deveRejeitarSomaDeDadosInvalida() {
        Empresa empresa = new Empresa("Companhia de Energia", 150_000L);
        Jogador dono = new Jogador("Pedro", "Navio", 1_000_000L);
        Jogador visitante = new Jogador("Artur", "Carro", 1_000_000L);
        ContextoFake contexto = new ContextoFake();

        empresa.definirDono(dono);
        contexto.somaDados = 0;
        contexto.quantidadeEmpresas = 1;

        assertThrows(
            IllegalStateException.class,
            () -> empresa.aoParar(visitante, contexto)
        );
    }

    @Test
    void deveRejeitarQuantidadeInvalidaDeEmpresas() {
        Empresa empresa = new Empresa("Companhia de Energia", 150_000L);
        Jogador dono = new Jogador("Pedro", "Navio", 1_000_000L);
        Jogador visitante = new Jogador("Artur", "Carro", 1_000_000L);
        ContextoFake contexto = new ContextoFake();

        empresa.definirDono(dono);
        contexto.somaDados = 7;
        contexto.quantidadeEmpresas = 0;

        assertThrows(
            IllegalStateException.class,
            () -> empresa.aoParar(visitante, contexto)
        );
    }



    @Test
    void deveTransferirPropriedadeParaOutroJogador() {
        Empresa empresa = new Empresa("Companhia de Energia", 150_000L);
        Jogador donoOriginal = new Jogador("Pedro", "Navio", 1_000_000L);
        Jogador novoDono = new Jogador("Artur", "Carro", 1_000_000L);

        empresa.definirDono(donoOriginal);
        empresa.transferirPara(novoDono);

        assertEquals(novoDono, empresa.getDono());
        assertFalse(empresa.estaDisponivel());
    }

    @Test
    void deveDevolverPropriedadeAoBanco() {
        Empresa empresa = new Empresa("Companhia de Energia", 150_000L);
        Jogador dono = new Jogador("Pedro", "Navio", 1_000_000L);

        empresa.definirDono(dono);
        empresa.devolverAoBanco();

        assertNull(empresa.getDono());
        assertTrue(empresa.estaDisponivel());
    }

    @Test
    void naoDeveTransferirPropriedadeParaDonoNulo() {
        Empresa empresa = new Empresa("Companhia de Energia", 150_000L);
        Jogador dono = new Jogador("Pedro", "Navio", 1_000_000L);

        empresa.definirDono(dono);

        assertThrows(
            IllegalArgumentException.class,
            () -> empresa.transferirPara(null)
        );

        assertEquals(dono, empresa.getDono());
    }

    @Test
    void naoDeveDevolverPropriedadeQueJaPertenceAoBanco() {
        Empresa empresa = new Empresa("Companhia de Energia", 150_000L);

        assertThrows(
            IllegalStateException.class,
            empresa::devolverAoBanco
        );
    }

    @Test
    void naoDeveTransferirPropriedadeSemDono() {
        Empresa empresa = new Empresa("Companhia de Energia", 150_000L);
        Jogador novoDono = new Jogador("Artur", "Carro", 1_000_000L);

        assertThrows(
            IllegalStateException.class,
            () -> empresa.transferirPara(novoDono)
        );
    }


    private static class ContextoFake implements ContextoDeJogo {

        int quantidadeOfertas;
        int quantidadeCobrancas;

        int somaDados;
        int quantidadeLancamentosAluguel;
        int quantidadeEmpresas;

        long valorCobrado;

        Jogador pagador;
        Jogador recebedor;

        Propriedade propriedadeOferecida;

        @Override
        public void bonificar(Jogador jogador, long valor) {
        }

        @Override
        public void cobrarImposto(Jogador jogador, long valor) {
        }

        @Override
        public void cobrarAluguel(
            Jogador pagador,
            Jogador recebedor,
            long valor
        ) {
            this.quantidadeCobrancas++;
            this.pagador = pagador;
            this.recebedor = recebedor;
            this.valorCobrado = valor;
        }

        @Override
        public void oferecerCompra(Jogador jogador, Propriedade propriedade) {
            this.quantidadeOfertas++;
            this.propriedadeOferecida = propriedade;
        }

        @Override
        public int lancarDadosParaAluguel() {
            quantidadeLancamentosAluguel++;
            return somaDados;
        }

        @Override
        public int contarEmpresasDo(Jogador jogador) {
            return quantidadeEmpresas;
        }

        @Override
        public void enviarParaPrisao(Jogador jogador) {
        }

        @Override
        public Carta sortearCarta() {
            return null;
        }
    }
}
