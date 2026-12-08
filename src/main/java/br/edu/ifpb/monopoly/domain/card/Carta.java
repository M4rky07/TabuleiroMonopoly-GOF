
package br.edu.ifpb.monopoly.domain.card;

import br.edu.ifpb.monopoly.domain.model.Jogador;
import br.edu.ifpb.monopoly.domain.rule.ContextoDeJogo;

/**
 * Define o contrato das cartas de Sorte ou Revés.
 */
public interface Carta {

    String descricao();

    void aplicar(Jogador jogador, ContextoDeJogo contexto);
}
