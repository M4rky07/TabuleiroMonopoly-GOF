
package br.edu.ifpb.monopoly.domain.board;

import br.edu.ifpb.monopoly.domain.rule.ContextoDeJogo;

/**
 * Representa um estabelecimento comercial que pode ser adquirido
 * por um jogador e gerar cobrança de aluguel.
 */
public class EstabelecimentoComercial extends Propriedade {

    private final long aluguelBase;

    public EstabelecimentoComercial(
        String nome,
        long preco,
        long aluguelBase
    ) {
        super(nome, preco);

        if (aluguelBase <= 0) {
            throw new IllegalArgumentException(
                "O aluguel base deve ser positivo."
            );
        }

        this.aluguelBase = aluguelBase;
    }

    public long getAluguelBase() {
        return aluguelBase;
    }

    @Override
    protected long calcularAluguel(ContextoDeJogo contexto) {
        return aluguelBase;
    }
}
