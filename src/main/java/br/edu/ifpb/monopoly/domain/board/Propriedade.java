
package br.edu.ifpb.monopoly.domain.board;

import br.edu.ifpb.monopoly.domain.model.Jogador;
import br.edu.ifpb.monopoly.domain.rule.ContextoDeJogo;

/**
 * Representa uma propriedade que pode ser adquirida pelos jogadores.
 */
public abstract class Propriedade extends Casa {

    private final long preco;
    private Jogador dono;

    protected Propriedade(String nome, long preco) {
        super(nome);

        if (preco <= 0) {
            throw new IllegalArgumentException(
                "O preço da propriedade deve ser positivo."
            );
        }

        this.preco = preco;
        this.dono = null;
    }

    public long getPreco() {
        return preco;
    }

    public Jogador getDono() {
        return dono;
    }

    public boolean estaDisponivel() {
        return dono == null;
    }

    public void definirDono(Jogador novoDono) {
        if (novoDono == null) {
            throw new IllegalArgumentException(
                "O proprietário não pode ser nulo."
            );
        }

        if (!estaDisponivel()) {
            throw new IllegalStateException(
                "Esta propriedade já possui proprietário."
            );
        }

        dono = novoDono;
    }

    public void transferirPara(Jogador novoDono) {
        if (novoDono == null) {
            throw new IllegalArgumentException(
                "O novo proprietário não pode ser nulo."
            );
        }

        if (dono == null) {
            throw new IllegalStateException(
                "Não é possível transferir uma propriedade sem proprietário."
            );
        }

        if (dono == novoDono) {
            throw new IllegalArgumentException(
                "A propriedade já pertence ao jogador informado."
            );
        }

        dono = novoDono;
    }

    public void devolverAoBanco() {
        if (dono == null) {
            throw new IllegalStateException(
                "A propriedade já pertence ao banco."
            );
        }

        dono = null;
    }

    /**
     * Define o comportamento comum quando o jogador para
     * em uma propriedade.
     */
    @Override
    public final void aoParar(Jogador jogador, ContextoDeJogo contexto) {
        if (dono == null) {
            contexto.oferecerCompra(jogador, this);
            return;
        }

        if (dono == jogador) {
            return;
        }

        long aluguel = calcularAluguel(contexto);

        contexto.cobrarAluguel(jogador, dono, aluguel);
    }

    /**
     * Cada tipo de propriedade define sua própria fórmula de aluguel.
     */
    protected abstract long calcularAluguel(ContextoDeJogo contexto);
}
