package br.edu.ifpb.monopoly.domain.board;

import java.util.List;

public record Movimento(
        int posicaoOrigem,
        int posicaoDestino,
        int deslocamento,
        int voltasCompletas,
        List<Integer> posicoesAtravessadas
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

        if (posicoesAtravessadas == null) {
            throw new IllegalArgumentException("As posições atravessadas são obrigatórias.");
        }

        if (posicoesAtravessadas.stream().anyMatch(posicao -> posicao == null || posicao < 0)) {
            throw new IllegalArgumentException("As posições atravessadas devem ser válidas.");
        }

        posicoesAtravessadas = List.copyOf(posicoesAtravessadas);
    }
}