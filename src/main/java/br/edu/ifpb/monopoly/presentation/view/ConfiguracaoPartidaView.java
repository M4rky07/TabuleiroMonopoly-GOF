package br.edu.ifpb.monopoly.presentation.view;

import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;

import java.util.List;

public class ConfiguracaoPartidaView extends VBox {

    public static final List<String> PERSONAGENS = List.of(
        "Cartola", "Carro", "Cachorro", "Navio", "Dedal", "Carrinho"
    );

    private final TextField nomeJogador1 = new TextField();
    private final TextField nomeJogador2 = new TextField();
    private final ComboBox<String> personagemJogador1 = new ComboBox<>(
        FXCollections.observableArrayList(PERSONAGENS)
    );
    private final ComboBox<String> personagemJogador2 = new ComboBox<>(
        FXCollections.observableArrayList(PERSONAGENS)
    );
    private final Label mensagem = new Label(" ");
    private final Button iniciarButton = new Button("Iniciar partida");
    private final Button voltarButton = new Button("Voltar");

    public ConfiguracaoPartidaView() {
        setAlignment(Pos.CENTER);
        setSpacing(24);
        setPadding(new Insets(36));
        setStyle("-fx-background-color: #f0f4f8;");

        Label titulo = new Label("Configurar jogadores");
        titulo.setStyle("-fx-font-size: 30px; -fx-font-weight: bold; -fx-text-fill: #102a43;");

        Label instrucao = new Label("Escolha um nome e um personagem para cada jogador.");
        instrucao.setStyle("-fx-font-size: 15px; -fx-text-fill: #486581;");

        HBox paineis = new HBox(22,
            criarPainel("JOGADOR 1", nomeJogador1, personagemJogador1, "Digite o nome do jogador 1"),
            criarPainel("JOGADOR 2", nomeJogador2, personagemJogador2, "Digite o nome do jogador 2")
        );
        paineis.setAlignment(Pos.CENTER);

        mensagem.setWrapText(true);
        mensagem.setStyle("-fx-text-fill: #b42318; -fx-font-size: 14px; -fx-font-weight: bold;");
        mensagem.setMinHeight(24);

        estilizarBotao(iniciarButton, true);
        estilizarBotao(voltarButton, false);
        HBox botoes = new HBox(14, voltarButton, iniciarButton);
        botoes.setAlignment(Pos.CENTER);

        getChildren().addAll(titulo, instrucao, paineis, mensagem, botoes);
        configurarDisponibilidadePersonagens();
    }

    private VBox criarPainel(
        String identificacao,
        TextField campoNome,
        ComboBox<String> seletor,
        String dicaNome
    ) {
        VBox painel = new VBox(12);
        painel.setPadding(new Insets(24));
        painel.setPrefWidth(340);
        painel.setMaxWidth(340);
        painel.setStyle("-fx-background-color: white; -fx-background-radius: 12px; -fx-border-color: #d9e2ec; -fx-border-radius: 12px;");

        Label jogador = new Label(identificacao);
        jogador.setStyle("-fx-font-size: 14px; -fx-font-weight: bold; -fx-text-fill: #2f855a;");
        Label nomeLabel = new Label("Nome");
        Label personagemLabel = new Label("Personagem");

        campoNome.setPromptText(dicaNome);
        campoNome.setMaxWidth(Double.MAX_VALUE);
        seletor.setPromptText("Selecione um personagem");
        seletor.setMaxWidth(Double.MAX_VALUE);
        VBox.setVgrow(campoNome, Priority.NEVER);

        painel.getChildren().addAll(jogador, nomeLabel, campoNome, personagemLabel, seletor);
        return painel;
    }

    private void configurarDisponibilidadePersonagens() {
        personagemJogador1.valueProperty().addListener((obs, anterior, atual) ->
            atualizarOpcoes(personagemJogador2, atual)
        );
        personagemJogador2.valueProperty().addListener((obs, anterior, atual) ->
            atualizarOpcoes(personagemJogador1, atual)
        );
    }

    private void atualizarOpcoes(ComboBox<String> seletor, String personagemIndisponivel) {
        String selecionado = seletor.getValue();
        List<String> opcoes = PERSONAGENS.stream()
            .filter(personagem -> !personagem.equals(personagemIndisponivel)
                || personagem.equals(selecionado))
            .toList();
        seletor.setItems(FXCollections.observableArrayList(opcoes));
        seletor.setValue(selecionado);
    }

    private void estilizarBotao(Button botao, boolean principal) {
        botao.setStyle(principal
            ? "-fx-background-color: #2f855a; -fx-text-fill: white; -fx-font-size: 15px; -fx-font-weight: bold; -fx-background-radius: 7px; -fx-padding: 10px 20px;"
            : "-fx-background-color: #d9e2ec; -fx-text-fill: #102a43; -fx-font-size: 15px; -fx-background-radius: 7px; -fx-padding: 10px 20px;");
    }

    public String getNomeJogador1() { return nomeJogador1.getText(); }
    public String getNomeJogador2() { return nomeJogador2.getText(); }
    public String getPersonagemJogador1() { return personagemJogador1.getValue(); }
    public String getPersonagemJogador2() { return personagemJogador2.getValue(); }
    public Label getMensagem() { return mensagem; }
    public Button getIniciarButton() { return iniciarButton; }
    public Button getVoltarButton() { return voltarButton; }
}
