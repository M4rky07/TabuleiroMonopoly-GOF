
package br.edu.ifpb.monopoly.application.service;

import br.edu.ifpb.monopoly.domain.board.ConfiguracaoTabuleiro;
import br.edu.ifpb.monopoly.domain.board.Casa;
import br.edu.ifpb.monopoly.domain.board.CasaDescanso;
import br.edu.ifpb.monopoly.domain.board.CasaImposto;
import br.edu.ifpb.monopoly.domain.board.CasaInicio;
import br.edu.ifpb.monopoly.domain.board.Melhoria;
import br.edu.ifpb.monopoly.domain.board.Propriedade;
import br.edu.ifpb.monopoly.domain.board.Tabuleiro;
import br.edu.ifpb.monopoly.domain.board.Terreno;
import br.edu.ifpb.monopoly.domain.model.Dados;
import br.edu.ifpb.monopoly.domain.model.EstadoPartida;
import br.edu.ifpb.monopoly.domain.model.Jogador;
import br.edu.ifpb.monopoly.domain.model.SituacaoJogador;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.*;

class PartidaTest {

    private Jogador jogador1;
    private Jogador jogador2;
    private Partida partida;

    @BeforeEach
    void configurar() {
        jogador1 = new Jogador("Arthur", "Carro", 150_000L);
        jogador2 = new Jogador("Pedro", "Chapéu", 150_000L);

        partida = new Partida(
            List.of(jogador1, jogador2),
            ConfiguracaoTabuleiro.criar(),
            new Dados(),
            new GestorEconomia()
        );
    }

    @Test
    void deveIniciarNoEstadoNaoIniciada() {
        assertEquals(EstadoPartida.NAO_INICIADA, partida.getEstado());
    }

    @Test
    void deveAlterarEstadoAoIniciarPartida() {
        partida.iniciar();

        assertEquals(EstadoPartida.EM_ANDAMENTO, partida.getEstado());
    }

    @Test
    void deveDefinirPrimeiroJogadorAposIniciar() {
        partida.iniciar();

        assertTrue(partida.getJogadorAtual().isPresent());

        assertEquals(
            partida.getOrdemTurnos().get(0),
            partida.getJogadorAtual().orElseThrow()
        );
    }

    @Test
    void deveAvancarParaProximoJogadorQuandoNaoHaPendencias() {
        partida.iniciar();

        List<Jogador> ordem = partida.getOrdemTurnos();
        Jogador jogadorAtual = partida.getJogadorAtual().orElseThrow();
        int indiceAtual = ordem.indexOf(jogadorAtual);
        Jogador proximoJogador = ordem.get((indiceAtual + 1) % ordem.size());

        assertTrue(ordem.size() >= 2);
        assertEquals(ordem.get(0), jogadorAtual);
        assertTrue(partida.getDividaPendente().isEmpty());
        assertTrue(partida.getDecisaoPendente().isEmpty());

        partida.avancarTurno();

        assertEquals(proximoJogador, partida.getJogadorAtual().orElseThrow());
    }

    @Test
    void deveIgnorarJogadorFalidoAoAvancarTurnoComTresParticipantes() {
        Jogador jogador3 = new Jogador("Lucas", "Navio", 150_000L);
        Partida partidaComTresJogadores = new Partida(
            List.of(jogador1, jogador2, jogador3),
            ConfiguracaoTabuleiro.criar(),
            new Dados(),
            new GestorEconomia()
        );

        partidaComTresJogadores.iniciar();

        List<Jogador> ordem = partidaComTresJogadores.getOrdemTurnos();
        Jogador jogadorAtual = partidaComTresJogadores
            .getJogadorAtual()
            .orElseThrow();
        Jogador jogadorFalido = ordem.get(1);
        Jogador proximoAtivo = ordem.get(2);

        assertSame(ordem.get(0), jogadorAtual);

        jogadorFalido.alterarSituacao(SituacaoJogador.FALIDO);

        assertEquals(
            EstadoPartida.EM_ANDAMENTO,
            partidaComTresJogadores.getEstado()
        );

        partidaComTresJogadores.avancarTurno();

        assertSame(
            proximoAtivo,
            partidaComTresJogadores.getJogadorAtual().orElseThrow()
        );
        assertNotSame(
            jogadorFalido,
            partidaComTresJogadores.getJogadorAtual().orElseThrow()
        );
    }

    @Test
    @Timeout(value = 1, unit = TimeUnit.SECONDS)
    void deveEncerrarPartidaSemVencedorQuandoTodosEstaoFalidos() {
        partida.iniciar();

        jogador1.alterarSituacao(SituacaoJogador.FALIDO);
        jogador2.alterarSituacao(SituacaoJogador.FALIDO);

        assertEquals(EstadoPartida.EM_ANDAMENTO, partida.getEstado());

        partida.avancarTurno();

        assertEquals(EstadoPartida.ENCERRADA, partida.getEstado());
        assertTrue(partida.getVencedor().isEmpty());
    }

    @Test
    void deveDefinirOrdemDeAcordoComResultadoDosDados() {
        Random aleatorioControlado = new Random() {
            private final int[] resultados = {5, 0, 1, 0};
            private int indice = 0;

            @Override
            public int nextInt(int limite) {
                return resultados[indice++];
            }
        };

        Partida partidaControlada = new Partida(
            List.of(jogador1, jogador2),
            ConfiguracaoTabuleiro.criar(),
            new Dados(aleatorioControlado),
            new GestorEconomia()
        );

        partidaControlada.iniciar();

        assertEquals(
            jogador1,
            partidaControlada.getJogadorAtual().orElseThrow()
        );

        assertEquals(
            List.of(jogador1, jogador2),
            partidaControlada.getOrdemTurnos()
        );
    }

    @Test
    void naoDevePermitirIniciarPartidaDuasVezes() {
        partida.iniciar();

        assertThrows(
            IllegalStateException.class,
            () -> partida.iniciar()
        );
    }

    @Test
    void naoDevePermitirPartidaComMenosDeDoisJogadores() {
        assertThrows(
            IllegalArgumentException.class,
            () -> new Partida(
                List.of(jogador1),
                ConfiguracaoTabuleiro.criar(),
                new Dados(),
                new GestorEconomia()
            )
        );
    }

        @Test
    void deveComprarPropriedadeQuandoJogadorAceitarComSaldoSuficiente() {
        partida.iniciar();

        Jogador comprador = partida.getJogadorAtual().orElseThrow();
        Propriedade propriedade = partida.getTabuleiro()
                .getPropriedades().get(0);

        long saldoInicial = comprador.getSaldo();
        long preco = propriedade.getPreco();

        partida.oferecerCompra(comprador, propriedade);
        partida.aceitarCompra();

        assertEquals(saldoInicial - preco, comprador.getSaldo());
        assertEquals(comprador, propriedade.getDono());
        assertTrue(partida.getDecisaoPendente().isEmpty());
        assertEquals(EstadoPartida.EM_ANDAMENTO, partida.getEstado());
        assertEquals(comprador, partida.getJogadorAtual().orElseThrow());
    }

    @Test
    void naoDeveComprarPropriedadeQuandoJogadorNaoPossuirSaldoSuficiente() {
        partida.iniciar();

        Jogador comprador = partida.getJogadorAtual().orElseThrow();
        Propriedade propriedade = partida.getTabuleiro()
                .getPropriedades().get(0);

        long preco = propriedade.getPreco();

        comprador.debitar(comprador.getSaldo() - (preco - 1));

        long saldoAntesDaCompra = comprador.getSaldo();

        partida.oferecerCompra(comprador, propriedade);

        assertThrows(
                IllegalStateException.class,
                () -> partida.aceitarCompra()
        );

        assertEquals(saldoAntesDaCompra, comprador.getSaldo());
        assertNull(propriedade.getDono());
        assertTrue(partida.getDecisaoPendente().isPresent());
        assertEquals(
                EstadoPartida.AGUARDANDO_DECISAO,
                partida.getEstado()
        );
        assertEquals(comprador, partida.getJogadorAtual().orElseThrow());
    }

    @Test
    void deveRecusarCompraSemAlterarSaldoOuPropriedade() {
        partida.iniciar();

        Jogador jogador = partida.getJogadorAtual().orElseThrow();
        Propriedade propriedade = partida.getTabuleiro()
                .getPropriedades().get(0);

        long saldoInicial = jogador.getSaldo();

        partida.oferecerCompra(jogador, propriedade);
        partida.recusarCompra();

        assertEquals(saldoInicial, jogador.getSaldo());
        assertNull(propriedade.getDono());
        assertTrue(partida.getDecisaoPendente().isEmpty());
        assertEquals(EstadoPartida.EM_ANDAMENTO, partida.getEstado());
        assertEquals(jogador, partida.getJogadorAtual().orElseThrow());
    }

    @Test
    void naoDeveAceitarCompraQuandoNaoExistirDecisaoPendente() {
        partida.iniciar();

        assertThrows(
                IllegalStateException.class,
                () -> partida.aceitarCompra()
        );
    }

    @Test
    void naoDeveRecusarCompraQuandoNaoExistirDecisaoPendente() {
        partida.iniciar();

        assertThrows(
                IllegalStateException.class,
                () -> partida.recusarCompra()
        );
    }

    @Test
    void deveRejeitarOperacoesDeContextoAntesDaPartidaIniciar() {
        Terreno terrenoDisponivel = new Terreno(
            "Terreno disponível",
            100_000L,
            5_000L
        );

        assertThrows(
            IllegalStateException.class,
            () -> partida.bonificar(jogador1, 1_000L)
        );
        assertThrows(
            IllegalStateException.class,
            () -> partida.cobrarImposto(jogador1, 1_000L)
        );
        assertThrows(
            IllegalStateException.class,
            () -> partida.cobrarAluguel(jogador1, jogador2, 1_000L)
        );
        assertThrows(
            IllegalStateException.class,
            () -> partida.enviarParaPrisao(jogador1)
        );
        assertThrows(
            IllegalStateException.class,
            () -> partida.oferecerCompra(jogador1, terrenoDisponivel)
        );

        assertEquals(150_000L, jogador1.getSaldo());
        assertEquals(150_000L, jogador2.getSaldo());
        assertEquals(SituacaoJogador.ATIVO, jogador1.getSituacao());
        assertTrue(terrenoDisponivel.estaDisponivel());
        assertEquals(EstadoPartida.NAO_INICIADA, partida.getEstado());
    }

    @Test
    void deveRejeitarOperacoesComJogadoresForaDaPartida() {
        Jogador externo = new Jogador("Externo", "Navio", 50_000L);
        Terreno terrenoDisponivel = new Terreno(
            "Terreno disponível",
            100_000L,
            5_000L
        );

        partida.iniciar();

        assertThrows(
            IllegalArgumentException.class,
            () -> partida.bonificar(externo, 1_000L)
        );
        assertThrows(
            IllegalArgumentException.class,
            () -> partida.cobrarImposto(externo, 1_000L)
        );
        assertThrows(
            IllegalArgumentException.class,
            () -> partida.cobrarAluguel(externo, jogador2, 1_000L)
        );
        assertThrows(
            IllegalArgumentException.class,
            () -> partida.cobrarAluguel(jogador1, externo, 1_000L)
        );
        assertThrows(
            IllegalArgumentException.class,
            () -> partida.oferecerCompra(externo, terrenoDisponivel)
        );
        assertThrows(
            IllegalArgumentException.class,
            () -> partida.enviarParaPrisao(externo)
        );

        assertEquals(50_000L, externo.getSaldo());
        assertEquals(SituacaoJogador.ATIVO, externo.getSituacao());
        assertEquals(150_000L, jogador1.getSaldo());
        assertEquals(150_000L, jogador2.getSaldo());
        assertTrue(terrenoDisponivel.estaDisponivel());
        assertTrue(partida.getDividaPendente().isEmpty());
        assertTrue(partida.getDecisaoPendente().isEmpty());
        assertEquals(EstadoPartida.EM_ANDAMENTO, partida.getEstado());
    }

    @Test
    void deveBloquearEfeitosDeContextoEnquantoAguardaDecisao() {
        partida.iniciar();
        Jogador jogadorAtual = partida.getJogadorAtual().orElseThrow();
        Jogador outroJogador = jogadorAtual == jogador1 ? jogador2 : jogador1;
        Terreno terrenoDisponivel = new Terreno(
            "Terreno disponível",
            100_000L,
            5_000L
        );
        partida.oferecerCompra(jogadorAtual, terrenoDisponivel);

        assertThrows(
            IllegalStateException.class,
            () -> partida.bonificar(jogadorAtual, 1_000L)
        );
        assertThrows(
            IllegalStateException.class,
            () -> partida.cobrarImposto(jogadorAtual, 1_000L)
        );
        assertThrows(
            IllegalStateException.class,
            () -> partida.cobrarAluguel(jogadorAtual, outroJogador, 1_000L)
        );
        assertThrows(
            IllegalStateException.class,
            () -> partida.enviarParaPrisao(jogadorAtual)
        );

        assertEquals(EstadoPartida.AGUARDANDO_DECISAO, partida.getEstado());
        assertTrue(partida.getDecisaoPendente().isPresent());
        assertTrue(partida.getDividaPendente().isEmpty());
        assertEquals(150_000L, jogador1.getSaldo());
        assertEquals(150_000L, jogador2.getSaldo());
        assertEquals(SituacaoJogador.ATIVO, jogadorAtual.getSituacao());
    }

    @Test
    void deveManterJogadorAtualAposPrimeiraDupla() {
        Partida partidaControlada = criarPartidaComDados(
            1, 1, 0, 0,
            0, 0
        );

        partidaControlada.iniciar();
        jogador1.atualizarPosicao(8);

        partidaControlada.executarJogada();
        partidaControlada.avancarTurno();

        assertEquals(
            jogador1,
            partidaControlada.getJogadorAtual().orElseThrow()
        );

        assertEquals(10, jogador1.getPosicao());
    }

    @Test
    void deveManterJogadorAtualAposSegundaDupla() {
        Partida partidaControlada = criarPartidaComDados(
            1, 1, 0, 0,
            0, 0,
            0, 0
        );

        partidaControlada.iniciar();
        jogador1.atualizarPosicao(8);

        partidaControlada.executarJogada();
        partidaControlada.avancarTurno();

        partidaControlada.executarJogada();
        partidaControlada.avancarTurno();

        assertEquals(
            jogador1,
            partidaControlada.getJogadorAtual().orElseThrow()
        );

        assertEquals(12, jogador1.getPosicao());
    }

    @Test
    void deveEnviarJogadorParaPrisaoNaTerceiraDuplaSemMovimentar() {
        Partida partidaControlada = criarPartidaComDados(
            1, 1, 0, 0,
            0, 0,
            0, 0,
            2, 2
        );

        partidaControlada.iniciar();
        jogador1.atualizarPosicao(8);

        partidaControlada.executarJogada();
        partidaControlada.avancarTurno();

        partidaControlada.executarJogada();
        partidaControlada.avancarTurno();

        assertEquals(12, jogador1.getPosicao());

        partidaControlada.executarJogada();

        assertEquals(SituacaoJogador.PRESO, jogador1.getSituacao());
        assertEquals(23, jogador1.getPosicao());
        assertEquals(EstadoPartida.EM_ANDAMENTO, partidaControlada.getEstado());
    }

    @Test
    void deveManterJogadorPresoNasDuasPrimeirasTentativas() {
        Partida partidaControlada = criarPartidaComDados(
            1, 1, 0, 0,
            0, 1,
            0, 1
        );

        jogador1.alterarSituacao(SituacaoJogador.PRESO);
        jogador1.atualizarPosicao(23);

        partidaControlada.iniciar();

        partidaControlada.executarJogada();

        assertEquals(SituacaoJogador.PRESO, jogador1.getSituacao());
        assertEquals(23, jogador1.getPosicao());

        partidaControlada.avancarTurno();
        partidaControlada.avancarTurno();

        partidaControlada.executarJogada();

        assertEquals(SituacaoJogador.PRESO, jogador1.getSituacao());
        assertEquals(23, jogador1.getPosicao());
        assertEquals(EstadoPartida.EM_ANDAMENTO, partidaControlada.getEstado());
    }

    @Test
    void deveLiberarJogadorPresoAoTirarDuplaSemConcederJogadaExtra() {
        Partida partidaControlada = criarPartidaComDados(
            1, 1, 0, 0,
            2, 2
        );

        jogador1.alterarSituacao(SituacaoJogador.PRESO);
        jogador1.atualizarPosicao(23);

        partidaControlada.iniciar();
        partidaControlada.executarJogada();

        assertEquals(SituacaoJogador.ATIVO, jogador1.getSituacao());
        assertEquals(5, jogador1.getPosicao());
        assertEquals(EstadoPartida.EM_ANDAMENTO, partidaControlada.getEstado());

        partidaControlada.avancarTurno();

        assertEquals(
            jogador2,
            partidaControlada.getJogadorAtual().orElseThrow()
        );
    }

    @Test
    void deveCobrarFiancaNaTerceiraTentativaSemDupla() {
        Partida partidaControlada = criarPartidaComDados(
            1, 1, 0, 0,
            0, 1,
            0, 1,
            2, 3
        );

        jogador1.alterarSituacao(SituacaoJogador.PRESO);
        jogador1.atualizarPosicao(23);

        partidaControlada.iniciar();

        partidaControlada.executarJogada();
        partidaControlada.avancarTurno();
        partidaControlada.avancarTurno();

        partidaControlada.executarJogada();
        partidaControlada.avancarTurno();
        partidaControlada.avancarTurno();

        partidaControlada.executarJogada();

        assertEquals(SituacaoJogador.ATIVO, jogador1.getSituacao());
        assertEquals(6, jogador1.getPosicao());
        assertEquals(160_000L, jogador1.getSaldo());
    }

    @Test
    void deveRetomarMovimentacaoAposPagamentoDeFiancaPendente() {
        Partida partidaControlada = criarPartidaComDados(
            1, 1, 0, 0,
            0, 1,
            0, 1,
            2, 3
        );

        jogador1.debitar(150_000L);
        jogador1.alterarSituacao(SituacaoJogador.PRESO);
        jogador1.atualizarPosicao(23);

        partidaControlada.iniciar();

        partidaControlada.executarJogada();
        partidaControlada.avancarTurno();
        partidaControlada.avancarTurno();

        partidaControlada.executarJogada();
        partidaControlada.avancarTurno();
        partidaControlada.avancarTurno();

        partidaControlada.executarJogada();

        assertEquals(
            EstadoPartida.AGUARDANDO_PAGAMENTO,
            partidaControlada.getEstado()
        );

        assertTrue(partidaControlada.getDividaPendente().isPresent());
        assertEquals(23, jogador1.getPosicao());

        jogador1.creditar(10_000L);
        partidaControlada.resolverDivida();

        assertEquals(SituacaoJogador.ATIVO, jogador1.getSituacao());
        assertEquals(6, jogador1.getPosicao());
        assertEquals(EstadoPartida.AGUARDANDO_DECISAO, partidaControlada.getEstado());
        assertFalse(partidaControlada.getDividaPendente().isPresent());
    }

    @Test
    void deveRetomarMovimentoAposQuitarFiancaVendendoMelhorias() {
        Jogador devedor = new Jogador("Devedor", "Carro", 0L);
        Jogador outroJogador = new Jogador("Outro", "Chapéu", 100_000L);

        Terreno terreno = new Terreno("Terreno", 100_000L, 5_000L);
        Melhoria melhoria = new Melhoria("Casa", 20_000L, 2_000L);
        terreno.definirDono(devedor);
        terreno.adicionarMelhoria(melhoria);

        List<Casa> casas = new ArrayList<>(
            ConfiguracaoTabuleiro.criar().getCasas()
        );
        casas.set(1, terreno);
        casas.set(3, new CasaDescanso("Destino da fiança"));
        Tabuleiro tabuleiro = new Tabuleiro(casas);

        int[] valoresDados = {5, 5, 0, 0, 0, 1, 0, 1, 0, 2};
        Random aleatorioControlado = new Random() {
            private int indice;

            @Override
            public int nextInt(int limite) {
                return valoresDados[indice++];
            }
        };

        Partida partidaControlada = new Partida(
            List.of(devedor, outroJogador),
            tabuleiro,
            new Dados(aleatorioControlado),
            new GestorEconomia(tabuleiro)
        );
        devedor.alterarSituacao(SituacaoJogador.PRESO);
        devedor.atualizarPosicao(23);

        partidaControlada.iniciar();
        assertSame(devedor, partidaControlada.getJogadorAtual().orElseThrow());

        partidaControlada.executarJogada();
        partidaControlada.avancarTurno();
        partidaControlada.avancarTurno();
        partidaControlada.executarJogada();
        partidaControlada.avancarTurno();
        partidaControlada.avancarTurno();
        partidaControlada.executarJogada();

        assertEquals(
            EstadoPartida.AGUARDANDO_PAGAMENTO,
            partidaControlada.getEstado()
        );
        assertEquals(23, devedor.getPosicao());
        assertEquals(10_000L, partidaControlada.getDividaPendente()
            .orElseThrow().getValorRestante());

        boolean falido = partidaControlada.declararFalencia();

        assertFalse(falido);
        assertEquals(SituacaoJogador.ATIVO, devedor.getSituacao());
        assertEquals(20_000L, devedor.getSaldo());
        assertTrue(terreno.getMelhorias().isEmpty());
        assertSame(devedor, terreno.getDono());
        assertTrue(partidaControlada.getDividaPendente().isEmpty());
        assertEquals(3, devedor.getPosicao());
        assertEquals(EstadoPartida.EM_ANDAMENTO, partidaControlada.getEstado());
        assertSame(devedor, partidaControlada.getJogadorAtual().orElseThrow());
    }



    @Test
void deveManterDividaPendenteAteQuitacaoIntegral() {
    jogador1.debitar(140_000L);

    partida.iniciar();
    partida.cobrarAluguel(jogador1, jogador2, 30_000L);

    assertEquals(
        EstadoPartida.AGUARDANDO_PAGAMENTO,
        partida.getEstado()
    );

    assertTrue(partida.getDividaPendente().isPresent());

    assertThrows(
        IllegalStateException.class,
        () -> partida.executarJogada()
    );
    assertThrows(
        IllegalStateException.class,
        () -> partida.avancarTurno()
    );

    partida.resolverDivida();

    assertEquals(0L, jogador1.getSaldo());
    assertEquals(160_000L, jogador2.getSaldo());
    assertEquals(20_000L, partida.getDividaPendente()
        .orElseThrow().getValorRestante());
    assertEquals(
        EstadoPartida.AGUARDANDO_PAGAMENTO,
        partida.getEstado()
    );

    jogador1.creditar(20_000L);
    partida.resolverDivida();

    assertEquals(0L, jogador1.getSaldo());
    assertEquals(180_000L, jogador2.getSaldo());
    assertFalse(partida.getDividaPendente().isPresent());
    assertEquals(EstadoPartida.EM_ANDAMENTO, partida.getEstado());
}

    @Test
    void devePreservarJogadaExtraAposQuitarDividaGeradaDuranteMovimento() {
        Jogador devedor = new Jogador("Devedor", "Carro", 0L);
        Jogador outroJogador = new Jogador("Outro", "Chapéu", 100_000L);
        devedor.atualizarPosicao(1);

        int[] valores = {5, 5, 0, 0, 0, 0};
        Random aleatorioControlado = new Random() {
            private int indice;

            @Override
            public int nextInt(int limite) {
                return valores[indice++];
            }
        };

        Tabuleiro tabuleiro = new Tabuleiro(List.of(
            new CasaInicio(),
            new CasaDescanso("Origem"),
            new CasaDescanso("Casa intermediária"),
            new CasaImposto("Imposto", 30_000L),
            new CasaDescanso("Casa final")
        ));
        Partida partida = new Partida(
            List.of(devedor, outroJogador),
            tabuleiro,
            new Dados(aleatorioControlado),
            new GestorEconomia(tabuleiro)
        );

        partida.iniciar();

        assertSame(devedor, partida.getJogadorAtual().orElseThrow());

        partida.executarJogada();

        assertEquals(EstadoPartida.AGUARDANDO_PAGAMENTO, partida.getEstado());
        assertEquals(3, devedor.getPosicao());

        assertEquals(
            3,
            partida.getUltimaPosicaoAlcancadaPelosDados(),
            "O destino previsto pelos dados deve ser registrado mesmo quando "
                + "o movimento é interrompido por uma dívida."
        );
        assertSame(devedor, partida.getJogadorAtual().orElseThrow());
        assertEquals(
            30_000L,
            partida.getDividaPendente().orElseThrow().getValorRestante()
        );

        devedor.creditar(30_000L);
        partida.resolverDivida();

        assertEquals(EstadoPartida.EM_ANDAMENTO, partida.getEstado());
        assertTrue(partida.getDividaPendente().isEmpty());
        assertSame(devedor, partida.getJogadorAtual().orElseThrow());

        partida.avancarTurno();

        assertSame(devedor, partida.getJogadorAtual().orElseThrow());
    }

    @Test
    void deveBloquearProgressaoEnquantoAguardaDecisaoDeCompra() {
        partida.iniciar();
        Jogador jogadorAtual = partida.getJogadorAtual().orElseThrow();
        Terreno terrenoDisponivel = new Terreno(
            "Terreno disponível",
            100_000L,
            5_000L
        );

        partida.oferecerCompra(jogadorAtual, terrenoDisponivel);

        assertEquals(EstadoPartida.AGUARDANDO_DECISAO, partida.getEstado());
        assertTrue(partida.getDecisaoPendente().isPresent());
        assertThrows(
            IllegalStateException.class,
            () -> partida.executarJogada()
        );
        assertThrows(
            IllegalStateException.class,
            () -> partida.avancarTurno()
        );
        assertEquals(jogadorAtual, partida.getJogadorAtual().orElseThrow());
    }

    @Test
    void deveVenderMelhoriasParaQuitarDividaPendente() {
        Jogador devedor = new Jogador("Devedor", "Carro", 0L);
        Jogador outroJogador = new Jogador("Credor", "Chapéu", 100_000L);

        Terreno terreno = new Terreno(
            "Terreno de teste",
            100_000L,
            5_000L
        );
        terreno.adicionarMelhoria(
            new Melhoria("Casa", 60_000L, 2_000L)
        );
        terreno.definirDono(devedor);

        Tabuleiro tabuleiro = new Tabuleiro(
            List.of(new CasaInicio(), terreno, new CasaDescanso("Descanso"))
        );
        GestorEconomia gestorEconomia = new GestorEconomia(tabuleiro);
        Partida partida = new Partida(
            List.of(devedor, outroJogador),
            tabuleiro,
            new Dados(),
            gestorEconomia
        );

        partida.iniciar();
        partida.cobrarImposto(devedor, 30_000L);

        assertEquals(EstadoPartida.AGUARDANDO_PAGAMENTO, partida.getEstado());
        assertTrue(partida.getDividaPendente().isPresent());

        long valorObtido = partida.venderMelhoriasParaPagarDivida();

        assertEquals(30_000L, valorObtido);
        assertEquals(0L, devedor.getSaldo());
        assertTrue(terreno.getMelhorias().isEmpty());
        assertTrue(partida.getDividaPendente().isEmpty());
        assertEquals(EstadoPartida.EM_ANDAMENTO, partida.getEstado());
        assertEquals(SituacaoJogador.ATIVO, devedor.getSituacao());
    }

    @Test
    void deveManterDividaPendenteQuandoVendaDeMelhoriasForInsuficiente() {
        Jogador devedor = new Jogador("Devedor", "Carro", 0L);
        Jogador outroJogador = new Jogador("Outro", "Chapéu", 100_000L);

        Terreno terreno = new Terreno(
            "Terreno de teste",
            100_000L,
            5_000L
        );
        terreno.adicionarMelhoria(
            new Melhoria("Casa", 40_000L, 2_000L)
        );
        terreno.definirDono(devedor);

        Tabuleiro tabuleiro = new Tabuleiro(
            List.of(new CasaInicio(), terreno, new CasaDescanso("Descanso"))
        );
        Partida partida = new Partida(
            List.of(devedor, outroJogador),
            tabuleiro,
            new Dados(),
            new GestorEconomia(tabuleiro)
        );

        partida.iniciar();
        partida.cobrarImposto(devedor, 50_000L);

        assertEquals(EstadoPartida.AGUARDANDO_PAGAMENTO, partida.getEstado());

        long valorObtido = partida.venderMelhoriasParaPagarDivida();

        assertEquals(20_000L, valorObtido);
        assertTrue(terreno.getMelhorias().isEmpty());
        assertEquals(0L, devedor.getSaldo());
        assertEquals(
            30_000L,
            partida.getDividaPendente().orElseThrow().getValorRestante()
        );
        assertEquals(EstadoPartida.AGUARDANDO_PAGAMENTO, partida.getEstado());
    }

    @Test
    void deveDeclararFalenciaEDefinirCredorComoVencedor() {
        Jogador devedor = new Jogador("Devedor", "Carro", 0L);
        Jogador credor = new Jogador("Credor", "Chapéu", 100_000L);

        Terreno terreno = new Terreno(
            "Terreno de teste",
            100_000L,
            5_000L
        );
        terreno.definirDono(devedor);

        Tabuleiro tabuleiro = new Tabuleiro(
            List.of(new CasaInicio(), terreno, new CasaDescanso("Descanso"))
        );
        GestorEconomia gestorEconomia = new GestorEconomia(tabuleiro);
        Partida partida = new Partida(
            List.of(devedor, credor),
            tabuleiro,
            new Dados(),
            gestorEconomia
        );

        partida.iniciar();
        partida.cobrarAluguel(devedor, credor, 50_000L);

        assertEquals(EstadoPartida.AGUARDANDO_PAGAMENTO, partida.getEstado());
        assertTrue(partida.getDividaPendente().isPresent());

        boolean falido = partida.declararFalencia();

        assertTrue(falido);
        assertEquals(SituacaoJogador.FALIDO, devedor.getSituacao());
        assertSame(credor, terreno.getDono());
        assertTrue(partida.getDividaPendente().isEmpty());
        assertEquals(EstadoPartida.ENCERRADA, partida.getEstado());
        assertEquals(credor, partida.getVencedor().orElseThrow());
    }

    @Test
    void deveVenderMelhoriasTransferirPropriedadesESeguirComDoisAtivos() {
        Jogador devedor = new Jogador("Devedor", "Carro", 0L);
        Jogador credor = new Jogador("Credor", "Chapéu", 100_000L);
        Jogador terceiroJogador = new Jogador("Terceiro", "Navio", 100_000L);

        Terreno terrenoComMelhoria = new Terreno(
            "Terreno melhorado",
            100_000L,
            5_000L
        );
        terrenoComMelhoria.adicionarMelhoria(
            new Melhoria("Casa", 40_000L, 2_000L)
        );
        terrenoComMelhoria.definirDono(devedor);

        Terreno outroTerreno = new Terreno(
            "Outro terreno",
            120_000L,
            6_000L
        );
        outroTerreno.definirDono(devedor);

        Tabuleiro tabuleiro = new Tabuleiro(
            List.of(new CasaInicio(), terrenoComMelhoria, outroTerreno)
        );
        Partida partida = new Partida(
            List.of(devedor, credor, terceiroJogador),
            tabuleiro,
            new Dados(),
            new GestorEconomia(tabuleiro)
        );

        partida.iniciar();
        partida.cobrarAluguel(devedor, credor, 50_000L);

        assertEquals(EstadoPartida.AGUARDANDO_PAGAMENTO, partida.getEstado());
        assertTrue(partida.getDividaPendente().isPresent());

        boolean falido = partida.declararFalencia();

        assertTrue(falido);
        assertTrue(terrenoComMelhoria.getMelhorias().isEmpty());
        assertSame(credor, terrenoComMelhoria.getDono());
        assertSame(credor, outroTerreno.getDono());
        assertEquals(0L, devedor.getSaldo());
        assertEquals(120_000L, credor.getSaldo());
        assertEquals(SituacaoJogador.FALIDO, devedor.getSituacao());
        assertTrue(partida.getDividaPendente().isEmpty());
        assertEquals(EstadoPartida.EM_ANDAMENTO, partida.getEstado());
        assertTrue(partida.getVencedor().isEmpty());
    }

    @Test
    void deveDeclararFalenciaPorDividaDeImpostoEDevolverTerrenoAoBanco() {
        Jogador devedor = new Jogador("Devedor", "Carro", 0L);
        Jogador segundoJogador = new Jogador("Segundo", "Chapéu", 100_000L);

        Terreno terreno = new Terreno(
            "Terreno de teste",
            100_000L,
            5_000L
        );
        terreno.definirDono(devedor);

        Tabuleiro tabuleiro = new Tabuleiro(
            List.of(new CasaInicio(), terreno, new CasaDescanso("Descanso"))
        );
        GestorEconomia gestorEconomia = new GestorEconomia(tabuleiro);
        Partida partida = new Partida(
            List.of(devedor, segundoJogador),
            tabuleiro,
            new Dados(),
            gestorEconomia
        );

        partida.iniciar();
        partida.cobrarImposto(devedor, 50_000L);

        assertEquals(EstadoPartida.AGUARDANDO_PAGAMENTO, partida.getEstado());
        assertTrue(partida.getDividaPendente().isPresent());

        boolean falido = partida.declararFalencia();

        assertTrue(falido);
        assertEquals(SituacaoJogador.FALIDO, devedor.getSituacao());
        assertTrue(terreno.estaDisponivel());
        assertTrue(partida.getDividaPendente().isEmpty());
        assertEquals(EstadoPartida.ENCERRADA, partida.getEstado());
        assertEquals(segundoJogador, partida.getVencedor().orElseThrow());
    }

    private Partida criarPartidaComDados(int... resultados) {
        Random aleatorioControlado = new Random() {
            private int indice = 0;

            @Override
            public int nextInt(int limite) {
                if (indice >= resultados.length) {
                    throw new IllegalStateException(
                        "Não existem mais resultados aleatórios configurados."
                    );
                }

                return resultados[indice++];
            }
        };

        return new Partida(
            List.of(jogador1, jogador2),
            ConfiguracaoTabuleiro.criar(),
            new Dados(aleatorioControlado),
            new GestorEconomia()
        );
    }

    @Test
void devePreservarJogadaExtraAposAceitarCompraDuranteDupla() {
    Partida partidaControlada = criarPartidaComDados(0, 0, 1, 0, 0, 0);
    partidaControlada.iniciar();

    Jogador jogadorAtual = partidaControlada
            .getJogadorAtual()
            .orElseThrow();

    jogadorAtual.atualizarPosicao(7);

    Propriedade propriedade = (Propriedade)
            partidaControlada.getTabuleiro().getCasa(9);

    long saldoInicial = jogadorAtual.getSaldo();
    long preco = propriedade.getPreco();

    partidaControlada.executarJogada();

    assertEquals(9, jogadorAtual.getPosicao());
    assertEquals(
            EstadoPartida.AGUARDANDO_DECISAO,
            partidaControlada.getEstado()
    );

    partidaControlada.aceitarCompra();

    assertSame(jogadorAtual, propriedade.getDono());
    assertEquals(saldoInicial - preco, jogadorAtual.getSaldo());
    assertEquals(
            EstadoPartida.EM_ANDAMENTO,
            partidaControlada.getEstado()
    );

    partidaControlada.avancarTurno();

    assertSame(
            jogadorAtual,
            partidaControlada.getJogadorAtual().orElseThrow()
    );
}

@Test
void devePreservarJogadaExtraAposRecusarCompraDuranteDupla() {
    Partida partidaControlada = criarPartidaComDados(0, 0, 1, 0, 0, 0);
    partidaControlada.iniciar();

    Jogador jogadorAtual = partidaControlada
            .getJogadorAtual()
            .orElseThrow();

    jogadorAtual.atualizarPosicao(7);

    Propriedade propriedade = (Propriedade)
            partidaControlada.getTabuleiro().getCasa(9);

    long saldoInicial = jogadorAtual.getSaldo();

    partidaControlada.executarJogada();

    assertEquals(9, jogadorAtual.getPosicao());
    assertEquals(
            EstadoPartida.AGUARDANDO_DECISAO,
            partidaControlada.getEstado()
    );

    partidaControlada.recusarCompra();

    assertNull(propriedade.getDono());
    assertEquals(saldoInicial, jogadorAtual.getSaldo());
    assertEquals(
            EstadoPartida.EM_ANDAMENTO,
            partidaControlada.getEstado()
    );

    partidaControlada.avancarTurno();

    assertSame(
            jogadorAtual,
            partidaControlada.getJogadorAtual().orElseThrow()
    );
}
}
