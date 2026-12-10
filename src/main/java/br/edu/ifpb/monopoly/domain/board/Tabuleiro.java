
package br.edu.ifpb.monopoly.domain.board;

import java.util.ArrayList;
import java.util.List;

public class Tabuleiro {

    private final List<Casa> casas;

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

        this.casas = List.copyOf(casas);
    }

    public int getQuantidadeCasas() {
        return casas.size();
    }

    public Casa getCasa(int posicao) {
        if (posicao < 0 || posicao >= casas.size()) {
            throw new IllegalArgumentException("Posição inválida.");
        }

        return casas.get(posicao);
    }


    public List<Propriedade> getPropriedades() {
        return casas.stream()
                .filter(Propriedade.class::isInstance)
                .map(Propriedade.class::cast)
                .toList();
    }


    public int calcularDestino(int posicaoAtual, int deslocamento) {
        validarMovimento(posicaoAtual, deslocamento);

        return (int) (((long) posicaoAtual + deslocamento) % casas.size());
    }

    public int calcularCasasAtravessadas(int posicaoAtual, int deslocamento) {
        validarMovimento(posicaoAtual, deslocamento);

        return (int) (((long) posicaoAtual + deslocamento) / casas.size());
    }

    public Movimento calcularMovimento(int posicaoAtual, int deslocamento) {
        int destino = calcularDestino(posicaoAtual, deslocamento);
        int voltas = calcularCasasAtravessadas(posicaoAtual, deslocamento);

        List<Integer> posicoesAtravessadas = new ArrayList<>();

        for (int passo = 1; passo < deslocamento; passo++) {
            int posicao = (int) (
                    ((long) posicaoAtual + passo) % casas.size()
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

    private void validarMovimento(int posicaoAtual, int deslocamento) {
        if (posicaoAtual < 0 || posicaoAtual >= casas.size()) {
            throw new IllegalArgumentException("Posição atual inválida.");
        }

        if (deslocamento < 0) {
            throw new IllegalArgumentException(
                    "O deslocamento não pode ser negativo."
            );
        }
    }
}
