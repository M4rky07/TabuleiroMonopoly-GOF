
package br.edu.ifpb.monopoly.domain.board;

import br.edu.ifpb.monopoly.domain.rule.ContextoDeJogo;

public class Empresa extends Propriedade {

    private static final long MULTIPLICADOR_UMA_EMPRESA = 4L;
    private static final long MULTIPLICADOR_DUAS_EMPRESAS = 10L;

    public Empresa(String nome, long preco) {
        super(nome, preco);
    }

    @Override
    protected long calcularAluguel(ContextoDeJogo contexto) {
        int somaDados = contexto.lancarDadosParaAluguel();
        int quantidadeEmpresas = contexto.contarEmpresasDo(getDono());

        if (somaDados <= 0) {
            throw new IllegalStateException(
                "A soma dos dados deve ser positiva."
            );
        }

        long multiplicador;

        if (quantidadeEmpresas == 1) {
            multiplicador = MULTIPLICADOR_UMA_EMPRESA;
        } else if (quantidadeEmpresas == 2) {
            multiplicador = MULTIPLICADOR_DUAS_EMPRESAS;
        } else {
            throw new IllegalStateException(
                "Quantidade de empresas do proprietário inválida: "
                + quantidadeEmpresas
            );
        }

        return Math.multiplyExact((long) somaDados, multiplicador);
    }
}
