package br.edu.ifpb.monopoly.domain.model;

import java.util.Random;

public class Dados {

    private final Random random;

    public Dados() {
        this(new Random());
    }

    public Dados(Random random) {
        if (random == null) {
            throw new IllegalArgumentException("O gerador aleatório é obrigatório.");
        }

        this.random = random;
    }

    public ResultadoDados lancar() {
        int primeiroDado = random.nextInt(6) + 1;
        int segundoDado = random.nextInt(6) + 1;

        return new ResultadoDados(primeiroDado, segundoDado);
    }
}
