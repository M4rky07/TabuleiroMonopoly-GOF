
package br.edu.ifpb.monopoly.domain.model;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.HashSet;

public class OrdemJogadores {

    private final Dados dados;

    public OrdemJogadores(Dados dados) {
        if (dados == null) {
            throw new IllegalArgumentException("Os dados são obrigatórios.");
        }

        this.dados = dados;
    }

    public List<Jogador> definirOrdem(List<Jogador> jogadores) {
        if (jogadores == null || jogadores.isEmpty()) {
            throw new IllegalArgumentException("A lista de jogadores não pode ser vazia.");
        }

        if (jogadores.stream().anyMatch(jogador -> jogador == null)) {
            throw new IllegalArgumentException("A lista não pode conter jogadores nulos.");
        }

        if (new HashSet<>(jogadores).size() != jogadores.size()) {
            throw new IllegalArgumentException("A lista não pode conter jogadores duplicados.");
        }

        List<Jogador> participantes = new ArrayList<>(jogadores);
        List<Jogador> ordem = new ArrayList<>();

        while (!participantes.isEmpty()) {
            if (participantes.size() == 1) {
                ordem.add(participantes.get(0));
                break;
            }

            List<Jogador> disputando = new ArrayList<>(participantes);
            Jogador vencedor;

            while (true) {
                Map<Jogador, Integer> pontuacoes = new HashMap<>();

                for (Jogador jogador : disputando) {
                    pontuacoes.put(jogador, dados.lancar().getTotal());
                }

                int maiorPontuacao = pontuacoes.values().stream()
                        .max(Integer::compareTo)
                        .orElseThrow();

                List<Jogador> empatados = disputando.stream()
                        .filter(jogador -> pontuacoes.get(jogador) == maiorPontuacao)
                        .toList();

                if (empatados.size() == 1) {
                    vencedor = empatados.get(0);
                    break;
                }

                disputando = new ArrayList<>(empatados);
            }

            ordem.add(vencedor);
            participantes.remove(vencedor);
        }

        return List.copyOf(ordem);
    }
}
