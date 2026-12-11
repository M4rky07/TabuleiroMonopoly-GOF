
package br.edu.ifpb.monopoly.application.service;

import br.edu.ifpb.monopoly.domain.card.Baralho;
import br.edu.ifpb.monopoly.domain.board.Empresa;
import br.edu.ifpb.monopoly.domain.board.Propriedade;
import br.edu.ifpb.monopoly.domain.card.Carta;
import br.edu.ifpb.monopoly.domain.model.SituacaoJogador;
import br.edu.ifpb.monopoly.domain.rule.ContextoDeJogo;
import br.edu.ifpb.monopoly.application.dto.DecisaoPendente;
import br.edu.ifpb.monopoly.application.dto.TipoDecisaoPendente;
import br.edu.ifpb.monopoly.domain.board.Tabuleiro;
import br.edu.ifpb.monopoly.domain.model.Dados;
import br.edu.ifpb.monopoly.domain.model.EstadoPartida;
import br.edu.ifpb.monopoly.domain.model.Jogador;
import br.edu.ifpb.monopoly.domain.model.OrdemJogadores;
import br.edu.ifpb.monopoly.domain.board.CasaInicio;

import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * Coordena o funcionamento geral de uma partida de Monopoly.
 *
 * Responsável por controlar os jogadores, os turnos,
 * os estados e a integração dos serviços do jogo.
 */
public class Partida implements ContextoDeJogo {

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
    private Jogador vencedor;


public Partida(
        List<Jogador> jogadores,
        Tabuleiro tabuleiro,
        Dados dados,
        GestorEconomia gestorEconomia) {

    this(
        jogadores,
        tabuleiro,
        dados,
        gestorEconomia,
        null,
        false
    );
}

public Partida(
        List<Jogador> jogadores,
        Tabuleiro tabuleiro,
        Dados dados,
        GestorEconomia gestorEconomia,
        Baralho baralho) {

    this(
        jogadores,
        tabuleiro,
        dados,
        gestorEconomia,
        baralho,
        true
    );
}

private Partida(
        List<Jogador> jogadores,
        Tabuleiro tabuleiro,
        Dados dados,
        GestorEconomia gestorEconomia,
        Baralho baralho,
        boolean exigirBaralho) {

    validarJogadores(jogadores);

    if (tabuleiro == null) {
        throw new IllegalArgumentException(
            "O tabuleiro é obrigatório."
        );
    }

    if (dados == null) {
        throw new IllegalArgumentException(
            "Os dados são obrigatórios."
        );
    }

    if (gestorEconomia == null) {
        throw new IllegalArgumentException(
            "O gestor de economia é obrigatório."
        );
    }

    if (exigirBaralho && baralho == null) {
        throw new IllegalArgumentException(
            "O baralho é obrigatório."
        );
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
    this.vencedor = null;

    for (Jogador jogador : jogadores) {
        tentativasPrisao.put(jogador, 0);
        duplasConsecutivas.put(jogador, 0);
    }
}


    private void validarJogadores(List<Jogador> jogadores) {
        if (jogadores == null || jogadores.size() < 2) {
            throw new IllegalArgumentException(
                    "A partida deve possuir pelo menos dois jogadores.");
        }

        if (jogadores.stream().anyMatch(jogador -> jogador == null)) {
            throw new IllegalArgumentException(
                    "A lista não pode conter jogadores nulos.");
        }

        if (new HashSet<>(jogadores).size() != jogadores.size()) {
            throw new IllegalArgumentException(
                    "A lista não pode conter jogadores duplicados.");
        }
    }

    @Override
    public void bonificar(Jogador jogador, long valor) {
        gestorEconomia.bonificar(jogador, valor);
    }

    @Override
    public void cobrarImposto(Jogador jogador, long valor) {
        gestorEconomia.cobrarImposto(jogador, valor);
    }

    @Override
    public void cobrarAluguel(
            Jogador pagador,
            Jogador recebedor,
            long valor) {
        gestorEconomia.cobrarAluguel(pagador, recebedor, valor);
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

    public Optional<Jogador> getVencedor() {
        return Optional.ofNullable(vencedor);
    }

    /**
     * Retorna a ordem dos jogadores definida para a partida.
     */
    public List<Jogador> getOrdemTurnos() {
        return ordemTurnos;
    }

    /**
     * Inicia a partida e define a ordem dos jogadores
     * por meio dos lançamentos dos dados.
     */
    public void iniciar() {
        if (estado != EstadoPartida.NAO_INICIADA) {
            throw new IllegalStateException(
                    "A partida já foi iniciada ou encerrada.");
        }

        List<Jogador> ordemDefinida = ordemJogadores.definirOrdem(jogadores);

        this.ordemTurnos = ordemDefinida;
        this.indiceJogadorAtual = 0;
        this.estado = EstadoPartida.EM_ANDAMENTO;
    }


@Override
public void visitarInicio(Jogador jogador) {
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

    if (estado != EstadoPartida.EM_ANDAMENTO) {
        throw new IllegalStateException(
            "A partida não está disponível para movimentação."
        );
    }

    jogador.atualizarPosicao(0);

    bonificar(
        jogador,
        CasaInicio.BONUS_POR_VOLTA
    );

    tabuleiro.getCasa(0).aoParar(jogador, this);
}


    @Override
    public void oferecerCompra(Jogador jogador, Propriedade propriedade) {
        if (jogador == null || propriedade == null) {
            throw new IllegalArgumentException(
                    "Jogador e propriedade são obrigatórios.");
        }

        if (estado != EstadoPartida.EM_ANDAMENTO) {
            throw new IllegalStateException(
                    "Não é possível oferecer uma compra neste estado da partida.");
        }

        if (!propriedade.estaDisponivel()) {
            throw new IllegalStateException(
                    "A propriedade já possui proprietário.");
        }

        decisaoPendente = new DecisaoPendente(
                br.edu.ifpb.monopoly.application.dto.TipoDecisaoPendente.COMPRA_PROPRIEDADE,
                jogador,
                propriedade);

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
                    "O jogador não pode ser nulo.");
        }

        return (int) tabuleiro.getCasas().stream()
                .filter(casa -> casa instanceof Empresa)
                .map(casa -> (Empresa) casa)
                .filter(empresa -> empresa.getDono() == jogador)
                .count();
    }

    @Override
    public void enviarParaPrisao(Jogador jogador) {
        if (jogador == null) {
            throw new IllegalArgumentException(
                    "O jogador não pode ser nulo.");
        }

        jogador.alterarSituacao(SituacaoJogador.PRESO);
        jogador.atualizarPosicao(23);

        tentativasPrisao.put(jogador, 0);
        duplasConsecutivas.put(jogador, 0);
    }


@Override
public void moverPorCarta(Jogador jogador, int deslocamento) {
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

    if (estado != EstadoPartida.EM_ANDAMENTO) {
        throw new IllegalStateException(
            "A partida não está disponível para movimentação."
        );
    }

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

    boolean passouPeloInicio = false;

        if (deslocamento > 0) {
        passouPeloInicio =
        origem + deslocamento >= quantidadeCasas;
        } else {
            passouPeloInicio =
                origem > 0 && origem + deslocamento <= 0;
        }

    jogador.atualizarPosicao(destino);

    if (passouPeloInicio) {
        bonificar(
            jogador,
            CasaInicio.BONUS_POR_VOLTA
        );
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

    return baralho.sortearCarta();
}
}
