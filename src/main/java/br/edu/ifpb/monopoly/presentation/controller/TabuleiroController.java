
package br.edu.ifpb.monopoly.presentation.controller;

import br.edu.ifpb.monopoly.application.dto.DecisaoPendente;
import br.edu.ifpb.monopoly.application.service.Partida;
import br.edu.ifpb.monopoly.domain.board.Casa;
import br.edu.ifpb.monopoly.domain.board.CasaDescanso;
import br.edu.ifpb.monopoly.domain.board.CasaImposto;
import br.edu.ifpb.monopoly.domain.board.CasaInicio;
import br.edu.ifpb.monopoly.domain.board.CasaPrisao;
import br.edu.ifpb.monopoly.domain.board.CasaSorteReves;
import br.edu.ifpb.monopoly.domain.board.CasaVisitaPrisao;
import br.edu.ifpb.monopoly.domain.board.Empresa;
import br.edu.ifpb.monopoly.domain.board.EstabelecimentoComercial;
import br.edu.ifpb.monopoly.domain.board.Propriedade;
import br.edu.ifpb.monopoly.domain.board.Terreno;
import br.edu.ifpb.monopoly.domain.model.Divida;
import br.edu.ifpb.monopoly.domain.model.EstadoPartida;
import br.edu.ifpb.monopoly.domain.model.Jogador;
import br.edu.ifpb.monopoly.domain.model.ResultadoDados;
import br.edu.ifpb.monopoly.domain.model.SituacaoJogador;
import br.edu.ifpb.monopoly.presentation.TabuleiroApresentacao;
import br.edu.ifpb.monopoly.presentation.TabuleiroApresentacao.TipoCasa;
import br.edu.ifpb.monopoly.presentation.view.TabuleiroView;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.util.List;
import java.util.Optional;

public class TabuleiroController {

    private final Stage stage;
    private final Partida partida;
    private final TabuleiroView view;

    private ResultadoDados ultimoResultadoDados;

    private String mensagemCasaDados =
        "Casa alcançada pelos dados: —";

    private String mensagemPosicaoFinal =
        "Posição final após os efeitos: —";

    public TabuleiroController(Stage stage, Partida partida) {
        if (stage == null || partida == null) {
            throw new IllegalArgumentException(
                "Stage e Partida são obrigatórios."
            );
        }

        this.stage = stage;
        this.partida = partida;
        this.view = new TabuleiroView(criarApresentacao());

        configurarAcoes();
        atualizarInterface();
    }

    public Partida getPartida() {
        return partida;
    }

    public void mostrar() {
        Scene cena = new Scene(view, 1200, 850);

        stage.setTitle("Monopoly Digital");
        stage.setScene(cena);
        stage.centerOnScreen();
        stage.show();
    }

    private void configurarAcoes() {
        view.configurarAcaoLancarDados(this::lancarDados);
        view.configurarAcaoAceitarCompra(this::aceitarCompra);
        view.configurarAcaoRecusarCompra(this::recusarCompra);
        view.configurarAcaoResolverDivida(this::resolverDivida);
        view.configurarAcaoVenderMelhorias(this::venderMelhorias);
        view.configurarAcaoDeclararFalencia(this::declararFalencia);
    }

    private void lancarDados() {
        executarAcao(() -> {
            if (!podeLancarDados()) {
                throw new IllegalStateException(
                    "Não é possível lançar os dados neste momento."
                );
            }

            Jogador jogadorDaJogada = partida.getJogadorAtual()
                .orElseThrow(
                    () -> new IllegalStateException(
                        "Não existe jogador atual."
                    )
                );

            int posicaoInicial = jogadorDaJogada.getPosicao();
            SituacaoJogador situacaoInicial =
                jogadorDaJogada.getSituacao();

            ultimoResultadoDados = partida.executarJogada();

            atualizarDescricaoMovimento(
                jogadorDaJogada,
                posicaoInicial,
                situacaoInicial,
                ultimoResultadoDados
            );

            if (podeAvancarTurno()) {
                partida.avancarTurno();
            }
        });
    }

    private void atualizarDescricaoMovimento(
        Jogador jogador,
        int posicaoInicial,
        SituacaoJogador situacaoInicial,
        ResultadoDados resultado
    ) {
        Integer posicaoAlcancada =
            partida.getUltimaPosicaoAlcancadaPelosDados();

        if (posicaoAlcancada != null) {
            Casa casaAlcancada = partida.getTabuleiro()
                .getCasa(posicaoAlcancada);

            mensagemCasaDados =
                "Destino previsto pelos dados: "
                    + casaAlcancada.getNome() + ".";
        } else {
            mensagemCasaDados =
                "Destino previsto pelos dados: não houve deslocamento.";
        }

        int posicaoFinal = jogador.getPosicao();

        Casa casaFinal = partida.getTabuleiro()
            .getCasa(posicaoFinal);

        mensagemPosicaoFinal =
            "Posição final após os efeitos: casa "
                + posicaoFinal + " (" + casaFinal.getNome() + ").";

        if (situacaoInicial == SituacaoJogador.PRESO
            && jogador.getSituacao() == SituacaoJogador.PRESO) {
            mensagemPosicaoFinal =
                jogador.getNome() + " continua preso na casa "
                    + posicaoFinal + " (" + casaFinal.getNome() + ").";
        }

        if (posicaoInicial == posicaoFinal && posicaoAlcancada == null) {
            mensagemPosicaoFinal =
                "Posição final: casa " + posicaoFinal
                    + " (" + casaFinal.getNome() + ").";
        }

        String mensagemCarta = partida.getMensagemUltimaCarta();

        if (mensagemCarta != null && !mensagemCarta.isBlank()) {
            mensagemPosicaoFinal += " — " + mensagemCarta;
        }
    }

    private void aceitarCompra() {
        executarAcao(partida::aceitarCompra);
    }

    private void recusarCompra() {
        executarAcao(partida::recusarCompra);
    }

    private void resolverDivida() {
        executarAcao(partida::resolverDivida);
    }

    private void venderMelhorias() {
        executarAcao(partida::venderMelhoriasParaPagarDivida);
    }

    private void declararFalencia() {
        executarAcao(partida::declararFalencia);
    }

    private void executarAcao(Runnable acao) {
        try {
            acao.run();
            atualizarInterface();
        } catch (IllegalArgumentException | IllegalStateException e) {
            String mensagem = e.getMessage();

            view.apresentarMensagem(
                mensagem == null || mensagem.isBlank()
                    ? "Não foi possível executar a ação."
                    : mensagem
            );

            atualizarInterface();
        }
    }

    private void atualizarInterface() {
        view.apresentarEstado(criarApresentacao());
        atualizarDecisaoCompra();
        atualizarDivida();
    }

    private void atualizarDecisaoCompra() {
        Optional<DecisaoPendente> decisao =
            partida.getDecisaoPendente();

        if (decisao.isPresent()) {
            DecisaoPendente pendente = decisao.get();

            view.apresentarDecisaoCompra(
                pendente.jogador().getNome(),
                pendente.propriedade().getNome(),
                pendente.propriedade().getPreco()
            );
        } else {
            view.limparDecisaoCompra();
        }
    }

    private void atualizarDivida() {
        Optional<Divida> divida = partida.getDividaPendente();

        if (divida.isPresent()) {
            Divida pendente = divida.get();

            String credor = pendente.getCredor() == null
                ? "Banco"
                : pendente.getCredor().getNome();

            view.apresentarDivida(
                pendente.getDevedor().getNome(),
                credor,
                pendente.getValorOriginal(),
                pendente.getValorRestante(),
                pendente.getMotivo()
            );
        } else {
            view.limparDivida();
        }
    }

    private TabuleiroApresentacao criarApresentacao() {
        List<TabuleiroApresentacao.Casa> casas =
            partida.getTabuleiro()
                .getCasas()
                .stream()
                .map(this::converterCasa)
                .toList();

        List<TabuleiroApresentacao.Jogador> jogadores =
            partida.getJogadores()
                .stream()
                .map(this::converterJogador)
                .toList();

        int indiceJogadorAtual = partida.getJogadorAtual()
            .map(partida.getJogadores()::indexOf)
            .orElse(-1);

        TabuleiroApresentacao.ResultadoDados resultado =
            ultimoResultadoDados == null
                ? null
                : new TabuleiroApresentacao.ResultadoDados(
                    ultimoResultadoDados.primeiroDado(),
                    ultimoResultadoDados.segundoDado(),
                    ultimoResultadoDados.getTotal()
                );

        return new TabuleiroApresentacao(
            casas,
            jogadores,
            partida.getEstado().name(),
            indiceJogadorAtual,
            resultado,
            mensagemCasaDados,
            mensagemPosicaoFinal,
            descreverProximaAcao(),
            podeLancarDados()
        );
    }

    private TabuleiroApresentacao.Casa converterCasa(Casa casa) {
        TipoCasa tipo = identificarTipoCasa(casa);

        Long valorImposto = casa instanceof CasaImposto imposto
            ? imposto.getValorImposto()
            : null;

        Long preco = casa instanceof Propriedade propriedade
            ? propriedade.getPreco()
            : null;

        String dono = casa instanceof Propriedade propriedade
            && propriedade.getDono() != null
                ? propriedade.getDono().getNome()
                : null;

        Long aluguelBase = null;
        List<String> melhorias = List.of();

        if (casa instanceof Terreno terreno) {
            aluguelBase = terreno.getAluguelBase();

            melhorias = terreno.getMelhorias()
                .stream()
                .map(melhoria -> melhoria.nome())
                .toList();

        } else if (casa instanceof EstabelecimentoComercial estabelecimento) {
            aluguelBase = estabelecimento.getAluguelBase();
        }

        return new TabuleiroApresentacao.Casa(
            tipo,
            casa.getNome(),
            valorImposto,
            preco,
            dono,
            aluguelBase,
            melhorias
        );
    }

    private TipoCasa identificarTipoCasa(Casa casa) {
        if (casa instanceof Terreno) {
            return TipoCasa.TERRENO;
        }

        if (casa instanceof EstabelecimentoComercial) {
            return TipoCasa.ESTABELECIMENTO;
        }

        if (casa instanceof Empresa) {
            return TipoCasa.EMPRESA;
        }

        if (casa instanceof CasaInicio) {
            return TipoCasa.INICIO;
        }

        if (casa instanceof CasaImposto) {
            return TipoCasa.IMPOSTO;
        }

        if (casa instanceof CasaPrisao) {
            return TipoCasa.PRISAO;
        }

        if (casa instanceof CasaSorteReves) {
            return TipoCasa.SORTE_REVES;
        }

        if (casa instanceof CasaVisitaPrisao) {
            return TipoCasa.VISITA_PRISAO;
        }

        if (casa instanceof CasaDescanso) {
            return TipoCasa.DESCANSO;
        }

        return TipoCasa.OUTRA;
    }

    private TabuleiroApresentacao.Jogador converterJogador(
        Jogador jogador
    ) {
        return new TabuleiroApresentacao.Jogador(
            jogador.getNome(),
            jogador.getPersonagem(),
            jogador.getSaldo(),
            jogador.getSituacao().name(),
            jogador.getPosicao()
        );
    }

    private boolean podeLancarDados() {
        return partida.getEstado() == EstadoPartida.EM_ANDAMENTO
            && partida.getDecisaoPendente().isEmpty()
            && partida.getDividaPendente().isEmpty()
            && partida.getJogadorAtual().isPresent();
    }

    private boolean podeAvancarTurno() {
        return partida.getEstado() == EstadoPartida.EM_ANDAMENTO
            && partida.getDecisaoPendente().isEmpty()
            && partida.getDividaPendente().isEmpty();
    }

    private String descreverProximaAcao() {
        if (partida.getEstado() == EstadoPartida.AGUARDANDO_DECISAO) {
            return partida.getDecisaoPendente()
                .map(decisao ->
                    "Próxima ação: decidir sobre a compra de "
                        + decisao.propriedade().getNome() + "."
                )
                .orElse("Aguardando decisão de compra.");
        }

        if (partida.getEstado() == EstadoPartida.AGUARDANDO_PAGAMENTO) {
            return partida.getDividaPendente()
                .map(divida ->
                    "Próxima ação: resolver a dívida de "
                        + divida.getValorRestante() + "."
                )
                .orElse("Aguardando resolução de pagamento.");
        }

        if (partida.getEstado() == EstadoPartida.ENCERRADA) {
            return partida.getVencedor()
                .map(vencedor ->
                    "Partida encerrada. Vencedor: "
                        + vencedor.getNome() + "."
                )
                .orElse("Partida encerrada.");
        }

        return partida.getJogadorAtual()
            .map(jogador ->
                "Vez de " + jogador.getNome() + ". Lance os dados."
            )
            .orElse("Aguardando jogador.");
    }
}
