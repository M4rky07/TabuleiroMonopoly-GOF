
package br.edu.ifpb.monopoly.domain.service;

import br.edu.ifpb.monopoly.domain.board.Melhoria;
import br.edu.ifpb.monopoly.domain.board.Melhoravel;
import br.edu.ifpb.monopoly.domain.board.Propriedade;
import br.edu.ifpb.monopoly.domain.model.Divida;
import br.edu.ifpb.monopoly.domain.model.Jogador;

import java.util.ArrayList;
import java.util.List;

public class GestorEconomia {

    private final List<Propriedade> propriedades;

    public GestorEconomia(List<Propriedade> propriedades) {
        if (propriedades == null) {
            throw new IllegalArgumentException(
                "A lista de propriedades não pode ser nula."
            );
        }

        if (propriedades.stream().anyMatch(propriedade -> propriedade == null)) {
            throw new IllegalArgumentException(
                "A lista não pode conter propriedades nulas."
            );
        }

        this.propriedades = List.copyOf(propriedades);
    }

    public long processarPagamento(Divida divida) {
        if (divida == null) {
            throw new IllegalArgumentException(
                "A dívida não pode ser nula."
            );
        }

        Jogador devedor = divida.getDevedor();

        long valorPagamento = Math.min(
            devedor.getSaldo(),
            divida.getValorRestante()
        );

        if (valorPagamento == 0) {
            return 0;
        }

        devedor.debitar(valorPagamento);

        Jogador credor = divida.getCredor();

        if (credor != null) {
            credor.creditar(valorPagamento);
        }

        divida.registrarPagamento(valorPagamento);

        return valorPagamento;
    }

    public long venderMelhorias(Jogador jogador) {
        if (jogador == null) {
            throw new IllegalArgumentException(
                "O jogador não pode ser nulo."
            );
        }

        long valorArrecadado = 0;

        for (Propriedade propriedade : propriedades) {
            if (propriedade.getDono() != jogador) {
                continue;
            }

            if (!(propriedade instanceof Melhoravel melhoravel)) {
                continue;
            }

            List<Melhoria> melhorias = new ArrayList<>(
                melhoravel.getMelhorias()
            );

            for (Melhoria melhoria : melhorias) {
                long valorVenda = melhoria.custo() / 2;

                long novoTotal = Math.addExact(
                    valorArrecadado,
                    valorVenda
                );

                if (valorVenda > 0) {
                    jogador.creditar(valorVenda);
                }

                melhoravel.removerMelhoria(melhoria);
                valorArrecadado = novoTotal;
            }
        }

        return valorArrecadado;
    }
}
