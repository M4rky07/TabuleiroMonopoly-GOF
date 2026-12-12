
package br.edu.ifpb.monopoly.domain.model;

/**
 * Representa os possíveis estados de uma partida.
 */
public enum EstadoPartida {

    NAO_INICIADA,

    EM_ANDAMENTO,

    AGUARDANDO_DECISAO,

    AGUARDANDO_PAGAMENTO,

    ENCERRADA
}
