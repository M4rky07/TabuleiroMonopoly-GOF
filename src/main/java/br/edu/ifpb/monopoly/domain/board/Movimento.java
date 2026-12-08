package br.edu.ifpb.monopoly.domain.board;

public record Movimento(
        int posicaoOrigem,
        int posicaoDestino,
        int deslocamento,
        int voltasCompletas
) {

    public Movimento {
        if (posicaoOrigem < 0) {
            throw new IllegalArgumentException("A posição de origem não pode ser negativa.");
        }

        if (posicaoDestino < 0) {
            throw new IllegalArgumentException("A posição de destino não pode ser negativa.");
        }

        if (deslocamento < 0) {
            throw new IllegalArgumentException("O deslocamento não pode ser negativo.");
        }

        if (voltasCompletas < 0) {
            throw new IllegalArgumentException("As voltas completas não podem ser negativas.");
        }
    }
}
