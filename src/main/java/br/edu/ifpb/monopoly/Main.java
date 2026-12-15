package br.edu.ifpb.monopoly;

import br.edu.ifpb.monopoly.application.service.Partida;
import br.edu.ifpb.monopoly.presentation.controller.MenuController;
import javafx.application.Application;
import javafx.stage.Stage;

import java.util.Optional;

public class Main extends Application {

    private MenuController menuController;

    @Override
    public void start(Stage stage) {
        stage.setTitle("Monopoly Digital");
        stage.setMinWidth(800);
        stage.setMinHeight(600);
        menuController = new MenuController(stage);
        menuController.mostrar();
        stage.show();
    }

    public Optional<Partida> getPartidaCriada() {
        if (menuController == null) {
            return Optional.empty();
        }
        return menuController.getPartidaCriada();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
