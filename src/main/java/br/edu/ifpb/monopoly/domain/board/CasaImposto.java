
package br.edu.ifpb.monopoly.domain.board;

import br.edu.ifpb.monopoly.domain.model.Jogador;
import br.edu.ifpb.monopoly.domain.rule.ContextoDeJogo;

/**
 * Representa uma casa que cobra imposto do jogador.
 */
public class CasaImposto extends Casa {

    private final long valorImposto;

    public CasaImposto(String nome, long valorImposto) {
        super(nome);

        if (valorImposto <= 0) {
            throw new IllegalArgumentException(
                "O valor do imposto deve ser positivo."
            );
        }

        this.valorImposto = valorImposto;
    }

    public long getValorImposto() {
        return valorImposto;
    }

    @Override
    public void aoParar(Jogador jogador, ContextoDeJogo contexto) {
        contexto.cobrarImposto(jogador, valorImposto);
    }
}
