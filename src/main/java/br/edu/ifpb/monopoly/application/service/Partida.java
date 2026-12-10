
package br.edu.ifpb.monopoly.application.service;

import br.edu.ifpb.monopoly.application.dto.DecisaoPendente;
import br.edu.ifpb.monopoly.domain.board.Tabuleiro;
import br.edu.ifpb.monopoly.domain.model.Dados;
import br.edu.ifpb.monopoly.domain.model.EstadoPartida;
import br.edu.ifpb.monopoly.domain.model.Jogador;
import br.edu.ifpb.monopoly.domain.model.OrdemJogadores;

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
public class Partida {

    private final List<Jogador> jogadores;
    private List<Jogador> ordemTurnos;
    private final Tabuleiro tabuleiro;
    private final Dados dados;
    private final OrdemJogadores ordemJogadores;
    private final GestorEconomia gestorEconomia;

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
        GestorEconomia gestorEconomia
    ) {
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

        this.jogadores = List.copyOf(jogadores);
        this.ordemTurnos = List.of();
        this.tabuleiro = tabuleiro;
        this.dados = dados;
        this.gestorEconomia = gestorEconomia;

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
                "A partida já foi iniciada ou encerrada."
            );
        }

        List<Jogador> ordemDefinida =
            ordemJogadores.definirOrdem(jogadores);

        this.ordemTurnos = ordemDefinida;
        this.indiceJogadorAtual = 0;
        this.estado = EstadoPartida.EM_ANDAMENTO;
    }
}
