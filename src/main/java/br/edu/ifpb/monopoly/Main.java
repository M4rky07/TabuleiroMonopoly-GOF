package br.edu.ifpb.monopoly;

import javafx.application.Application;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.stage.Stage;

public class Main extends Application {

    @Override
    public void start(Stage stage) {
        Label mensagem = new Label("Monopoly Digital");

        Scene scene = new Scene(mensagem, 800, 600);

        stage.setTitle("Monopoly Digital");
        stage.setScene(scene);
        stage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
