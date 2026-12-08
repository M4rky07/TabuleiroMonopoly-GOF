
package br.edu.ifpb.monopoly.domain.board;

/**
 * Representa uma melhoria que pode ser aplicada a um terreno.
 *
 * Armazena o nome, o custo e o acréscimo de aluguel
 * proporcionado pela melhoria.
 */
public record Melhoria(
    String nome,
    long custo,
    long acrescimoAluguel
) {

    public Melhoria {
        if (nome == null || nome.isBlank()) {
            throw new IllegalArgumentException(
                "O nome da melhoria não pode ser vazio."
            );
        }

        if (custo <= 0) {
            throw new IllegalArgumentException(
                "O custo da melhoria deve ser positivo."
            );
        }

        if (acrescimoAluguel < 0) {
            throw new IllegalArgumentException(
                "O acréscimo de aluguel não pode ser negativo."
            );
        }
    }
}
