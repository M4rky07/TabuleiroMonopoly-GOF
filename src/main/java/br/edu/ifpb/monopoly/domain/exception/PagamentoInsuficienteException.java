
package br.edu.ifpb.monopoly.domain.exception;

/**
 * Indica que um jogador não possui saldo suficiente
 * para realizar um pagamento.
 */
public class PagamentoInsuficienteException extends RuntimeException {

    public PagamentoInsuficienteException(String mensagem) {
        super(mensagem);
    }
}
