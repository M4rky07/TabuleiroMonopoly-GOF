
package br.edu.ifpb.monopoly.domain.model;

/**
 * Representa os possíveis estados de uma partida.
 */
public enum EstadoPartida {

    /**
     * A partida ainda não foi iniciada.
     */
    NAO_INICIADA,

    /**
     * A partida está em andamento.
     */
    EM_ANDAMENTO,

    /**
     * A partida está aguardando uma decisão de um jogador.
     */
    AGUARDANDO_DECISAO,

    /**
     * A partida foi encerrada.
     */
    ENCERRADA
}
