
package br.edu.ifpb.monopoly.application.service;

import br.edu.ifpb.monopoly.application.dto.DecisaoPendente;
import br.edu.ifpb.monopoly.application.dto.TipoDecisaoPendente;
import br.edu.ifpb.monopoly.domain.board.CasaInicio;
import br.edu.ifpb.monopoly.domain.board.Empresa;
import br.edu.ifpb.monopoly.domain.board.Movimento;
import br.edu.ifpb.monopoly.domain.board.Propriedade;
import br.edu.ifpb.monopoly.domain.board.Tabuleiro;
import br.edu.ifpb.monopoly.domain.card.Baralho;
import br.edu.ifpb.monopoly.domain.card.Carta;
import br.edu.ifpb.monopoly.domain.exception.PagamentoInsuficienteException;
import br.edu.ifpb.monopoly.domain.model.Dados;
import br.edu.ifpb.monopoly.domain.model.Divida;
import br.edu.ifpb.monopoly.domain.model.EstadoPartida;
import br.edu.ifpb.monopoly.domain.model.Jogador;
import br.edu.ifpb.monopoly.domain.model.OrdemJogadores;
import br.edu.ifpb.monopoly.domain.model.ResultadoDados;
import br.edu.ifpb.monopoly.domain.model.SituacaoJogador;
import br.edu.ifpb.monopoly.domain.rule.ContextoDeJogo;

import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;

public class Partida implements ContextoDeJogo {

    private static final long VALOR_FIANCA = 10_000;

    private final List<Jogador> jogadores;
    private List<Jogador> ordemTurnos;
    private final Tabuleiro tabuleiro;
    private final Dados dados;
    private final OrdemJogadores ordemJogadores;
    private final GestorEconomia gestorEconomia;
    private final Baralho baralho;

    private final Map<Jogador, Integer> tentativasPrisao;
    private final Map<Jogador, Integer> duplasConsecutivas;

    private EstadoPartida estado;
    private int indiceJogadorAtual;
    private DecisaoPendente decisaoPendente;
    private Divida dividaPendente;
    private Jogador vencedor;
    private String mensagemUltimaCarta = "";
    private Integer ultimaPosicaoAlcancadaPelosDados;

    private boolean jogadaExtraPendente;
    private Integer deslocamentoAposPagamentoFianca;

    public Partida(
        List<Jogador> jogadores,
        Tabuleiro tabuleiro,
        Dados dados,
        GestorEconomia gestorEconomia
    ) {
        this(jogadores, tabuleiro, dados, gestorEconomia, null, false);
    }

    public Partida(
        List<Jogador> jogadores,
        Tabuleiro tabuleiro,
        Dados dados,
        GestorEconomia gestorEconomia,
        Baralho baralho
    ) {
        this(jogadores, tabuleiro, dados, gestorEconomia, baralho, true);
    }

    private Partida(
        List<Jogador> jogadores,
        Tabuleiro tabuleiro,
        Dados dados,
        GestorEconomia gestorEconomia,
        Baralho baralho,
        boolean exigirBaralho
    ) {
        validarJogadores(jogadores);

        if (tabuleiro == null) {
            throw new IllegalArgumentException("O tabuleiro é obrigatório.");
        }

        if (dados == null) {
            throw new IllegalArgumentException("Os dados são obrigatórios.");
        }

        if (gestorEconomia == null) {
            throw new IllegalArgumentException("O gestor de economia é obrigatório.");
        }

        if (exigirBaralho && baralho == null) {
            throw new IllegalArgumentException("O baralho é obrigatório.");
        }

        this.jogadores = List.copyOf(jogadores);
        this.ordemTurnos = List.of();
        this.tabuleiro = tabuleiro;
        this.dados = dados;
        this.gestorEconomia = gestorEconomia;
        this.baralho = baralho;

        this.ordemJogadores = new OrdemJogadores(dados);

        this.tentativasPrisao = new HashMap<>();
        this.duplasConsecutivas = new HashMap<>();

        this.estado = EstadoPartida.NAO_INICIADA;
        this.indiceJogadorAtual = -1;
        this.decisaoPendente = null;
        this.dividaPendente = null;
        this.vencedor = null;

        this.jogadaExtraPendente = false;
        this.deslocamentoAposPagamentoFianca = null;

        for (Jogador jogador : jogadores) {
            tentativasPrisao.put(jogador, 0);
            duplasConsecutivas.put(jogador, 0);
        }
    }

    private void validarJogadores(List<Jogador> jogadores) {
        if (jogadores == null || jogadores.size() < 2) {
            throw new IllegalArgumentException(
                "A partida deve possuir pelo menos dois jogadores."
            );
        }

        if (jogadores.stream().anyMatch(jogador -> jogador == null)) {
            throw new IllegalArgumentException(
                "A lista não pode conter jogadores nulos."
            );
        }

        if (new HashSet<>(jogadores).size() != jogadores.size()) {
            throw new IllegalArgumentException(
                "A lista não pode conter jogadores duplicados."
            );
        }
    }

    @Override
    public void bonificar(Jogador jogador, long valor) {
        validarPartidaEmAndamento();
        validarJogadorDaPartida(jogador);
        gestorEconomia.bonificar(jogador, valor);
    }

    @Override
    public void cobrarImposto(Jogador jogador, long valor) {
        validarPartidaEmAndamento();
        validarJogadorDaPartida(jogador);

        try {
            gestorEconomia.cobrarImposto(jogador, valor);
        } catch (PagamentoInsuficienteException excecao) {
            registrarDividaPendente(excecao);
        }
    }

    @Override
    public void cobrarAluguel(
        Jogador pagador,
        Jogador recebedor,
        long valor
    ) {
        validarPartidaEmAndamento();
        validarJogadorDaPartida(pagador);
        validarJogadorDaPartida(recebedor);

        try {
            gestorEconomia.cobrarAluguel(pagador, recebedor, valor);
        } catch (PagamentoInsuficienteException excecao) {
            registrarDividaPendente(excecao);
        }
    }

    private void registrarDividaPendente(
        PagamentoInsuficienteException excecao
    ) {
        Divida divida = excecao.getDivida();

        if (divida == null) {
            throw excecao;
        }

        if (dividaPendente != null) {
            throw new IllegalStateException(
                "Já existe uma dívida pendente na partida."
            );
        }

        dividaPendente = divida;
        estado = EstadoPartida.AGUARDANDO_PAGAMENTO;
    }

    public List<Jogador> getJogadores() {
        return jogadores;
    }

    public Tabuleiro getTabuleiro() {
        return tabuleiro;
    }

    public EstadoPartida getEstado() {
        return estado;
    }

    public Optional<Jogador> getJogadorAtual() {
        if (indiceJogadorAtual < 0 || ordemTurnos.isEmpty()) {
            return Optional.empty();
        }

        return Optional.of(ordemTurnos.get(indiceJogadorAtual));
    }

    public Optional<DecisaoPendente> getDecisaoPendente() {
        return Optional.ofNullable(decisaoPendente);
    }

    public Optional<Divida> getDividaPendente() {
        return Optional.ofNullable(dividaPendente);
    }

    public Optional<Jogador> getVencedor() {
        return Optional.ofNullable(vencedor);
    }

    public List<Jogador> getOrdemTurnos() {
        return ordemTurnos;
    }

    public void iniciar() {
        if (estado != EstadoPartida.NAO_INICIADA) {
            throw new IllegalStateException(
                "A partida já foi iniciada ou encerrada."
            );
        }

        ordemTurnos = ordemJogadores.definirOrdem(jogadores);
        indiceJogadorAtual = 0;
        estado = EstadoPartida.EM_ANDAMENTO;
    }

    public ResultadoDados executarJogada() {
    validarPartidaEmAndamento();
    mensagemUltimaCarta = "";
    ultimaPosicaoAlcancadaPelosDados = null;

        Jogador jogador = getJogadorAtual().orElseThrow(
            () -> new IllegalStateException("Não existe jogador atual.")
        );

        if (jogador.getSituacao() == SituacaoJogador.FALIDO) {
            throw new IllegalStateException(
                "Um jogador falido não pode realizar jogadas."
            );
        }

        ResultadoDados resultado = dados.lancar();

        if (jogador.getSituacao() == SituacaoJogador.PRESO) {
            processarJogadaNaPrisao(jogador, resultado);
            return resultado;
        }

        processarDuplas(jogador, resultado);

        if (jogador.getSituacao() == SituacaoJogador.PRESO) {
            return resultado;
        }

        executarMovimento(jogador, resultado.getTotal());

        return resultado;
    }

    private void processarDuplas(
        Jogador jogador,
        ResultadoDados resultado
    ) {
        if (!resultado.saoIguais()) {
            duplasConsecutivas.put(jogador, 0);
            jogadaExtraPendente = false;
            return;
        }

        int quantidade = duplasConsecutivas.getOrDefault(jogador, 0) + 1;
        duplasConsecutivas.put(jogador, quantidade);

        if (quantidade >= 3) {
            jogadaExtraPendente = false;
            enviarParaPrisao(jogador);
            return;
        }

        jogadaExtraPendente = true;
    }

    private void processarJogadaNaPrisao(
        Jogador jogador,
        ResultadoDados resultado
    ) {
        jogadaExtraPendente = false;
        duplasConsecutivas.put(jogador, 0);

        if (resultado.saoIguais()) {
            jogador.alterarSituacao(SituacaoJogador.ATIVO);
            tentativasPrisao.put(jogador, 0);
            executarMovimento(jogador, resultado.getTotal());
            return;
        }

        int tentativas = tentativasPrisao.getOrDefault(jogador, 0) + 1;
        tentativasPrisao.put(jogador, tentativas);

        if (tentativas < 3) {
            return;
        }

        if (jogador.getSaldo() >= VALOR_FIANCA) {
            jogador.debitar(VALOR_FIANCA);
            jogador.alterarSituacao(SituacaoJogador.ATIVO);
            tentativasPrisao.put(jogador, 0);
            executarMovimento(jogador, resultado.getTotal());
            return;
        }

        dividaPendente = new Divida(
            jogador,
            null,
            VALOR_FIANCA,
            "Pagamento de fiança"
        );

        deslocamentoAposPagamentoFianca = resultado.getTotal();
        estado = EstadoPartida.AGUARDANDO_PAGAMENTO;
    }


private void executarMovimento(Jogador jogador, int deslocamento) {
    Movimento movimento = tabuleiro.calcularMovimento(
        jogador.getPosicao(),
        deslocamento
    );

    // Registra o destino previsto pelo lançamento dos dados.
    ultimaPosicaoAlcancadaPelosDados = movimento.posicaoDestino();

    for (int posicao : movimento.posicoesAtravessadas()) {
        jogador.atualizarPosicao(posicao);

        tabuleiro.getCasa(posicao).aoPassar(jogador, this);

        if (estado != EstadoPartida.EM_ANDAMENTO) {
            return;
        }
    }

    jogador.atualizarPosicao(movimento.posicaoDestino());

    tabuleiro.getCasa(movimento.posicaoDestino())
        .aoParar(jogador, this);
}

    public void avancarTurno() {
        validarPartidaEmAndamento();

        if (ordemTurnos.isEmpty() || indiceJogadorAtual < 0) {
            throw new IllegalStateException(
                "A ordem dos turnos ainda não foi definida."
            );
        }

        if (jogadaExtraPendente) {
            Jogador atual = ordemTurnos.get(indiceJogadorAtual);

            if (atual.getSituacao() != SituacaoJogador.FALIDO) {
                jogadaExtraPendente = false;
                return;
            }

            jogadaExtraPendente = false;
        }

        if (verificarSeExisteVencedor()) {
            return;
        }

        int quantidadeJogadores = ordemTurnos.size();

        do {
            indiceJogadorAtual =
                (indiceJogadorAtual + 1) % quantidadeJogadores;
        } while (
            ordemTurnos.get(indiceJogadorAtual).getSituacao()
                == SituacaoJogador.FALIDO
        );

        verificarSeExisteVencedor();
    }

    private boolean verificarSeExisteVencedor() {
        List<Jogador> jogadoresAtivos = jogadores.stream()
            .filter(jogador ->
                jogador.getSituacao() != SituacaoJogador.FALIDO
            )
            .toList();

        if (jogadoresAtivos.isEmpty()) {
            vencedor = null;
            estado = EstadoPartida.ENCERRADA;
            jogadaExtraPendente = false;
            return true;
        }

        if (jogadoresAtivos.size() == 1) {
            vencedor = jogadoresAtivos.get(0);
            estado = EstadoPartida.ENCERRADA;
            jogadaExtraPendente = false;
            return true;
        }

        return false;
    }

    @Override
    public void visitarInicio(Jogador jogador) {
        validarJogadorDaPartida(jogador);
        validarPartidaEmAndamento();

        jogador.atualizarPosicao(0);

        bonificar(jogador, CasaInicio.BONUS_POR_VOLTA);
        tabuleiro.getCasa(0).aoParar(jogador, this);
    }

    @Override
    public void oferecerCompra(
        Jogador jogador,
        Propriedade propriedade
    ) {
        if (jogador == null || propriedade == null) {
            throw new IllegalArgumentException(
                "Jogador e propriedade são obrigatórios."
            );
        }

        if (estado != EstadoPartida.EM_ANDAMENTO) {
            throw new IllegalStateException(
                "Não é possível oferecer uma compra neste estado da partida."
            );
        }

        validarJogadorDaPartida(jogador);

        if (!propriedade.estaDisponivel()) {
            throw new IllegalStateException(
                "A propriedade já possui proprietário."
            );
        }

        decisaoPendente = new DecisaoPendente(
            br.edu.ifpb.monopoly.application.dto.TipoDecisaoPendente.COMPRA_PROPRIEDADE,
            jogador,
            propriedade
        );

        estado = EstadoPartida.AGUARDANDO_DECISAO;
    }

public void aceitarCompra() {
    if (estado != EstadoPartida.AGUARDANDO_DECISAO) {
        throw new IllegalStateException(
                "Não existe uma decisão de compra aguardando resposta.");
    }

    if (decisaoPendente == null
            || decisaoPendente.tipo()
                    != TipoDecisaoPendente.COMPRA_PROPRIEDADE) {
        throw new IllegalStateException(
                "Não existe uma decisão de compra válida.");
    }

    Jogador comprador = decisaoPendente.jogador();
    Propriedade propriedade = decisaoPendente.propriedade();

    if (!propriedade.estaDisponivel()) {
        throw new IllegalStateException(
                "A propriedade já possui proprietário.");
    }

    long preco = propriedade.getPreco();

    if (comprador.getSaldo() < preco) {
        throw new IllegalStateException(
                "Saldo insuficiente para comprar a propriedade.");
    }

    comprador.debitar(preco);
    propriedade.definirDono(comprador);

    decisaoPendente = null;
    estado = EstadoPartida.EM_ANDAMENTO;
}

public void recusarCompra() {
    if (estado != EstadoPartida.AGUARDANDO_DECISAO) {
        throw new IllegalStateException(
                "Não existe uma decisão de compra aguardando resposta.");
    }

    if (decisaoPendente == null
            || decisaoPendente.tipo()
                    != TipoDecisaoPendente.COMPRA_PROPRIEDADE) {
        throw new IllegalStateException(
                "Não existe uma decisão de compra válida.");
    }

    decisaoPendente = null;
    estado = EstadoPartida.EM_ANDAMENTO;
}


    @Override
    public int lancarDadosParaAluguel() {
        return dados.lancar().getTotal();
    }

    @Override
    public int contarEmpresasDo(Jogador jogador) {
        if (jogador == null) {
            throw new IllegalArgumentException(
                "O jogador não pode ser nulo."
            );
        }

        return (int) tabuleiro.getCasas().stream()
            .filter(casa -> casa instanceof Empresa)
            .map(casa -> (Empresa) casa)
            .filter(empresa -> empresa.getDono() == jogador)
            .count();
    }

    @Override
    public void enviarParaPrisao(Jogador jogador) {
        validarPartidaEmAndamento();
        validarJogadorDaPartida(jogador);

        jogador.alterarSituacao(SituacaoJogador.PRESO);
        jogador.atualizarPosicao(23);

        tentativasPrisao.put(jogador, 0);
        duplasConsecutivas.put(jogador, 0);
        jogadaExtraPendente = false;
    }

    @Override
    public void moverPorCarta(
        Jogador jogador,
        int deslocamento
    ) {
        validarJogadorDaPartida(jogador);
        validarPartidaEmAndamento();

        if (deslocamento == 0) {
            throw new IllegalArgumentException(
                "O deslocamento não pode ser zero."
            );
        }

        int origem = jogador.getPosicao();
        int quantidadeCasas = tabuleiro.getQuantidadeCasas();

        int destino = Math.floorMod(
            origem + deslocamento,
            quantidadeCasas
        );

        boolean passouPeloInicio;

        if (deslocamento > 0) {
            passouPeloInicio =
                origem + deslocamento >= quantidadeCasas;
        } else {
            passouPeloInicio =
                origem > 0 && origem + deslocamento <= 0;
        }

        jogador.atualizarPosicao(destino);

        if (passouPeloInicio) {
            bonificar(jogador, CasaInicio.BONUS_POR_VOLTA);
        }

        tabuleiro.getCasa(destino).aoParar(jogador, this);
    }

    @Override
public Carta sortearCarta() {
    if (baralho == null) {
        throw new IllegalStateException(
            "Esta partida não possui um baralho configurado."
        );
    }

    Carta carta = baralho.sortearCarta();
    mensagemUltimaCarta = carta.descricao();

    return carta;
}

    public String getMensagemUltimaCarta() {
    return mensagemUltimaCarta;
}

    public Integer getUltimaPosicaoAlcancadaPelosDados() {
    return ultimaPosicaoAlcancadaPelosDados;
}

    public long resolverDivida() {
        validarDividaPendente();

        long valorPago = gestorEconomia.processarPagamento(dividaPendente);

        finalizarResolucaoSeQuitada();

        return valorPago;
    }

    public long venderMelhoriasParaPagarDivida() {
        validarDividaPendente();

        Jogador devedor = dividaPendente.getDevedor();

        long valorObtido = gestorEconomia.venderMelhorias(devedor);

        gestorEconomia.processarPagamento(dividaPendente);

        finalizarResolucaoSeQuitada();

        return valorObtido;
    }

    public boolean declararFalencia() {
        validarDividaPendente();

        boolean falido = gestorEconomia.processarFalencia(dividaPendente);

        if (falido) {
            dividaPendente = null;
            deslocamentoAposPagamentoFianca = null;
            verificarSeExisteVencedor();

            if (estado != EstadoPartida.ENCERRADA) {
                estado = EstadoPartida.EM_ANDAMENTO;
            }
        } else if (dividaPendente.estaQuitada()) {
            finalizarResolucaoSeQuitada();
        }

        return falido;
    }

    private void validarDividaPendente() {
        if (estado != EstadoPartida.AGUARDANDO_PAGAMENTO
            || dividaPendente == null) {
            throw new IllegalStateException(
                "Não existe uma dívida pendente para resolver."
            );
        }
    }

    private void finalizarResolucaoSeQuitada() {
        if (!dividaPendente.estaQuitada()) {
            return;
        }

        dividaPendente = null;

        if (deslocamentoAposPagamentoFianca != null) {
            int deslocamento = deslocamentoAposPagamentoFianca;
            deslocamentoAposPagamentoFianca = null;

            Jogador jogador = getJogadorAtual().orElseThrow(
                () -> new IllegalStateException(
                    "Não existe jogador atual para continuar a jogada."
                )
            );

            estado = EstadoPartida.EM_ANDAMENTO;
            jogador.alterarSituacao(SituacaoJogador.ATIVO);
            tentativasPrisao.put(jogador, 0);

            executarMovimento(jogador, deslocamento);
            return;
        }

        verificarSeExisteVencedor();

        if (estado != EstadoPartida.ENCERRADA) {
            estado = EstadoPartida.EM_ANDAMENTO;
        }
    }

    private void validarJogadorDaPartida(Jogador jogador) {
        if (jogador == null) {
            throw new IllegalArgumentException(
                "O jogador não pode ser nulo."
            );
        }

        if (!jogadores.contains(jogador)) {
            throw new IllegalArgumentException(
                "O jogador não pertence a esta partida."
            );
        }
    }

    private void validarPartidaEmAndamento() {
        if (estado != EstadoPartida.EM_ANDAMENTO) {
            throw new IllegalStateException(
                "A partida não está disponível para movimentação."
            );
        }
    }
}
