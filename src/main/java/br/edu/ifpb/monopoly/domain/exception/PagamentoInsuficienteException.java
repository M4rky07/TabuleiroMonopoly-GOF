
package br.edu.ifpb.monopoly.domain.exception;

import br.edu.ifpb.monopoly.domain.model.Divida;

public class PagamentoInsuficienteException extends RuntimeException {

    private final Divida divida;

    public PagamentoInsuficienteException(String mensagem) {
        super(mensagem);
        this.divida = null;
    }

    public PagamentoInsuficienteException(String mensagem, Divida divida) {
        super(mensagem);

        if (divida == null) {
            throw new IllegalArgumentException(
                "A dívida não pode ser nula."
            );
        }

        this.divida = divida;
    }

    public Divida getDivida() {
        return divida;
    }
}
