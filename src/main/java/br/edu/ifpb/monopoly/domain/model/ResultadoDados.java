package br.edu.ifpb.monopoly.domain.model;

public record ResultadoDados(int primeiroDado, int segundoDado) {

    public ResultadoDados {
        if (primeiroDado < 1 || primeiroDado > 6) {
            throw new IllegalArgumentException("O primeiro dado deve ter um valor entre 1 e 6.");
        }

        if (segundoDado < 1 || segundoDado > 6) {
            throw new IllegalArgumentException("O segundo dado deve ter um valor entre 1 e 6.");
        }
    }

    public int getTotal() {
        return primeiroDado + segundoDado;
    }

    public boolean saoIguais() {
        return primeiroDado == segundoDado;
    }
}
