package br.edu.ifpb.monopoly.domain.board;

import br.edu.ifpb.monopoly.domain.model.Jogador;
import br.edu.ifpb.monopoly.domain.rule.ContextoDeJogo;

/**
 * Representa uma casa de descanso.
 * Não produz efeitos financeiros quando o jogador para nela.
 */
public class CasaDescanso extends Casa {

    public CasaDescanso(String nome) {
        super(nome);
    }

    @Override
    public void aoParar(Jogador jogador, ContextoDeJogo contexto) {
        // Não produz nenhum efeito.
    }
}