
package br.edu.ifpb.monopoly.domain.card;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;

/**
 * Responsável por armazenar, embaralhar e fornecer
 * as cartas de Sorte ou Revés.
 */
public class Baralho {

    private final List<Carta> cartas;
    private final Random random;
    private int indiceAtual;

    public Baralho(List<Carta> cartas) {
        this(cartas, new Random());
    }

    public Baralho(List<Carta> cartas, Random random) {
        if (cartas == null || cartas.isEmpty()) {
            throw new IllegalArgumentException(
                "O baralho deve possuir pelo menos uma carta."
            );
        }

        if (cartas.stream().anyMatch(carta -> carta == null)) {
            throw new IllegalArgumentException(
                "O baralho não pode conter cartas nulas."
            );
        }

        if (random == null) {
            throw new IllegalArgumentException(
                "O gerador aleatório é obrigatório."
            );
        }

        this.cartas = new ArrayList<>(cartas);
        this.random = random;
        this.indiceAtual = 0;

        embaralhar();
    }

    public Carta sortearCarta() {
        if (indiceAtual >= cartas.size()) {
            embaralhar();
        }

        return cartas.get(indiceAtual++);
    }

    private void embaralhar() {
        Collections.shuffle(cartas, random);
        indiceAtual = 0;
    }

    public int getQuantidadeCartas() {
        return cartas.size();
    }
}
