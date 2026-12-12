package br.edu.ifpb.monopoly.presentation.controller;

import br.edu.ifpb.monopoly.application.service.Partida;
import br.edu.ifpb.monopoly.domain.board.Casa;
import br.edu.ifpb.monopoly.domain.model.EstadoPartida;
import br.edu.ifpb.monopoly.domain.model.Jogador;
import br.edu.ifpb.monopoly.domain.model.ResultadoDados;
import br.edu.ifpb.monopoly.domain.model.SituacaoJogador;
import br.edu.ifpb.monopoly.presentation.view.TabuleiroView;
import javafx.scene.Scene;
import javafx.stage.Stage;

public class TabuleiroController {

    private final Stage stage;
    private final Partida partida;
    private final TabuleiroView view;

    public TabuleiroController(Stage stage, Partida partida) {
        if (stage == null) {
            throw new IllegalArgumentException("A janela principal é obrigatória.");
        }
        if (partida == null) {
            throw new IllegalArgumentException("A partida é obrigatória.");
        }
        this.stage = stage;
        this.partida = partida;
        this.view = new TabuleiroView(partida);
        this.view.configurarAcaoLancarDados(this::lancarDados);
    }

    public Partida getPartida() {
        return partida;
    }

    public void mostrar() {
        stage.setScene(new Scene(view, 1200, 850));
        stage.centerOnScreen();
    }

    private void lancarDados() {
        if (!podeExecutarJogada()) {
            view.apresentarMensagem(
                "A jogada atual ainda precisa ser resolvida antes de lançar os dados novamente."
            );
            return;
        }

        Jogador jogadorDaJogada = partida.getJogadorAtual().orElse(null);
        if (jogadorDaJogada == null) {
            view.apresentarMensagem("Não há um jogador atual para realizar a jogada.");
            return;
        }

        int posicaoInicial = jogadorDaJogada.getPosicao();
        SituacaoJogador situacaoInicial = jogadorDaJogada.getSituacao();
        try {
            ResultadoDados resultado = partida.executarJogada();
            DescricaoMovimento movimento = descreverMovimento(
                jogadorDaJogada,
                situacaoInicial,
                posicaoInicial,
                resultado
            );

            if (podeAvancarTurno()) {
                partida.avancarTurno();
            }

            view.apresentarResultado(
                resultado,
                movimento.casaAlcancadaPelosDados(),
                movimento.posicaoFinal(),
                descreverProximaAcao(jogadorDaJogada, resultado)
            );
        } catch (IllegalArgumentException | IllegalStateException excecao) {
            String mensagem = excecao.getMessage();
            view.apresentarMensagem(
                mensagem == null || mensagem.isBlank()
                    ? "Não foi possível realizar a jogada."
                    : mensagem
            );
        }
    }

    private boolean podeExecutarJogada() {
        return partida.getEstado() == EstadoPartida.EM_ANDAMENTO
            && partida.getDecisaoPendente().isEmpty()
            && partida.getDividaPendente().isEmpty();
    }

    private boolean podeAvancarTurno() {
        return partida.getEstado() == EstadoPartida.EM_ANDAMENTO
            && partida.getDecisaoPendente().isEmpty()
            && partida.getDividaPendente().isEmpty();
    }

    private DescricaoMovimento descreverMovimento(
        Jogador jogador,
        SituacaoJogador situacaoInicial,
        int posicaoInicial,
        ResultadoDados resultado
    ) {
        int posicaoFinal = jogador.getPosicao();
        Casa casaFinal = partida.getTabuleiro().getCasa(posicaoFinal);

        if (!posicaoAlcancadaPelosDadosConhecida(
            situacaoInicial,
            jogador.getSituacao(),
            resultado
        )) {
            String casaDados = "Casa alcançada pelos dados: não determinável nesta jogada.";
            String finalJogada = jogador.getSituacao() == SituacaoJogador.PRESO
                ? jogador.getNome() + " terminou preso; posição final: casa "
                    + posicaoFinal + " (" + casaFinal.getNome() + ")."
                : "Posição final da jogada: casa " + posicaoFinal
                    + " (" + casaFinal.getNome() + ").";
            return new DescricaoMovimento(casaDados, finalJogada);
        }

        int posicaoAlcancadaPelosDados = partida.getTabuleiro().calcularDestino(
            posicaoInicial,
            resultado.getTotal()
        );
        Casa casaAlcancadaPelosDados = partida.getTabuleiro()
            .getCasa(posicaoAlcancadaPelosDados);
        String mensagemCasaDados = "Dados levaram " + jogador.getNome()
            + " à casa " + posicaoAlcancadaPelosDados + " ("
            + casaAlcancadaPelosDados.getNome() + ").";

        if (posicaoAlcancadaPelosDados != posicaoFinal) {
            return new DescricaoMovimento(
                mensagemCasaDados,
                "Após o efeito da casa, posição final: casa " + posicaoFinal
                    + " (" + casaFinal.getNome() + ")."
            );
        }

        return new DescricaoMovimento(
            mensagemCasaDados,
            "Posição final: casa " + posicaoFinal + " (" + casaFinal.getNome() + ")."
        );
    }

    private boolean posicaoAlcancadaPelosDadosConhecida(
        SituacaoJogador situacaoInicial,
        SituacaoJogador situacaoFinal,
        ResultadoDados resultado
    ) {
        if (situacaoInicial == SituacaoJogador.PRESO) {
            return resultado.saoIguais() || situacaoFinal == SituacaoJogador.ATIVO;
        }

        if (situacaoInicial == SituacaoJogador.ATIVO) {
            return !resultado.saoIguais() || situacaoFinal != SituacaoJogador.PRESO;
        }

        return false;
    }

    private String descreverProximaAcao(
        Jogador jogadorDaJogada,
        ResultadoDados resultado
    ) {
        if (partida.getEstado() == EstadoPartida.AGUARDANDO_DECISAO) {
            return partida.getDecisaoPendente()
                .map(decisao -> "Próxima ação: resolver a decisão de compra de "
                    + decisao.propriedade().getNome() + ".")
                .orElse("Próxima ação: resolver a decisão pendente.");
        }

        if (partida.getEstado() == EstadoPartida.AGUARDANDO_PAGAMENTO) {
            return partida.getDividaPendente()
                .map(divida -> "Próxima ação: resolver " + divida.getMotivo()
                    + " (" + divida.getValorRestante() + ").")
                .orElse("Próxima ação: resolver o pagamento pendente.");
        }

        if (partida.getEstado() == EstadoPartida.ENCERRADA) {
            return partida.getVencedor()
                .map(vencedor -> "Partida encerrada. Vencedor: " + vencedor.getNome() + ".")
                .orElse("Partida encerrada sem vencedor.");
        }

        Jogador proximoJogador = partida.getJogadorAtual().orElse(null);
        if (proximoJogador == jogadorDaJogada && resultado.saoIguais()) {
            return "Próxima ação: " + jogadorDaJogada.getNome()
                + " tem uma jogada extra.";
        }

        return proximoJogador == null
            ? "Próxima ação: nenhuma jogada disponível."
            : "Próxima ação: " + proximoJogador.getNome() + " lança os dados.";
    }

    private record DescricaoMovimento(
        String casaAlcancadaPelosDados,
        String posicaoFinal
    ) {
    }
}
