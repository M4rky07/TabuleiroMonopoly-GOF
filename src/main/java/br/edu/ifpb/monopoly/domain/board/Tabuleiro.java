
package br.edu.ifpb.monopoly.domain.board;

import java.util.ArrayList;
import java.util.List;

public class Tabuleiro {

    private final int quantidadeCasas;

    public Tabuleiro(int quantidadeCasas) {
        if (quantidadeCasas < 2) {
            throw new IllegalArgumentException(
                    "O tabuleiro deve possuir pelo menos duas casas."
            );
        }

        this.quantidadeCasas = quantidadeCasas;
    }

    public int getQuantidadeCasas() {
        return quantidadeCasas;
    }

    public int calcularDestino(int posicaoAtual, int deslocamento) {
        if (posicaoAtual < 0 || posicaoAtual >= quantidadeCasas) {
            throw new IllegalArgumentException("Posição atual inválida.");
        }

        if (deslocamento < 0) {
            throw new IllegalArgumentException("O deslocamento não pode ser negativo.");
        }

        return (int) (((long) posicaoAtual + deslocamento) % quantidadeCasas);
    }

    public int calcularCasasAtravessadas(int posicaoAtual, int deslocamento) {
        if (posicaoAtual < 0 || posicaoAtual >= quantidadeCasas) {
            throw new IllegalArgumentException("Posição atual inválida.");
        }

        if (deslocamento < 0) {
            throw new IllegalArgumentException("O deslocamento não pode ser negativo.");
        }

        return (int) (((long) posicaoAtual + deslocamento) / quantidadeCasas);
    }

    public Movimento calcularMovimento(int posicaoAtual, int deslocamento) {
        int destino = calcularDestino(posicaoAtual, deslocamento);
        int voltas = calcularCasasAtravessadas(posicaoAtual, deslocamento);

        List<Integer> posicoesAtravessadas = new ArrayList<>();

        for (int passo = 1; passo < deslocamento; passo++) {
            int posicao = (int) (((long) posicaoAtual + passo) % quantidadeCasas);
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
}
