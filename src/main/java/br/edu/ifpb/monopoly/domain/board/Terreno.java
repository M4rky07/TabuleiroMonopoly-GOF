
package br.edu.ifpb.monopoly.domain.board;

import java.util.ArrayList;
import java.util.List;

import br.edu.ifpb.monopoly.domain.rule.ContextoDeJogo;

/**
 * Representa um terreno que pode receber melhorias.
 */
public class Terreno extends Propriedade implements Melhoravel {

    private final long aluguelBase;
    private final List<Melhoria> melhorias;

    public Terreno(String nome, long preco, long aluguelBase) {
        super(nome, preco);

        if (aluguelBase <= 0) {
            throw new IllegalArgumentException(
                "O aluguel base deve ser positivo."
            );
        }

        this.aluguelBase = aluguelBase;
        this.melhorias = new ArrayList<>();
    }

    public long getAluguelBase() {
        return aluguelBase;
    }

    @Override
    public void adicionarMelhoria(Melhoria melhoria) {
        if (melhoria == null) {
            throw new IllegalArgumentException(
                "A melhoria não pode ser nula."
            );
        }

        melhorias.add(melhoria);
    }

        @Override
    public void removerMelhoria(Melhoria melhoria) {
        if (melhoria == null) {
            throw new IllegalArgumentException(
                "A melhoria não pode ser nula."
            );
        }

        if (!melhorias.remove(melhoria)) {
            throw new IllegalArgumentException(
                "A melhoria não pertence a este terreno."
            );
        }
    }

    @Override
    public List<Melhoria> getMelhorias() {
        return List.copyOf(melhorias);
    }

    @Override
    public long calcularAcrescimoAluguel() {
        long total = 0;

        for (Melhoria melhoria : melhorias) {
            total = Math.addExact(total, melhoria.acrescimoAluguel());
        }

        return total;
    }

    @Override
    protected long calcularAluguel(ContextoDeJogo contexto) {
        return Math.addExact(
            aluguelBase,
            calcularAcrescimoAluguel()
        );
    }
}
