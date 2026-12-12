
package br.edu.ifpb.monopoly.application.service;

import br.edu.ifpb.monopoly.domain.board.Melhoria;
import br.edu.ifpb.monopoly.domain.board.Melhoravel;
import br.edu.ifpb.monopoly.domain.board.Propriedade;
import br.edu.ifpb.monopoly.domain.board.Tabuleiro;
import br.edu.ifpb.monopoly.domain.exception.PagamentoInsuficienteException;
import br.edu.ifpb.monopoly.domain.model.Divida;
import br.edu.ifpb.monopoly.domain.model.Jogador;
import br.edu.ifpb.monopoly.domain.model.SituacaoJogador;

import java.util.ArrayList;
import java.util.List;

public class GestorEconomia {

    private final List<Propriedade> propriedades;
    private final boolean tabuleiroConfigurado;

    public GestorEconomia() {
        this.propriedades = List.of();
        this.tabuleiroConfigurado = false;
    }

    public GestorEconomia(Tabuleiro tabuleiro) {
        if (tabuleiro == null) {
            throw new IllegalArgumentException(
                "O tabuleiro não pode ser nulo."
            );
        }

        this.propriedades = tabuleiro.getPropriedades();
        this.tabuleiroConfigurado = true;
    }

    public void bonificar(Jogador jogador, long valor) {
        validarJogador(jogador);
        validarValor(valor);

        jogador.creditar(valor);
    }

    public void cobrarImposto(Jogador jogador, long valor) {
        validarJogador(jogador);
        validarValor(valor);

        if (jogador.getSaldo() < valor) {
            Divida divida = new Divida(
                jogador,
                null,
                valor,
                "Pagamento de imposto"
            );

            throw new PagamentoInsuficienteException(
                "O jogador " + jogador.getNome()
                + " não possui saldo suficiente para realizar o pagamento.",
                divida
            );
        }

        jogador.debitar(valor);
    }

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

        if (pagador.getSaldo() < valor) {
            Divida divida = new Divida(
                pagador,
                recebedor,
                valor,
                "Pagamento de aluguel"
            );

            throw new PagamentoInsuficienteException(
                "O jogador " + pagador.getNome()
                + " não possui saldo suficiente para realizar o pagamento.",
                divida
            );
        }

        Math.addExact(recebedor.getSaldo(), valor);

        pagador.debitar(valor);
        recebedor.creditar(valor);
    }

    public long processarPagamento(Divida divida) {
        validarDivida(divida);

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
        validarJogador(jogador);
        validarTabuleiroConfigurado();

        PlanoVenda plano = prepararVendaMelhorias(jogador);

        aplicarVendaMelhorias(jogador, plano);

        return plano.valorTotal();
    }

    public void transferirPropriedades(Divida divida) {
        validarDivida(divida);
        validarTabuleiroConfigurado();

        if (divida.estaQuitada()) {
            throw new IllegalStateException(
                "Não é possível transferir propriedades de uma dívida quitada."
            );
        }

        PlanoTransferencia plano = prepararTransferencia(
            divida.getDevedor(),
            divida.getCredor()
        );
        aplicarTransferencia(plano);
    }

    public boolean processarFalencia(Divida divida) {
        validarDivida(divida);
        validarTabuleiroConfigurado();

        Jogador devedor = divida.getDevedor();

        if (devedor.getSituacao() == SituacaoJogador.FALIDO) {
            throw new IllegalStateException(
                "O jogador já está falido."
            );
        }

        if (divida.estaQuitada()) {
            return false;
        }

        PlanoVenda plano = prepararVendaMelhorias(devedor);
        validarPlanoVenda(plano);

        long saldoAposVenda = Math.addExact(
            devedor.getSaldo(),
            plano.valorTotal()
        );

        long valorPagamento = Math.min(
            saldoAposVenda,
            divida.getValorRestante()
        );

        Jogador credor = divida.getCredor();

        if (credor != null && valorPagamento > 0) {
            Math.addExact(credor.getSaldo(), valorPagamento);
        }

        long valorRestante = divida.getValorRestante() - valorPagamento;
        PlanoTransferencia planoTransferencia = null;

        if (valorRestante > 0) {
            planoTransferencia = prepararTransferencia(devedor, credor);
        }

        aplicarVendaMelhorias(devedor, plano);

        if (valorPagamento > 0) {
            devedor.debitar(valorPagamento);

            if (credor != null) {
                credor.creditar(valorPagamento);
            }

            divida.registrarPagamento(valorPagamento);
        }

        if (valorRestante == 0) {
            return false;
        }

        aplicarTransferencia(planoTransferencia);
        devedor.alterarSituacao(SituacaoJogador.FALIDO);

        return true;
    }

    private PlanoVenda prepararVendaMelhorias(Jogador jogador) {
        List<Melhoravel> propriedadesComMelhorias = new ArrayList<>();
        List<List<Melhoria>> melhoriasPorPropriedade = new ArrayList<>();

        long valorTotal = 0;

        for (Propriedade propriedade : propriedades) {
            if (propriedade.getDono() != jogador) {
                continue;
            }

            if (!(propriedade instanceof Melhoravel melhoravel)) {
                continue;
            }

            List<Melhoria> melhorias = List.copyOf(
                melhoravel.getMelhorias()
            );

            for (Melhoria melhoria : melhorias) {
                valorTotal = Math.addExact(
                    valorTotal,
                    melhoria.custo() / 2
                );
            }

            if (!melhorias.isEmpty()) {
                propriedadesComMelhorias.add(melhoravel);
                melhoriasPorPropriedade.add(melhorias);
            }
        }

        Math.addExact(jogador.getSaldo(), valorTotal);

        return new PlanoVenda(
            valorTotal,
            propriedadesComMelhorias,
            melhoriasPorPropriedade
        );
    }

    private void aplicarVendaMelhorias(
        Jogador jogador,
        PlanoVenda plano
    ) {
        validarPlanoVenda(plano);

        if (plano.valorTotal() > 0) {
            jogador.creditar(plano.valorTotal());
        }

        for (int i = 0; i < plano.propriedades().size(); i++) {
            Melhoravel melhoravel = plano.propriedades().get(i);

            for (Melhoria melhoria : plano.melhorias().get(i)) {
                melhoravel.removerMelhoria(melhoria);
            }
        }
    }

    private void validarPlanoVenda(PlanoVenda plano) {
        for (int i = 0; i < plano.propriedades().size(); i++) {
            Melhoravel melhoravel = plano.propriedades().get(i);
            List<Melhoria> melhoriasEsperadas = plano.melhorias().get(i);

            if (!melhoriasEsperadas.equals(melhoravel.getMelhorias())) {
                throw new IllegalStateException(
                    "As melhorias da propriedade foram alteradas durante a operação."
                );
            }
        }
    }

    private PlanoTransferencia prepararTransferencia(
        Jogador devedor,
        Jogador credor
    ) {
        if (credor == devedor) {
            throw new IllegalArgumentException(
                "O devedor não pode receber suas próprias propriedades."
            );
        }

        List<Propriedade> propriedadesTransferidas = new ArrayList<>();

        for (Propriedade propriedade : propriedades) {
            Jogador dono = propriedade.getDono();
            if (dono == devedor) {
                propriedadesTransferidas.add(propriedade);
            }
        }

        PlanoTransferencia plano = new PlanoTransferencia(
            devedor,
            credor,
            propriedadesTransferidas
        );
        validarPlanoTransferencia(plano);
        return plano;
    }

    private void validarPlanoTransferencia(PlanoTransferencia plano) {
        for (Propriedade propriedade : plano.propriedades()) {
            Jogador dono = propriedade.getDono();
            if (dono != plano.devedor()) {
                throw new IllegalStateException(
                    "A propriedade deixou de pertencer ao devedor durante a operação."
                );
            }

            if (plano.credor() == null) {
                if (propriedade.estaDisponivel()) {
                    throw new IllegalStateException(
                        "Não é possível devolver ao banco uma propriedade sem proprietário."
                    );
                }
            } else if (dono == plano.credor()) {
                throw new IllegalStateException(
                    "A propriedade já pertence ao credor."
                );
            }
        }
    }

    private void aplicarTransferencia(PlanoTransferencia plano) {
        for (Propriedade propriedade : plano.propriedades()) {
            if (plano.credor() == null) {
                propriedade.devolverAoBanco();
            } else {
                propriedade.transferirPara(plano.credor());
            }
        }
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

    private void validarDivida(Divida divida) {
        if (divida == null) {
            throw new IllegalArgumentException(
                "A dívida não pode ser nula."
            );
        }
    }

    private void validarTabuleiroConfigurado() {
        if (!tabuleiroConfigurado) {
            throw new IllegalStateException(
                "O tabuleiro deve estar configurado para esta operação."
            );
        }
    }

    private record PlanoVenda(
        long valorTotal,
        List<Melhoravel> propriedades,
        List<List<Melhoria>> melhorias
    ) {
    }

    private record PlanoTransferencia(
        Jogador devedor,
        Jogador credor,
        List<Propriedade> propriedades
    ) {
    }
}
