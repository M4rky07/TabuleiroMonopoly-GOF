
package br.edu.ifpb.monopoly.domain.board;

import br.edu.ifpb.monopoly.domain.model.Jogador;
import br.edu.ifpb.monopoly.domain.rule.ContextoDeJogo;

/**
 * Representa uma casa do tabuleiro.
 *
 * Cada tipo específico de casa implementa seu próprio comportamento
 * quando um jogador para nela.
 */
public abstract class Casa {

    private final String nome;

    protected Casa(String nome) {
        if (nome == null || nome.isBlank()) {
            throw new IllegalArgumentException("O nome da casa não pode ser vazio.");
        }

        this.nome = nome;
    }

    public String getNome() {
        return nome;
    }

    /**
     * Define o comportamento executado quando o jogador para na casa.
     */
    public abstract void aoParar(Jogador jogador, ContextoDeJogo contexto);

    /**
     * Define o comportamento executado quando o jogador passa pela casa.
     * Por padrão, a passagem não produz nenhum efeito.
     */
    public void aoPassar(Jogador jogador, ContextoDeJogo contexto) {
        // Comportamento padrão: não fazer nada.
    }
}
