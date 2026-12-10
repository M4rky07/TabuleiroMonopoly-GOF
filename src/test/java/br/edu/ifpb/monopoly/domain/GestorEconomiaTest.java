
package br.edu.ifpb.monopoly.domain;

import br.edu.ifpb.monopoly.domain.board.Empresa;
import br.edu.ifpb.monopoly.domain.board.Melhoria;
import br.edu.ifpb.monopoly.domain.board.Terreno;
import br.edu.ifpb.monopoly.domain.model.Divida;
import br.edu.ifpb.monopoly.domain.model.Jogador;
import br.edu.ifpb.monopoly.domain.service.GestorEconomia;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class GestorEconomiaTest {

    @Test
    void deveProcessarPagamentoIntegral() {
        Jogador devedor = new Jogador("Pedro", "Carro", 100_000L);
        Jogador credor = new Jogador("Arthur", "Navio", 50_000L);

        Divida divida = new Divida(devedor, credor, 70_000L, "Aluguel");
        GestorEconomia gestor = new GestorEconomia(List.of());

        long pagamento = gestor.processarPagamento(divida);

        assertEquals(70_000L, pagamento);
        assertEquals(30_000L, devedor.getSaldo());
        assertEquals(120_000L, credor.getSaldo());
        assertTrue(divida.estaQuitada());
    }

    @Test
    void deveProcessarPagamentoParcial() {
        Jogador devedor = new Jogador("Pedro", "Carro", 30_000L);
        Jogador credor = new Jogador("Arthur", "Navio", 50_000L);

        Divida divida = new Divida(devedor, credor, 70_000L, "Aluguel");
        GestorEconomia gestor = new GestorEconomia(List.of());

        long pagamento = gestor.processarPagamento(divida);

        assertEquals(30_000L, pagamento);
        assertEquals(0L, devedor.getSaldo());
        assertEquals(80_000L, credor.getSaldo());
        assertEquals(40_000L, divida.getValorRestante());
        assertFalse(divida.estaQuitada());
    }

    @Test
    void deveProcessarPagamentoAoBanco() {
        Jogador devedor = new Jogador("Pedro", "Carro", 50_000L);

        Divida divida = new Divida(devedor, null, 30_000L, "Imposto");
        GestorEconomia gestor = new GestorEconomia(List.of());

        long pagamento = gestor.processarPagamento(divida);

        assertEquals(30_000L, pagamento);
        assertEquals(20_000L, devedor.getSaldo());
        assertTrue(divida.estaQuitada());
    }

    @Test
    void naoDeveProcessarPagamentoSemSaldo() {
        Jogador devedor = new Jogador("Pedro", "Carro", 0L);
        Jogador credor = new Jogador("Arthur", "Navio", 50_000L);

        Divida divida = new Divida(devedor, credor, 30_000L, "Aluguel");
        GestorEconomia gestor = new GestorEconomia(List.of());

        long pagamento = gestor.processarPagamento(divida);

        assertEquals(0L, pagamento);
        assertEquals(0L, devedor.getSaldo());
        assertEquals(50_000L, credor.getSaldo());
        assertEquals(30_000L, divida.getValorRestante());
    }

    @Test
    void deveRejeitarDividaNula() {
        GestorEconomia gestor = new GestorEconomia(List.of());

        assertThrows(
            IllegalArgumentException.class,
            () -> gestor.processarPagamento(null)
        );
    }

    @Test
    void deveVenderMelhoriasPorMetadeDoCusto() {
        Jogador jogador = new Jogador("Pedro", "Carro", 100_000L);
        Terreno terreno = new Terreno("Rua Azul", 100_000L, 5_000L);

        Melhoria casa = new Melhoria("Casa", 20_000L, 2_000L);
        Melhoria hotel = new Melhoria("Hotel", 50_000L, 5_000L);

        terreno.definirDono(jogador);
        terreno.adicionarMelhoria(casa);
        terreno.adicionarMelhoria(hotel);

        GestorEconomia gestor = new GestorEconomia(List.of(terreno));

        long arrecadado = gestor.venderMelhorias(jogador);

        assertEquals(35_000L, arrecadado);
        assertEquals(135_000L, jogador.getSaldo());
        assertTrue(terreno.getMelhorias().isEmpty());
    }

    @Test
    void naoDeveVenderMelhoriasDeOutroJogador() {
        Jogador dono = new Jogador("Pedro", "Carro", 100_000L);
        Jogador jogador = new Jogador("Arthur", "Navio", 100_000L);

        Terreno terreno = new Terreno("Rua Azul", 100_000L, 5_000L);
        Melhoria casa = new Melhoria("Casa", 20_000L, 2_000L);

        terreno.definirDono(dono);
        terreno.adicionarMelhoria(casa);

        GestorEconomia gestor = new GestorEconomia(List.of(terreno));

        long arrecadado = gestor.venderMelhorias(jogador);

        assertEquals(0L, arrecadado);
        assertEquals(100_000L, jogador.getSaldo());
        assertEquals(List.of(casa), terreno.getMelhorias());
    }

    @Test
    void naoDeveVenderPropriedadeSemMelhorias() {
        Jogador jogador = new Jogador("Pedro", "Carro", 100_000L);
        Terreno terreno = new Terreno("Rua Azul", 100_000L, 5_000L);

        terreno.definirDono(jogador);

        GestorEconomia gestor = new GestorEconomia(List.of(terreno));

        assertEquals(0L, gestor.venderMelhorias(jogador));
        assertEquals(100_000L, jogador.getSaldo());
    }

    @Test
    void naoDeveVenderMelhoriasDePropriedadesNaoMelhoraveis() {
        Jogador jogador = new Jogador("Pedro", "Carro", 100_000L);
        Empresa empresa = new Empresa("Companhia de Energia", 150_000L);

        empresa.definirDono(jogador);

        GestorEconomia gestor = new GestorEconomia(List.of(empresa));

        assertEquals(0L, gestor.venderMelhorias(jogador));
        assertEquals(100_000L, jogador.getSaldo());
    }

    @Test
    void deveRemoverMelhoriaMesmoQuandoValorDeVendaForZero() {
        Jogador jogador = new Jogador("Pedro", "Carro", 100_000L);
        Terreno terreno = new Terreno("Rua Azul", 100_000L, 5_000L);

        Melhoria melhoria = new Melhoria("Casa", 1L, 2_000L);

        terreno.definirDono(jogador);
        terreno.adicionarMelhoria(melhoria);

        GestorEconomia gestor = new GestorEconomia(List.of(terreno));

        assertEquals(0L, gestor.venderMelhorias(jogador));
        assertEquals(100_000L, jogador.getSaldo());
        assertTrue(terreno.getMelhorias().isEmpty());
    }
}
