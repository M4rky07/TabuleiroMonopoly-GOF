
package br.edu.ifpb.monopoly.domain;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.Test;

import br.edu.ifpb.monopoly.application.service.GestorEconomia;
import br.edu.ifpb.monopoly.domain.board.Casa;
import br.edu.ifpb.monopoly.domain.board.CasaInicio;
import br.edu.ifpb.monopoly.domain.board.Empresa;
import br.edu.ifpb.monopoly.domain.board.Melhoria;
import br.edu.ifpb.monopoly.domain.board.Propriedade;
import br.edu.ifpb.monopoly.domain.board.Tabuleiro;
import br.edu.ifpb.monopoly.domain.board.Terreno;
import br.edu.ifpb.monopoly.domain.model.Divida;
import br.edu.ifpb.monopoly.domain.model.Jogador;
import br.edu.ifpb.monopoly.domain.model.SituacaoJogador;

class GestorEconomiaTest {

    @Test
    void deveProcessarPagamentoIntegral() {
        Jogador devedor = new Jogador("Pedro", "Carro", 100_000L);
        Jogador credor = new Jogador("Arthur", "Navio", 50_000L);

        Divida divida = new Divida(devedor, credor, 70_000L, "Aluguel");
        GestorEconomia gestor = new GestorEconomia(criarTabuleiro());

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
        GestorEconomia gestor = new GestorEconomia(criarTabuleiro());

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
        GestorEconomia gestor = new GestorEconomia(criarTabuleiro());

        long pagamento = gestor.processarPagamento(divida);

        assertEquals(30_000L, pagamento);
        assertEquals(20_000L, devedor.getSaldo());
        assertTrue(divida.estaQuitada());
    }

    @Test
    void devePreservarEstadoFinanceiroQuandoCreditoDoCredorEstoura() {
        Jogador devedor = new Jogador("Pedro", "Carro", 100L);
        Jogador credor = new Jogador("Arthur", "Navio", Long.MAX_VALUE - 10L);
        Divida divida = new Divida(devedor, credor, 20L, "Aluguel");
        GestorEconomia gestor = new GestorEconomia(criarTabuleiro());

        assertThrows(
            ArithmeticException.class,
            () -> gestor.processarPagamento(divida)
        );

        assertEquals(100L, devedor.getSaldo());
        assertEquals(Long.MAX_VALUE - 10L, credor.getSaldo());
        assertEquals(20L, divida.getValorRestante());
        assertFalse(divida.estaQuitada());
    }

    @Test
    void naoDeveProcessarPagamentoSemSaldo() {
        Jogador devedor = new Jogador("Pedro", "Carro", 0L);
        Jogador credor = new Jogador("Arthur", "Navio", 50_000L);

        Divida divida = new Divida(devedor, credor, 30_000L, "Aluguel");
        GestorEconomia gestor = new GestorEconomia(criarTabuleiro());

        long pagamento = gestor.processarPagamento(divida);

        assertEquals(0L, pagamento);
        assertEquals(0L, devedor.getSaldo());
        assertEquals(50_000L, credor.getSaldo());
        assertEquals(30_000L, divida.getValorRestante());
    }

    @Test
    void deveRejeitarDividaNula() {
        GestorEconomia gestor = new GestorEconomia(criarTabuleiro());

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

        GestorEconomia gestor = new GestorEconomia(
            criarTabuleiro(terreno)
        );

        long arrecadado = gestor.venderMelhorias(jogador);

        assertEquals(35_000L, arrecadado);
        assertEquals(135_000L, jogador.getSaldo());
        assertTrue(terreno.getMelhorias().isEmpty());
    }

    @Test
    void devePreservarSaldoEMelhoriasQuandoCreditoTotalEstoura() {
        Jogador jogador = new Jogador("Pedro", "Carro", Long.MAX_VALUE - 5L);
        Terreno primeiroTerreno = new Terreno("Rua Azul", 100_000L, 5_000L);
        Terreno segundoTerreno = new Terreno("Rua Verde", 100_000L, 5_000L);
        Melhoria primeiraMelhoria = new Melhoria("Casa", 10L, 1L);
        Melhoria segundaMelhoria = new Melhoria("Hotel", 10L, 1L);

        primeiroTerreno.definirDono(jogador);
        segundoTerreno.definirDono(jogador);
        primeiroTerreno.adicionarMelhoria(primeiraMelhoria);
        segundoTerreno.adicionarMelhoria(segundaMelhoria);

        GestorEconomia gestor = new GestorEconomia(
            criarTabuleiro(primeiroTerreno, segundoTerreno)
        );

        assertThrows(
            ArithmeticException.class,
            () -> gestor.venderMelhorias(jogador)
        );

        assertEquals(Long.MAX_VALUE - 5L, jogador.getSaldo());
        assertEquals(List.of(primeiraMelhoria), primeiroTerreno.getMelhorias());
        assertEquals(List.of(segundaMelhoria), segundoTerreno.getMelhorias());
    }

    @Test
    void devePreservarSaldoEMelhoriasQuandoSomaDasVendasEstoura() {
        Jogador jogador = new Jogador("Pedro", "Carro", 100L);
        Terreno primeiroTerreno = new Terreno("Rua Azul", 100_000L, 5_000L);
        Terreno segundoTerreno = new Terreno("Rua Verde", 100_000L, 5_000L);
        Terreno terceiroTerreno = new Terreno("Rua Vermelha", 100_000L, 5_000L);
        Melhoria primeiraMelhoria = new Melhoria("Casa 1", Long.MAX_VALUE, 1L);
        Melhoria segundaMelhoria = new Melhoria("Casa 2", Long.MAX_VALUE, 1L);
        Melhoria terceiraMelhoria = new Melhoria("Casa 3", Long.MAX_VALUE, 1L);

        primeiroTerreno.definirDono(jogador);
        segundoTerreno.definirDono(jogador);
        terceiroTerreno.definirDono(jogador);
        primeiroTerreno.adicionarMelhoria(primeiraMelhoria);
        segundoTerreno.adicionarMelhoria(segundaMelhoria);
        terceiroTerreno.adicionarMelhoria(terceiraMelhoria);

        GestorEconomia gestor = new GestorEconomia(
            criarTabuleiro(primeiroTerreno, segundoTerreno, terceiroTerreno)
        );

        assertThrows(
            ArithmeticException.class,
            () -> gestor.venderMelhorias(jogador)
        );

        assertEquals(100L, jogador.getSaldo());
        assertEquals(List.of(primeiraMelhoria), primeiroTerreno.getMelhorias());
        assertEquals(List.of(segundaMelhoria), segundoTerreno.getMelhorias());
        assertEquals(List.of(terceiraMelhoria), terceiroTerreno.getMelhorias());
    }

    @Test
    void devePreservarSaldoEMelhoriaQuandoValidacaoDaMelhoriaFalha() {
        Jogador jogador = new Jogador("Pedro", "Carro", 100L);
        Melhoria melhoria = new Melhoria("Casa", 20L, 2L);
        Terreno terreno = new TerrenoComMelhoriasInstaveis(
            "Rua Azul",
            100_000L,
            5_000L
        );
        terreno.definirDono(jogador);
        terreno.adicionarMelhoria(melhoria);

        GestorEconomia gestor = new GestorEconomia(criarTabuleiro(terreno));

        assertThrows(
            IllegalStateException.class,
            () -> gestor.venderMelhorias(jogador)
        );

        assertEquals(100L, jogador.getSaldo());
        assertEquals(List.of(melhoria), melhoriasReais(terreno));
    }

    @Test
    void naoDeveVenderMelhoriasDeOutroJogador() {
        Jogador dono = new Jogador("Pedro", "Carro", 100_000L);
        Jogador jogador = new Jogador("Arthur", "Navio", 100_000L);

        Terreno terreno = new Terreno("Rua Azul", 100_000L, 5_000L);
        Melhoria casa = new Melhoria("Casa", 20_000L, 2_000L);

        terreno.definirDono(dono);
        terreno.adicionarMelhoria(casa);

        GestorEconomia gestor = new GestorEconomia(
            criarTabuleiro(terreno)
        );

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

        GestorEconomia gestor = new GestorEconomia(
            criarTabuleiro(terreno)
        );

        assertEquals(0L, gestor.venderMelhorias(jogador));
        assertEquals(100_000L, jogador.getSaldo());
    }

    @Test
    void naoDeveVenderMelhoriasDePropriedadesNaoMelhoraveis() {
        Jogador jogador = new Jogador("Pedro", "Carro", 100_000L);
        Empresa empresa = new Empresa("Companhia de Energia", 150_000L);

        empresa.definirDono(jogador);

        GestorEconomia gestor = new GestorEconomia(
            criarTabuleiro(empresa)
        );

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

        GestorEconomia gestor = new GestorEconomia(
            criarTabuleiro(terreno)
        );

        assertEquals(0L, gestor.venderMelhorias(jogador));
        assertEquals(100_000L, jogador.getSaldo());
        assertTrue(terreno.getMelhorias().isEmpty());
    }


    @Test
    void deveTransferirPropriedadesParaOCredor() {
        Jogador devedor = new Jogador("Pedro", "Carro", 0L);
        Jogador credor = new Jogador("Arthur", "Navio", 100_000L);

        Terreno terreno = new Terreno("Rua Azul", 100_000L, 5_000L);
        Empresa empresa = new Empresa("Companhia de Energia", 150_000L);

        terreno.definirDono(devedor);
        empresa.definirDono(devedor);

        Divida divida = new Divida(devedor, credor, 50_000L, "Aluguel");

        GestorEconomia gestor = new GestorEconomia(
            criarTabuleiro(terreno, empresa)
        );

        gestor.transferirPropriedades(divida);

        assertSame(credor, terreno.getDono());
        assertSame(credor, empresa.getDono());
    }

    @Test
    void deveDevolverPropriedadesAoBanco() {
        Jogador devedor = new Jogador("Pedro", "Carro", 0L);

        Terreno terreno = new Terreno("Rua Azul", 100_000L, 5_000L);
        Empresa empresa = new Empresa("Companhia de Energia", 150_000L);

        terreno.definirDono(devedor);
        empresa.definirDono(devedor);

        Divida divida = new Divida(devedor, null, 50_000L, "Imposto");

        GestorEconomia gestor = new GestorEconomia(
            criarTabuleiro(terreno, empresa)
        );

        gestor.transferirPropriedades(divida);

        assertNull(terreno.getDono());
        assertNull(empresa.getDono());
        assertTrue(terreno.estaDisponivel());
        assertTrue(empresa.estaDisponivel());
    }

    @Test
    void naoDeveTransferirPropriedadesDeOutroJogador() {
        Jogador devedor = new Jogador("Pedro", "Carro", 0L);
        Jogador outroJogador = new Jogador("Arthur", "Navio", 100_000L);
        Jogador credor = new Jogador("Maria", "Chapéu", 100_000L);

        Terreno terreno = new Terreno("Rua Azul", 100_000L, 5_000L);

        terreno.definirDono(outroJogador);

        Divida divida = new Divida(devedor, credor, 50_000L, "Aluguel");

        GestorEconomia gestor = new GestorEconomia(
            criarTabuleiro(terreno)
        );

        gestor.transferirPropriedades(divida);

        assertSame(outroJogador, terreno.getDono());
    }

    @Test
    void naoDeveTransferirPropriedadesDeDividaQuitada() {
        Jogador devedor = new Jogador("Pedro", "Carro", 100_000L);
        Jogador credor = new Jogador("Arthur", "Navio", 100_000L);

        Terreno terreno = new Terreno("Rua Azul", 100_000L, 5_000L);
        terreno.definirDono(devedor);

        Divida divida = new Divida(devedor, credor, 50_000L, "Aluguel");
        divida.registrarPagamento(50_000L);

        GestorEconomia gestor = new GestorEconomia(
            criarTabuleiro(terreno)
        );

        assertThrows(
            IllegalStateException.class,
            () -> gestor.transferirPropriedades(divida)
        );

        assertSame(devedor, terreno.getDono());
    }

    private static Tabuleiro criarTabuleiro(Propriedade... propriedades) {
        List<Casa> casas = new ArrayList<>();

        casas.add(new CasaInicio());
        casas.add(new CasaInicio());
        casas.addAll(List.of(propriedades));

        return new Tabuleiro(casas);

    }


    @Test
void deveProcessarFalenciaETransferirPropriedadesAoCredor() {
    Jogador devedor = new Jogador("Pedro", "Carro", 10_000L);
    Jogador credor = new Jogador("Arthur", "Navio", 100_000L);

    Terreno terreno = new Terreno("Rua Azul", 100_000L, 5_000L);
    Melhoria casa = new Melhoria("Casa", 20_000L, 2_000L);

    terreno.definirDono(devedor);
    terreno.adicionarMelhoria(casa);

    Divida divida = new Divida(devedor, credor, 50_000L, "Aluguel");

    GestorEconomia gestor = new GestorEconomia(
        criarTabuleiro(terreno)
    );

    boolean faliu = gestor.processarFalencia(divida);

    assertTrue(faliu);
    assertEquals(0L, devedor.getSaldo());
    assertEquals(120_000L, credor.getSaldo());
    assertEquals(30_000L, divida.getValorRestante());
    assertEquals(SituacaoJogador.FALIDO, devedor.getSituacao());
    assertSame(credor, terreno.getDono());
    assertTrue(terreno.getMelhorias().isEmpty());
    }



    @Test
void naoDeveDeclararFalenciaQuandoVendaDasMelhoriasQuitarDivida() {
    Jogador devedor = new Jogador("Pedro", "Carro", 0L);
    Jogador credor = new Jogador("Arthur", "Navio", 100_000L);

    Terreno terreno = new Terreno("Rua Azul", 100_000L, 5_000L);
    Melhoria casa = new Melhoria("Casa", 100_000L, 2_000L);

    terreno.definirDono(devedor);
    terreno.adicionarMelhoria(casa);

    Divida divida = new Divida(devedor, credor, 40_000L, "Aluguel");

    GestorEconomia gestor = new GestorEconomia(
        criarTabuleiro(terreno)
    );

    boolean faliu = gestor.processarFalencia(divida);

    assertFalse(faliu);
    assertEquals(10_000L, devedor.getSaldo());
    assertEquals(140_000L, credor.getSaldo());
    assertTrue(divida.estaQuitada());
    assertEquals(SituacaoJogador.ATIVO, devedor.getSituacao());
    assertSame(devedor, terreno.getDono());
    assertTrue(terreno.getMelhorias().isEmpty());


    }




    @Test
void deveDevolverPropriedadesAoBancoDuranteFalencia() {
    Jogador devedor = new Jogador("Pedro", "Carro", 0L);

    Terreno terreno = new Terreno("Rua Azul", 100_000L, 5_000L);
    terreno.definirDono(devedor);

    Divida divida = new Divida(devedor, null, 50_000L, "Imposto");

    GestorEconomia gestor = new GestorEconomia(
        criarTabuleiro(terreno)
    );

    boolean faliu = gestor.processarFalencia(divida);

    assertTrue(faliu);
    assertEquals(SituacaoJogador.FALIDO, devedor.getSituacao());
    assertNull(terreno.getDono());
    assertTrue(terreno.estaDisponivel());

    }



        @Test
    void devePreservarEstadoQuandoCreditoDoCredorEstouraDuranteFalencia() {
        Jogador devedor = new Jogador("Pedro", "Carro", 100L);
        Jogador credor = new Jogador("Arthur", "Navio", Long.MAX_VALUE - 5L);

        Terreno terreno = new Terreno("Rua Azul", 100_000L, 5_000L);
        Melhoria melhoria = new Melhoria("Casa", 20L, 2L);

        terreno.definirDono(devedor);
        terreno.adicionarMelhoria(melhoria);

        Divida divida = new Divida(devedor, credor, 10L, "Aluguel");
        GestorEconomia gestor = new GestorEconomia(criarTabuleiro(terreno));

        assertThrows(
            ArithmeticException.class,
            () -> gestor.processarFalencia(divida)
        );

        assertEquals(100L, devedor.getSaldo());
        assertEquals(Long.MAX_VALUE - 5L, credor.getSaldo());
        assertEquals(10L, divida.getValorRestante());
        assertEquals(SituacaoJogador.ATIVO, devedor.getSituacao());
        assertSame(devedor, terreno.getDono());
        assertEquals(List.of(melhoria), terreno.getMelhorias());
    }

    @Test
    void devePreservarEstadoQuandoSomaDasMelhoriasEstouraDuranteFalencia() {
        Jogador devedor = new Jogador("Pedro", "Carro", 100L);
        Jogador credor = new Jogador("Arthur", "Navio", 100L);

        Terreno primeiro = new Terreno("Rua Azul", 100_000L, 5_000L);
        Terreno segundo = new Terreno("Rua Verde", 100_000L, 5_000L);
        Terreno terceiro = new Terreno("Rua Vermelha", 100_000L, 5_000L);

        Melhoria primeira = new Melhoria("Casa 1", Long.MAX_VALUE, 1L);
        Melhoria segunda = new Melhoria("Casa 2", Long.MAX_VALUE, 1L);
        Melhoria terceira = new Melhoria("Casa 3", Long.MAX_VALUE, 1L);

        primeiro.definirDono(devedor);
        segundo.definirDono(devedor);
        terceiro.definirDono(devedor);

        primeiro.adicionarMelhoria(primeira);
        segundo.adicionarMelhoria(segunda);
        terceiro.adicionarMelhoria(terceira);

        Divida divida = new Divida(devedor, credor, 10L, "Aluguel");
        GestorEconomia gestor = new GestorEconomia(
            criarTabuleiro(primeiro, segundo, terceiro)
        );

        assertThrows(
            ArithmeticException.class,
            () -> gestor.processarFalencia(divida)
        );

        assertEquals(100L, devedor.getSaldo());
        assertEquals(100L, credor.getSaldo());
        assertEquals(10L, divida.getValorRestante());
        assertEquals(SituacaoJogador.ATIVO, devedor.getSituacao());
        assertSame(devedor, primeiro.getDono());
        assertSame(devedor, segundo.getDono());
        assertSame(devedor, terceiro.getDono());
        assertEquals(List.of(primeira), primeiro.getMelhorias());
        assertEquals(List.of(segunda), segundo.getMelhorias());
        assertEquals(List.of(terceira), terceiro.getMelhorias());
    }

    @Test
    void devePreservarEstadoQuandoSaldoDoDevedorEstouraDuranteFalencia() {
        Jogador devedor = new Jogador("Pedro", "Carro", Long.MAX_VALUE - 5L);
        Jogador credor = new Jogador("Arthur", "Navio", 100L);

        Terreno terreno = new Terreno("Rua Azul", 100_000L, 5_000L);
        Melhoria melhoria = new Melhoria("Casa", 20L, 2L);

        terreno.definirDono(devedor);
        terreno.adicionarMelhoria(melhoria);

        Divida divida = new Divida(devedor, credor, 10L, "Aluguel");
        GestorEconomia gestor = new GestorEconomia(criarTabuleiro(terreno));

        assertThrows(
            ArithmeticException.class,
            () -> gestor.processarFalencia(divida)
        );

        assertEquals(Long.MAX_VALUE - 5L, devedor.getSaldo());
        assertEquals(100L, credor.getSaldo());
        assertEquals(10L, divida.getValorRestante());
        assertEquals(SituacaoJogador.ATIVO, devedor.getSituacao());
        assertSame(devedor, terreno.getDono());
        assertEquals(List.of(melhoria), terreno.getMelhorias());
    }

    @Test
    void devePreservarEstadoQuandoValidacaoDaPropriedadeFalhaDuranteFalencia() {
        Jogador devedor = new Jogador("Pedro", "Carro", 10L);
        Jogador credor = new Jogador("Arthur", "Navio", 100L);
        Jogador outroJogador = new Jogador("Maria", "Chapéu", 100L);
        Melhoria melhoria = new Melhoria("Casa", 20L, 2L);

        Terreno terreno = new TerrenoComProprietarioInstavel(
            "Rua Azul",
            100_000L,
            5_000L,
            outroJogador
        );
        terreno.definirDono(devedor);
        terreno.adicionarMelhoria(melhoria);

        Divida divida = new Divida(devedor, credor, 50L, "Aluguel");
        GestorEconomia gestor = new GestorEconomia(criarTabuleiro(terreno));

        assertThrows(
            IllegalStateException.class,
            () -> gestor.processarFalencia(divida)
        );

        assertEquals(10L, devedor.getSaldo());
        assertEquals(100L, credor.getSaldo());
        assertEquals(50L, divida.getValorRestante());
        assertEquals(SituacaoJogador.ATIVO, devedor.getSituacao());
        assertSame(devedor, donoReal(terreno));
        assertEquals(List.of(melhoria), melhoriasReais(terreno));
    }

    private static List<Melhoria> melhoriasReais(Terreno terreno) {
        if (terreno instanceof TerrenoComMelhoriasInstaveis instavel) {
            return instavel.melhoriasReais();
        }
        return terreno.getMelhorias();
    }

    private static Jogador donoReal(Terreno terreno) {
        if (terreno instanceof TerrenoComProprietarioInstavel instavel) {
            return instavel.donoReal();
        }
        return terreno.getDono();
    }

    private static class TerrenoComMelhoriasInstaveis extends Terreno {
        private boolean primeiraLeitura = true;

        TerrenoComMelhoriasInstaveis(String nome, long preco, long aluguelBase) {
            super(nome, preco, aluguelBase);
        }

        @Override
        public List<Melhoria> getMelhorias() {
            if (primeiraLeitura) {
                primeiraLeitura = false;
                return super.getMelhorias();
            }
            return List.of();
        }

        List<Melhoria> melhoriasReais() {
            return super.getMelhorias();
        }
    }

    private static class TerrenoComProprietarioInstavel extends Terreno {
        private final Jogador outroJogador;
        private int leiturasDono;

        TerrenoComProprietarioInstavel(
            String nome,
            long preco,
            long aluguelBase,
            Jogador outroJogador
        ) {
            super(nome, preco, aluguelBase);
            this.outroJogador = outroJogador;
        }

        @Override
        public Jogador getDono() {
            leiturasDono++;
            if (leiturasDono == 3) {
                return outroJogador;
            }
            return super.getDono();
        }

        Jogador donoReal() {
            return super.getDono();
        }
    }










}
