package br.edu.ifpb.monopoly.presentation.controller;

import br.edu.ifpb.monopoly.application.service.Partida;
import br.edu.ifpb.monopoly.domain.model.Jogador;
import br.edu.ifpb.monopoly.factory.PartidaFactory;
import br.edu.ifpb.monopoly.presentation.view.ConfiguracaoPartidaView;
import javafx.scene.control.Alert;
import javafx.stage.Stage;

import java.util.Optional;
import java.util.function.Consumer;

public class ConfiguracaoPartidaController {

    private static final long SALDO_INICIAL = 150_000L;

    private final Stage stage;
    private final ConfiguracaoPartidaView view;
    private final Runnable acaoVoltar;
    private final Consumer<Partida> aoIniciarPartida;
    private Partida partidaCriada;

    public ConfiguracaoPartidaController(
        Stage stage,
        ConfiguracaoPartidaView view,
        Runnable acaoVoltar,
        Consumer<Partida> aoIniciarPartida
    ) {
        this.stage = stage;
        this.view = view;
        this.acaoVoltar = acaoVoltar;
        this.aoIniciarPartida = aoIniciarPartida;
        configurarAcoes();
    }

    public Optional<Partida> getPartidaCriada() {
        return Optional.ofNullable(partidaCriada);
    }

    private void configurarAcoes() {
        view.getIniciarButton().setOnAction(event -> iniciarPartida());
        view.getVoltarButton().setOnAction(event -> acaoVoltar.run());
    }

    private void iniciarPartida() {
        String nome1 = view.getNomeJogador1().trim();
        String nome2 = view.getNomeJogador2().trim();
        String personagem1 = view.getPersonagemJogador1();
        String personagem2 = view.getPersonagemJogador2();

        String erro = validar(nome1, nome2, personagem1, personagem2);
        if (erro != null) {
            view.getMensagem().setText(erro);
            return;
        }

        Jogador jogador1 = new Jogador(nome1, personagem1, SALDO_INICIAL);
        Jogador jogador2 = new Jogador(nome2, personagem2, SALDO_INICIAL);
        partidaCriada = PartidaFactory.criarPartidaPadrao(jogador1, jogador2);
        partidaCriada.iniciar();

        Alert confirmacao = new Alert(Alert.AlertType.INFORMATION);
        confirmacao.setTitle("Partida iniciada");
        confirmacao.setHeaderText("Tudo pronto para jogar!");
        confirmacao.setContentText("A partida foi criada e iniciada com sucesso.");
        confirmacao.initOwner(stage);
        confirmacao.showAndWait();
        aoIniciarPartida.accept(partidaCriada);
    }

    private String validar(
        String nome1,
        String nome2,
        String personagem1,
        String personagem2
    ) {
        if (nome1.isBlank() || nome2.isBlank()) {
            return "Informe o nome dos dois jogadores.";
        }
        if (nome1.equalsIgnoreCase(nome2)) {
            return "Os jogadores precisam ter nomes diferentes.";
        }
        if (personagem1 == null || personagem2 == null) {
            return "Selecione um personagem para cada jogador.";
        }
        if (personagem1.equals(personagem2)) {
            return "Cada jogador precisa escolher um personagem diferente.";
        }
        return null;
    }
}
