
package br.edu.ifpb.monopoly.domain.rule;

import br.edu.ifpb.monopoly.domain.card.Carta;
import br.edu.ifpb.monopoly.domain.model.Jogador;
import br.edu.ifpb.monopoly.domain.board.Propriedade;

/**
 * Define as operações que as regras do domínio podem solicitar
 * ao contexto da partida.
 */
public interface ContextoDeJogo {

    void bonificar(Jogador jogador, long valor);

    void cobrarImposto(Jogador jogador, long valor);

    void cobrarAluguel(Jogador pagador, Jogador recebedor, long valor);

    void oferecerCompra(Jogador jogador, Propriedade propriedade);

    int lancarDadosParaAluguel();

    int contarEmpresasDo(Jogador jogador);

    void enviarParaPrisao(Jogador jogador);

    Carta sortearCarta();
}
