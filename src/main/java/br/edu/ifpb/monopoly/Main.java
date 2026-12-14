package br.edu.ifpb.monopoly;

import br.edu.ifpb.monopoly.application.service.Partida;
import br.edu.ifpb.monopoly.domain.model.Jogador;
import br.edu.ifpb.monopoly.factory.PartidaFactory;
import br.edu.ifpb.monopoly.presentation.controller.TabuleiroController;
import javafx.application.Application;
import javafx.stage.Stage;

public class Main extends Application {

    @Override
    public void start(Stage stage) {
        Jogador jogador1 = new Jogador("Jogador 1", "Carro", 150_000L);
        Jogador jogador2 = new Jogador("Jogador 2", "Chapéu", 150_000L);

        Partida partida = PartidaFactory.criarPartidaPadrao(jogador1, jogador2);
        partida.iniciar();

        TabuleiroController controller = new TabuleiroController(stage, partida);
        controller.mostrar();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
