package br.edu.ifpb.monopoly.presentation.controller;

import br.edu.ifpb.monopoly.application.service.Partida;
import br.edu.ifpb.monopoly.presentation.view.ConfiguracaoPartidaView;
import br.edu.ifpb.monopoly.presentation.view.MenuView;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.util.Optional;

public class MenuController {

    private final Stage stage;
    private final MenuView view;
    private final Scene menuScene;
    private final Scene configuracaoScene;
    private final ConfiguracaoPartidaController configuracaoController;
    private TabuleiroController tabuleiroController;

    public MenuController(Stage stage) {
        this.stage = stage;
        this.view = new MenuView();
        this.menuScene = new Scene(view, 960, 680);

        ConfiguracaoPartidaView configuracaoView = new ConfiguracaoPartidaView();
        this.configuracaoController = new ConfiguracaoPartidaController(
            stage,
            configuracaoView,
            this::mostrar,
            this::mostrarTabuleiro
        );
        this.configuracaoScene = new Scene(configuracaoView, 960, 680);
        configurarAcoes();
    }

    public void mostrar() {
        stage.setScene(menuScene);
        stage.centerOnScreen();
    }

    public Optional<Partida> getPartidaCriada() {
        if (configuracaoController == null) {
            return Optional.empty();
        }
        return configuracaoController.getPartidaCriada();
    }

    private void configurarAcoes() {
        view.getIniciarPartidaButton().setOnAction(event -> mostrarConfiguracao());
        view.getSairButton().setOnAction(event -> stage.close());
    }

    private void mostrarConfiguracao() {
        stage.setScene(configuracaoScene);
        stage.centerOnScreen();
    }

    private void mostrarTabuleiro(Partida partida) {
        tabuleiroController = new TabuleiroController(stage, partida);
        tabuleiroController.mostrar();
    }
}
