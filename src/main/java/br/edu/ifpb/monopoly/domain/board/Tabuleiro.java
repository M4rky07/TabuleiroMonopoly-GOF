
package br.edu.ifpb.monopoly.domain.board;

import java.util.ArrayList;
import java.util.List;

public class Tabuleiro {

    private final int quantidadeCasas;
    private final List<Casa> casas;

    /**
     * Construtor utilizado quando precisamos apenas
     * da quantidade de casas para calcular movimentos.
     */
    public Tabuleiro(int quantidadeCasas) {
        if (quantidadeCasas < 2) {
            throw new IllegalArgumentException(
                "O tabuleiro deve possuir pelo menos duas casas."
            );
        }

        this.quantidadeCasas = quantidadeCasas;
        this.casas = List.of();
    }

    /**
     * Construtor utilizado para criar um tabuleiro
     * com suas casas reais.
     */
    public Tabuleiro(List<Casa> casas) {
        if (casas == null || casas.size() < 2) {
            throw new IllegalArgumentException(
                "O tabuleiro deve possuir pelo menos duas casas."
            );
        }

        if (casas.stream().anyMatch(casa -> casa == null)) {
            throw new IllegalArgumentException(
                "O tabuleiro não pode possuir casas nulas."
            );
        }

        this.quantidadeCasas = casas.size();
        this.casas = List.copyOf(casas);
    }

    public int getQuantidadeCasas() {
        return quantidadeCasas;
    }

    /**
     * Retorna a casa localizada na posição informada.
     */
    public Casa getCasa(int posicao) {
        if (casas.isEmpty()) {
            throw new IllegalStateException(
                "Este tabuleiro não possui casas configuradas."
            );
        }

        if (posicao < 0 || posicao >= quantidadeCasas) {
            throw new IllegalArgumentException(
                "Posição inválida."
            );
        }

        return casas.get(posicao);
    }

    /**
     * Retorna uma lista não modificável das casas.
     */
    public List<Casa> getCasas() {
        return casas;
    }

    /**
     * Retorna todas as propriedades existentes no tabuleiro.
     */
    public List<Propriedade> getPropriedades() {
        return casas.stream()
            .filter(Propriedade.class::isInstance)
            .map(Propriedade.class::cast)
            .toList();
    }

    public int calcularDestino(int posicaoAtual, int deslocamento) {
        validarMovimento(posicaoAtual, deslocamento);

        return (int) (
            ((long) posicaoAtual + deslocamento) % quantidadeCasas
        );
    }

    public int calcularCasasAtravessadas(
        int posicaoAtual,
        int deslocamento
    ) {
        validarMovimento(posicaoAtual, deslocamento);

        return (int) (
            ((long) posicaoAtual + deslocamento) / quantidadeCasas
        );
    }

    public Movimento calcularMovimento(
        int posicaoAtual,
        int deslocamento
    ) {
        int destino = calcularDestino(posicaoAtual, deslocamento);

        int voltas = calcularCasasAtravessadas(
            posicaoAtual,
            deslocamento
        );

        List<Integer> posicoesAtravessadas = new ArrayList<>();

        for (int passo = 1; passo < deslocamento; passo++) {
            int posicao = (int) (
                ((long) posicaoAtual + passo) % quantidadeCasas
            );

            posicoesAtravessadas.add(posicao);
        }

        return new Movimento(
            posicaoAtual,
            destino,
            deslocamento,
            voltas,
            posicoesAtravessadas
        );
    }

    private void validarMovimento(
        int posicaoAtual,
        int deslocamento
    ) {
        if (posicaoAtual < 0 || posicaoAtual >= quantidadeCasas) {
            throw new IllegalArgumentException(
                "Posição atual inválida."
            );
        }

        if (deslocamento < 0) {
            throw new IllegalArgumentException(
                "O deslocamento não pode ser negativo."
            );
        }
    }
}
