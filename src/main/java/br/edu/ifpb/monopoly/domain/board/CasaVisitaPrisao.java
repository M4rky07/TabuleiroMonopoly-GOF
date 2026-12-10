package br.edu.ifpb.monopoly.domain.board;

import br.edu.ifpb.monopoly.domain.model.Jogador;
import br.edu.ifpb.monopoly.domain.rule.ContextoDeJogo;

/**
 * Representa a casa de visita à prisão.
 * O jogador apenas passa pela casa, sem ser enviado à prisão.
 */
public class CasaVisitaPrisao extends Casa {

    public CasaVisitaPrisao() {
        super("Visita à Prisão");
    }

    @Override
    public void aoParar(Jogador jogador, ContextoDeJogo contexto) {
        // Não produz nenhum efeito.
    }
}
