
package br.edu.ifpb.monopoly.domain;

import br.edu.ifpb.monopoly.domain.board.Terreno;
import br.edu.ifpb.monopoly.domain.board.Melhoria;
import br.edu.ifpb.monopoly.domain.board.EstabelecimentoComercial;
import br.edu.ifpb.monopoly.domain.board.Propriedade;
import br.edu.ifpb.monopoly.domain.card.Carta;
import br.edu.ifpb.monopoly.domain.model.Jogador;
import br.edu.ifpb.monopoly.domain.rule.ContextoDeJogo;
import br.edu.ifpb.monopoly.domain.board.Melhoria;
import br.edu.ifpb.monopoly.domain.board.Terreno;
import br.edu.ifpb.monopoly.domain.board.Empresa;
import br.edu.ifpb.monopoly.domain.board.Propriedade;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class TerrenoEstabelecimentoTest {

    @Test
    void deveCobrarAluguelBaseQuandoTerrenoNaoPossuiMelhorias() {
        Terreno terreno = new Terreno("Rua Azul", 100_000L, 5_000L);
        Jogador dono = new Jogador("Pedro", "Navio", 1_000_000L);
        Jogador visitante = new Jogador("Artur", "Carro", 1_000_000L);
        ContextoFake contexto = new ContextoFake();

        terreno.definirDono(dono);
        terreno.aoParar(visitante, contexto);

        assertEquals(5_000L, contexto.valorCobrado);
    }

    @Test
    void deveSomarAcrescimosDasMelhoriasAoAluguel() {
        Terreno terreno = new Terreno("Rua Azul", 100_000L, 5_000L);
        Jogador dono = new Jogador("Pedro", "Navio", 1_000_000L);
        Jogador visitante = new Jogador("Artur", "Carro", 1_000_000L);
        ContextoFake contexto = new ContextoFake();

        terreno.definirDono(dono);

        terreno.adicionarMelhoria(
            new Melhoria("Casa", 20_000L, 2_000L)
        );

        terreno.adicionarMelhoria(
            new Melhoria("Hotel", 50_000L, 5_000L)
        );

        terreno.aoParar(visitante, contexto);

        assertEquals(12_000L, contexto.valorCobrado);
    }

    @Test
    void deveRetornarListaImutavelDeMelhorias() {
        Terreno terreno = new Terreno("Rua Azul", 100_000L, 5_000L);

        terreno.adicionarMelhoria(
            new Melhoria("Casa", 20_000L, 2_000L)
        );

        assertEquals(1, terreno.getMelhorias().size());

        assertThrows(
            UnsupportedOperationException.class,
            () -> terreno.getMelhorias().clear()
        );
    }

    @Test
    void naoDeveAceitarMelhoriaNula() {
        Terreno terreno = new Terreno("Rua Azul", 100_000L, 5_000L);

        assertThrows(
            IllegalArgumentException.class,
            () -> terreno.adicionarMelhoria(null)
        );
    }

    @Test
    void deveRemoverMelhoriaExistente() {
        Terreno terreno = new Terreno("Rua Azul", 100_000L, 5_000L);
        Melhoria casa = new Melhoria("Casa", 20_000L, 2_000L);

        terreno.adicionarMelhoria(casa);
        terreno.removerMelhoria(casa);

        assertTrue(terreno.getMelhorias().isEmpty());
        assertEquals(0L, terreno.calcularAcrescimoAluguel());
    }

    @Test
    void naoDeveRemoverMelhoriaQueNaoPertenceAoTerreno() {
        Terreno terreno = new Terreno("Rua Azul", 100_000L, 5_000L);
        Melhoria casa = new Melhoria("Casa", 20_000L, 2_000L);

        assertThrows(
            IllegalArgumentException.class,
            () -> terreno.removerMelhoria(casa)
        );
    }

    @Test
    void naoDeveRemoverMelhoriaNula() {
        Terreno terreno = new Terreno("Rua Azul", 100_000L, 5_000L);

        assertThrows(
            IllegalArgumentException.class,
            () -> terreno.removerMelhoria(null)
        );
    }

    @Test
    void deveDetectarEstouroAoSomarAcrescimosDasMelhorias() {
        Terreno terreno = new Terreno("Rua Azul", 100_000L, 5_000L);

        terreno.adicionarMelhoria(
            new Melhoria("Casa", 20_000L, Long.MAX_VALUE)
        );

        terreno.adicionarMelhoria(
            new Melhoria("Hotel", 50_000L, 1L)
        );

        assertThrows(
            ArithmeticException.class,
            terreno::calcularAcrescimoAluguel
        );
    }

    @Test
    void deveCobrarAluguelFixoDoEstabelecimentoComercial() {
        EstabelecimentoComercial estabelecimento =
            new EstabelecimentoComercial(
                "Shopping",
                200_000L,
                8_000L
            );

        Jogador dono = new Jogador("Pedro", "Navio", 1_000_000L);
        Jogador visitante = new Jogador("Artur", "Carro", 1_000_000L);
        ContextoFake contexto = new ContextoFake();

        estabelecimento.definirDono(dono);
        contexto.somaDados = 12;

        estabelecimento.aoParar(visitante, contexto);

        assertEquals(8_000L, contexto.valorCobrado);
    }

    @Test
    void deveRejeitarAluguelBaseInvalido() {
        assertThrows(
            IllegalArgumentException.class,
            () -> new Terreno("Rua Azul", 100_000L, 0L)
        );

        assertThrows(
            IllegalArgumentException.class,
            () -> new EstabelecimentoComercial(
                "Shopping",
                200_000L,
                -1L
            )
        );
    }

    @Test
    void deveRejeitarMelhoriaComDadosInvalidos() {
        assertThrows(
            IllegalArgumentException.class,
            () -> new Melhoria("", 20_000L, 2_000L)
        );

        assertThrows(
            IllegalArgumentException.class,
            () -> new Melhoria("Casa", 0L, 2_000L)
        );

        assertThrows(
            IllegalArgumentException.class,
            () -> new Melhoria("Casa", 20_000L, -1L)
        );

    }

    private static class ContextoFake implements ContextoDeJogo {

        long valorCobrado;
        int somaDados;
        int quantidadeLancamentosAluguel;
        int quantidadeEmpresas;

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
            this.valorCobrado = valor;
        }

        @Override
        public void oferecerCompra(Jogador jogador, Propriedade propriedade) {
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
