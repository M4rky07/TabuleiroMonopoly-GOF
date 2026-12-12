package br.edu.ifpb.monopoly.domain;

import br.edu.ifpb.monopoly.domain.board.Casa;
import br.edu.ifpb.monopoly.domain.board.CasaDescanso;
import br.edu.ifpb.monopoly.domain.board.CasaImposto;
import br.edu.ifpb.monopoly.domain.board.CasaInicio;
import br.edu.ifpb.monopoly.domain.board.CasaPrisao;
import br.edu.ifpb.monopoly.domain.board.CasaSorteReves;
import br.edu.ifpb.monopoly.domain.board.CasaVisitaPrisao;
import br.edu.ifpb.monopoly.domain.board.ConfiguracaoTabuleiro;
import br.edu.ifpb.monopoly.domain.board.Empresa;
import br.edu.ifpb.monopoly.domain.board.EstabelecimentoComercial;
import br.edu.ifpb.monopoly.domain.board.Propriedade;
import br.edu.ifpb.monopoly.domain.board.Tabuleiro;
import br.edu.ifpb.monopoly.domain.board.Terreno;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class ConfiguracaoTabuleiroTest {

    @Test
    void deveCriarTabuleiroCom24Casas() {
        Tabuleiro tabuleiro = ConfiguracaoTabuleiro.criar();

        assertEquals(24, tabuleiro.getQuantidadeCasas());
        assertEquals(24, tabuleiro.getCasas().size());
    }

    @Test
    void devePosicionarCasasEspeciaisCorretamente() {
        Tabuleiro tabuleiro = ConfiguracaoTabuleiro.criar();

        assertInstanceOf(CasaInicio.class, tabuleiro.getCasa(0));
        assertInstanceOf(CasaSorteReves.class, tabuleiro.getCasa(2));
        assertInstanceOf(CasaImposto.class, tabuleiro.getCasa(5));
        assertInstanceOf(CasaVisitaPrisao.class, tabuleiro.getCasa(10));
        assertInstanceOf(CasaDescanso.class, tabuleiro.getCasa(12));
        assertInstanceOf(CasaSorteReves.class, tabuleiro.getCasa(13));
        assertInstanceOf(CasaImposto.class, tabuleiro.getCasa(16));
        assertInstanceOf(CasaDescanso.class, tabuleiro.getCasa(21));
        assertInstanceOf(CasaPrisao.class, tabuleiro.getCasa(23));
    }

    @Test
    void deveCriarNoveTerrenos() {
        Tabuleiro tabuleiro = ConfiguracaoTabuleiro.criar();

        long quantidade = tabuleiro.getCasas().stream()
                .filter(Terreno.class::isInstance)
                .count();

        assertEquals(9, quantidade);
    }

    @Test
    void deveCriarDoisEstabelecimentosComerciais() {
        Tabuleiro tabuleiro = ConfiguracaoTabuleiro.criar();

        long quantidade = tabuleiro.getCasas().stream()
                .filter(EstabelecimentoComercial.class::isInstance)
                .count();

        assertEquals(2, quantidade);
    }

    @Test
    void deveCriarDuasEmpresas() {
        Tabuleiro tabuleiro = ConfiguracaoTabuleiro.criar();

        long quantidade = tabuleiro.getCasas().stream()
                .filter(Empresa.class::isInstance)
                .count();

        assertEquals(2, quantidade);
    }

    @Test
    void deveCriarQuatroCasasDeSorteOuReves() {
        Tabuleiro tabuleiro = ConfiguracaoTabuleiro.criar();

        long quantidade = tabuleiro.getCasas().stream()
                .filter(CasaSorteReves.class::isInstance)
                .count();

        assertEquals(4, quantidade);
    }

    @Test
    void deveAplicarValoresCorretosAosTerrenos() {
        Tabuleiro tabuleiro = ConfiguracaoTabuleiro.criar();

        Terreno bairroCentral = (Terreno) tabuleiro.getCasa(1);
        Terreno vilaNova = (Terreno) tabuleiro.getCasa(4);
        Terreno centroNobre = (Terreno) tabuleiro.getCasa(22);

        assertAll(
                () -> assertEquals("Bairro Central", bairroCentral.getNome()),
                () -> assertEquals(20_000L, bairroCentral.getPreco()),
                () -> assertEquals(3_000L, bairroCentral.getAluguelBase()),
                () -> assertEquals("Vila Nova", vilaNova.getNome()),
                () -> assertEquals(22_000L, vilaNova.getPreco()),
                () -> assertEquals(3_500L, vilaNova.getAluguelBase()),
                () -> assertEquals("Centro Nobre", centroNobre.getNome()),
                () -> assertEquals(45_000L, centroNobre.getPreco()),
                () -> assertEquals(8_000L, centroNobre.getAluguelBase())
        );
    }

    @Test
    void deveAplicarValoresCorretosAosImpostos() {
        Tabuleiro tabuleiro = ConfiguracaoTabuleiro.criar();

        CasaImposto primeiroImposto = (CasaImposto) tabuleiro.getCasa(5);
        CasaImposto segundoImposto = (CasaImposto) tabuleiro.getCasa(16);

        assertEquals(10_000L, primeiroImposto.getValorImposto());
        assertEquals(20_000L, segundoImposto.getValorImposto());
    }

    @Test
    void deveAplicarPrecosCorretosAsEmpresas() {
        Tabuleiro tabuleiro = ConfiguracaoTabuleiro.criar();

        Empresa energia = (Empresa) tabuleiro.getCasa(8);
        Empresa transporte = (Empresa) tabuleiro.getCasa(18);

        assertEquals(45_000L, energia.getPreco());
        assertEquals(45_000L, transporte.getPreco());
    }

    @Test
    void naoDevePermitirAlterarCasasDoTabuleiroConfigurado() {
        Tabuleiro tabuleiro = ConfiguracaoTabuleiro.criar();

        assertThrows(
                UnsupportedOperationException.class,
                () -> tabuleiro.getCasas().add(new CasaInicio())
        );
    }
}
