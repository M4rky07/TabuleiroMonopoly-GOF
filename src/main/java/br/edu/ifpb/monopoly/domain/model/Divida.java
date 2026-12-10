
package br.edu.ifpb.monopoly.domain.model;

public class Divida {

    private final Jogador devedor;
    private final Jogador credor;
    private final long valorOriginal;
    private final String motivo;

    private long valorRestante;

    public Divida(
        Jogador devedor,
        Jogador credor,
        long valorOriginal,
        String motivo
    ) {
        if (devedor == null) {
            throw new IllegalArgumentException(
                "O devedor não pode ser nulo."
            );
        }

        if (devedor == credor) {
            throw new IllegalArgumentException(
                "O jogador não pode dever a si mesmo."
            );
        }

        if (valorOriginal <= 0) {
            throw new IllegalArgumentException(
                "O valor da dívida deve ser positivo."
            );
        }

        if (motivo == null || motivo.isBlank()) {
            throw new IllegalArgumentException(
                "O motivo da dívida não pode ser vazio."
            );
        }

        this.devedor = devedor;
        this.credor = credor;
        this.valorOriginal = valorOriginal;
        this.valorRestante = valorOriginal;
        this.motivo = motivo;
    }

    public Jogador getDevedor() {
        return devedor;
    }

    public Jogador getCredor() {
        return credor;
    }

    public long getValorOriginal() {
        return valorOriginal;
    }

    public long getValorRestante() {
        return valorRestante;
    }

    public String getMotivo() {
        return motivo;
    }

    public boolean estaQuitada() {
        return valorRestante == 0;
    }

    public void registrarPagamento(long valor) {
        if (valor <= 0) {
            throw new IllegalArgumentException(
                "O pagamento deve ser positivo."
            );
        }

        if (valor > valorRestante) {
            throw new IllegalArgumentException(
                "O pagamento não pode exceder o valor restante."
            );
        }

        valorRestante -= valor;
    }
}
