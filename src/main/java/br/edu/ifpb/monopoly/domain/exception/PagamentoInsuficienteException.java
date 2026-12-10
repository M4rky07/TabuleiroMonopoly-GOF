package br.edu.ifpb.monopoly.domain.exception;

public class PagamentoInsuficienteException extends RuntimeException {

    public PagamentoInsuficienteException(String mensagem) {
        super(mensagem);
    }
}
