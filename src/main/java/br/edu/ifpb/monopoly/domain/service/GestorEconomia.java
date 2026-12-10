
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

        Jogador credor = divida.getCredor();

        if (credor != null) {
            Math.addExact(credor.getSaldo(), valorPagamento);
        }

        devedor.debitar(valorPagamento);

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

        List<Melhoravel> propriedadesComMelhorias = new ArrayList<>();
        List<List<Melhoria>> melhoriasPorPropriedade = new ArrayList<>();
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
                valorArrecadado = Math.addExact(
                    valorArrecadado,
                    valorVenda
                );
            }

            propriedadesComMelhorias.add(melhoravel);
            melhoriasPorPropriedade.add(melhorias);
        }

        Math.addExact(jogador.getSaldo(), valorArrecadado);

        if (valorArrecadado > 0) {
            jogador.creditar(valorArrecadado);
        }

        for (int i = 0; i < propriedadesComMelhorias.size(); i++) {
            Melhoravel melhoravel = propriedadesComMelhorias.get(i);
            for (Melhoria melhoria : melhoriasPorPropriedade.get(i)) {
                melhoravel.removerMelhoria(melhoria);
            }
        }

        return valorArrecadado;
    }
}
