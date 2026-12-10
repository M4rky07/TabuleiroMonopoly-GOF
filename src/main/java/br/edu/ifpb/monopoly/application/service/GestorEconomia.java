
package br.edu.ifpb.monopoly.application.service;

import br.edu.ifpb.monopoly.domain.exception.PagamentoInsuficienteException;
import br.edu.ifpb.monopoly.domain.model.Jogador;

/**
 * Responsável por coordenar as operações financeiras
 * realizadas durante a partida.
 */
public class GestorEconomia {

    /**
     * Adiciona dinheiro ao saldo do jogador.
     */
    public void bonificar(Jogador jogador, long valor) {
        validarJogador(jogador);
        validarValor(valor);

        jogador.creditar(valor);
    }

    /**
     * Cobra um imposto do jogador.
     * O valor é destinado ao banco.
     */
    public void cobrarImposto(Jogador jogador, long valor) {
        validarJogador(jogador);
        validarValor(valor);
        validarSaldo(jogador, valor);

        jogador.debitar(valor);
    }

    /**
     * Cobra aluguel de um jogador e transfere
     * o valor recebido para o proprietário.
     */
    public void cobrarAluguel(
        Jogador pagador,
        Jogador recebedor,
        long valor
    ) {
        validarJogador(pagador);
        validarJogador(recebedor);
        validarValor(valor);

        if (pagador == recebedor) {
            throw new IllegalArgumentException(
                "O pagador e o recebedor não podem ser o mesmo jogador."
            );
        }

        validarSaldo(pagador, valor);

        // Verifica antecipadamente se o crédito pode ser realizado.
        Math.addExact(recebedor.getSaldo(), valor);

        pagador.debitar(valor);
        recebedor.creditar(valor);
    }

    private void validarJogador(Jogador jogador) {
        if (jogador == null) {
            throw new IllegalArgumentException(
                "O jogador não pode ser nulo."
            );
        }
    }

    private void validarValor(long valor) {
        if (valor <= 0) {
            throw new IllegalArgumentException(
                "O valor deve ser positivo."
            );
        }
    }

    private void validarSaldo(Jogador jogador, long valor) {
        if (jogador.getSaldo() < valor) {
            throw new PagamentoInsuficienteException(
                "O jogador " + jogador.getNome()
                + " não possui saldo suficiente para realizar o pagamento."
            );
        }
    }
}
