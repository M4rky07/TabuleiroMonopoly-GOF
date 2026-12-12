package br.edu.ifpb.monopoly.presentation.view;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;

public class MenuView extends VBox {

    private final Button iniciarPartidaButton = new Button("Iniciar partida");
    private final Button sairButton = new Button("Sair");

    public MenuView() {
        setAlignment(Pos.CENTER);
        setSpacing(20);
        setPadding(new Insets(48));
        setStyle("-fx-background-color: linear-gradient(to bottom right, #102a43, #243b53);");

        Label titulo = new Label("Monopoly Digital");
        titulo.setStyle("-fx-font-size: 38px; -fx-font-weight: bold; -fx-text-fill: white;");

        Label subtitulo = new Label("Uma nova partida começa aqui");
        subtitulo.setStyle("-fx-font-size: 16px; -fx-text-fill: #d9e2ec;");

        estilizarBotao(iniciarPartidaButton, true);
        estilizarBotao(sairButton, false);
        iniciarPartidaButton.setMaxWidth(260);
        sairButton.setMaxWidth(260);

        getChildren().addAll(titulo, subtitulo, iniciarPartidaButton, sairButton);
    }

    private void estilizarBotao(Button botao, boolean principal) {
        botao.setStyle(principal
            ? "-fx-background-color: #2f855a; -fx-text-fill: white; -fx-font-size: 17px; -fx-font-weight: bold; -fx-background-radius: 8px; -fx-padding: 12px 24px;"
            : "-fx-background-color: #486581; -fx-text-fill: white; -fx-font-size: 16px; -fx-background-radius: 8px; -fx-padding: 10px 24px;");
    }

    public Button getIniciarPartidaButton() {
        return iniciarPartidaButton;
    }

    public Button getSairButton() {
        return sairButton;
    }
}
