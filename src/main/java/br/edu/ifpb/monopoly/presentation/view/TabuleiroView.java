package br.edu.ifpb.monopoly.presentation.view;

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
import br.edu.ifpb.monopoly.domain.model.Jogador;
import br.edu.ifpb.monopoly.domain.model.ResultadoDados;
import br.edu.ifpb.monopoly.domain.model.EstadoPartida;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.Tooltip;
import javafx.scene.layout.HBox;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.ColumnConstraints;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.Priority;
import javafx.scene.layout.RowConstraints;
import javafx.scene.layout.VBox;

import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Optional;

public class TabuleiroView extends BorderPane {

    private static final int QUANTIDADE_CASAS = 24;
    private static final int TAMANHO_GRADE = 7;
    private static final List<String> CORES_JOGADORES = List.of(
        "#176b5b", "#a65324", "#365a9c", "#8a4778"
    );
    private final NumberFormat formatoMoeda =
        NumberFormat.getCurrencyInstance(Locale.forLanguageTag("pt-BR"));

    private final Partida partida;
    private Runnable acaoLancarDados = () -> { };
    private ResultadoDados resultadoDados;
    private String mensagemCasaDados = "Casa alcançada pelos dados: —";
    private String mensagemPosicaoFinal = "Posição final após os efeitos: —";
    private String mensagemProximaAcao = "Lance os dados para iniciar sua jogada.";

    public TabuleiroView(Partida partida) {
        if (partida == null) {
            throw new IllegalArgumentException("A partida é obrigatória.");
        }
        this.partida = partida;

        setPadding(new Insets(8));
        setStyle("-fx-background-color: #e8eef2;");
        setTop(criarCabecalho());

        setCenter(criarGrade());
    }

    public void configurarAcaoLancarDados(Runnable acao) {
        if (acao == null) {
            throw new IllegalArgumentException("A ação de lançamento é obrigatória.");
        }
        acaoLancarDados = acao;
        atualizar();
    }

    public void apresentarResultado(
        ResultadoDados resultado,
        String casaAlcancadaPelosDados,
        String posicaoFinal,
        String proximaAcao
    ) {
        resultadoDados = resultado;
        mensagemCasaDados = casaAlcancadaPelosDados;
        mensagemPosicaoFinal = posicaoFinal;
        mensagemProximaAcao = proximaAcao;
        atualizar();
    }

    public void apresentarMensagem(String mensagem) {
        mensagemProximaAcao = mensagem;
        atualizar();
    }

    private void atualizar() {
        setCenter(criarGrade());
    }

    private Node criarCabecalho() {
        Label titulo = new Label("Monopoly Digital");
        titulo.setStyle("-fx-font-size: 25px; -fx-font-weight: bold; -fx-text-fill: #17324d;");
        BorderPane.setMargin(titulo, new Insets(0, 0, 10, 4));
        return titulo;
    }

    private GridPane criarGrade() {
        List<Casa> casas = partida.getTabuleiro().getCasas();
        if (casas.size() != QUANTIDADE_CASAS) {
            throw new IllegalStateException(
                "A apresentação do tabuleiro espera 24 casas, mas recebeu "
                    + casas.size() + "."
            );
        }

        GridPane grade = new GridPane();
        grade.setAlignment(Pos.CENTER);
        grade.setHgap(4);
        grade.setVgap(4);
        grade.setPadding(new Insets(4));
        grade.setMinSize(0, 0);
        grade.setMaxSize(Double.MAX_VALUE, Double.MAX_VALUE);
        grade.setStyle("-fx-background-color: #315b45; -fx-background-radius: 8px;");

        for (int i = 0; i < TAMANHO_GRADE; i++) {
            ColumnConstraints coluna = new ColumnConstraints();
            coluna.setPercentWidth(100.0 / TAMANHO_GRADE);
            coluna.setHgrow(Priority.ALWAYS);
            coluna.setFillWidth(true);
            grade.getColumnConstraints().add(coluna);

            RowConstraints linha = new RowConstraints();
            linha.setPercentHeight(100.0 / TAMANHO_GRADE);
            linha.setVgrow(Priority.ALWAYS);
            grade.getRowConstraints().add(linha);
        }

        for (int indice = 0; indice < casas.size(); indice++) {
            int[] coordenada = coordenadaDaCasa(indice);
            grade.add(
                criarCasaView(indice, casas.get(indice)),
                coordenada[1],
                coordenada[0]
            );
        }

        VBox painelCentral = criarPainelCentral();
        GridPane.setRowIndex(painelCentral, 1);
        GridPane.setColumnIndex(painelCentral, 1);
        GridPane.setRowSpan(painelCentral, 5);
        GridPane.setColumnSpan(painelCentral, 5);
        grade.getChildren().add(painelCentral);

        return grade;
    }

    private int[] coordenadaDaCasa(int indice) {
        if (indice <= 6) {
            return new int[] {0, indice};
        }
        if (indice <= 11) {
            return new int[] {indice - 6, 6};
        }
        if (indice == 12) {
            return new int[] {6, 6};
        }
        if (indice <= 17) {
            return new int[] {6, 18 - indice};
        }
        if (indice == 18) {
            return new int[] {6, 0};
        }
        return new int[] {24 - indice, 0};
    }

    private VBox criarCasaView(int indice, Casa casa) {
        VBox celula = new VBox(1);
        celula.setAlignment(Pos.TOP_CENTER);
        celula.setPadding(new Insets(2));
        celula.setMinSize(0, 0);
        celula.setMaxSize(Double.MAX_VALUE, Double.MAX_VALUE);
        celula.setStyle(estiloDaCasa(casa));

        Label posicao = new Label("CASA " + indice + " · " + tipoDaCasa(casa));
        posicao.setWrapText(true);
        posicao.setMaxWidth(Double.MAX_VALUE);
        posicao.setAlignment(Pos.CENTER);
        posicao.setStyle("-fx-font-size: 8px; -fx-font-weight: bold; -fx-text-fill: #52606d;");

        Label nome = new Label(casa.getNome());
        nome.setWrapText(true);
        nome.setMaxWidth(Double.MAX_VALUE);
        nome.setAlignment(Pos.CENTER);
        nome.setStyle("-fx-font-size: 11px; -fx-font-weight: bold; -fx-text-fill: #102a43;");

        celula.getChildren().addAll(posicao, nome);
        adicionarDetalhes(celula, casa);
        adicionarJogadores(celula, indice);
        return celula;
    }

    private String estiloDaCasa(Casa casa) {
        String cor = casa instanceof Terreno ? "#fff8e7"
            : casa instanceof EstabelecimentoComercial ? "#e8f5f2"
            : casa instanceof Empresa ? "#fff0db"
            : casa instanceof CasaInicio ? "#e5f6eb"
            : casa instanceof CasaImposto ? "#fde8e7"
            : casa instanceof CasaPrisao ? "#eee8fb"
            : casa instanceof CasaSorteReves ? "#e8f1fb"
            : casa instanceof CasaVisitaPrisao ? "#f1edf8"
            : casa instanceof CasaDescanso ? "#f5f7fa"
            : "#edf2f7";
        return "-fx-background-color: " + cor
            + "; -fx-background-radius: 5px; -fx-border-color: #cbd5df;"
            + " -fx-border-radius: 5px;";
    }

    private String tipoDaCasa(Casa casa) {
        if (casa instanceof Terreno) return "Terreno";
        if (casa instanceof EstabelecimentoComercial) return "Estabelecimento";
        if (casa instanceof Empresa) return "Empresa";
        if (casa instanceof CasaImposto) return "Imposto";
        if (casa instanceof CasaInicio) return "Início";
        if (casa instanceof CasaPrisao) return "Prisão";
        if (casa instanceof CasaVisitaPrisao) return "Visita à prisão";
        if (casa instanceof CasaSorteReves) return "Sorte ou Revés";
        if (casa instanceof CasaDescanso) return "Descanso";
        return "Casa";
    }

    private void adicionarDetalhes(VBox celula, Casa casa) {
        List<String> detalhes = new ArrayList<>();
        List<String> detalhesComplementares = new ArrayList<>();
        if (casa instanceof CasaImposto imposto) {
            detalhes.add("Imposto: " + moedaCompacta(imposto.getValorImposto()));
        }

        if (casa instanceof Propriedade propriedade) {
            detalhes.add("Preço: " + moedaCompacta(propriedade.getPreco()));
            String dono = Optional.ofNullable(propriedade.getDono())
                .map(Jogador::getNome)
                .orElse("Disponível");
            detalhes.add("Dono: " + dono);
        }

        if (casa instanceof Terreno terreno) {
            detalhesComplementares.add("Aluguel base: " + moedaCompacta(terreno.getAluguelBase()));
            List<String> melhorias = terreno.getMelhorias().stream()
                .map(melhoria -> melhoria.nome())
                .toList();
            if (!melhorias.isEmpty()) {
                detalhesComplementares.add("Melhorias: " + String.join(", ", melhorias));
            }
        } else if (casa instanceof EstabelecimentoComercial estabelecimento) {
            detalhesComplementares.add(
                "Aluguel base: " + moedaCompacta(estabelecimento.getAluguelBase())
            );
        }

        if (!detalhes.isEmpty()) {
            Label informacao = new Label(String.join("\n", detalhes));
            informacao.setWrapText(true);
            informacao.setMaxWidth(Double.MAX_VALUE);
            informacao.setMinSize(0, 0);
            informacao.setAlignment(Pos.CENTER);
            informacao.setStyle("-fx-font-size: 9px; -fx-text-fill: #334e68;");
            if (!detalhesComplementares.isEmpty()) {
                informacao.setTooltip(new Tooltip(String.join("\n", detalhesComplementares)));
            }
            celula.getChildren().add(informacao);
        }
    }

    private void adicionarJogadores(VBox celula, int indiceCasa) {
        List<Jogador> jogadores = partida.getJogadores();
        FlowPane marcadores = new FlowPane();
        marcadores.setAlignment(Pos.CENTER);
        marcadores.setHgap(3);
        marcadores.setVgap(2);
        marcadores.setRowValignment(javafx.geometry.VPos.CENTER);

        for (int indiceJogador = 0; indiceJogador < jogadores.size(); indiceJogador++) {
            Jogador jogador = jogadores.get(indiceJogador);
            if (jogador.getPosicao() != indiceCasa) {
                continue;
            }
            Label identificacao = new Label(Integer.toString(indiceJogador + 1));
            identificacao.setAlignment(Pos.CENTER);
            identificacao.setMinSize(15, 15);
            identificacao.setPrefSize(15, 15);
            identificacao.setMaxSize(15, 15);
            identificacao.setTooltip(new Tooltip(
                jogador.getNome() + " · " + jogador.getPersonagem()
            ));
            identificacao.setStyle("-fx-background-color: " + corDoJogador(indiceJogador)
                + "; -fx-background-radius: 8px; -fx-font-size: 8px;"
                + " -fx-font-weight: bold; -fx-text-fill: white;");
            marcadores.getChildren().add(identificacao);
        }

        if (!marcadores.getChildren().isEmpty()) {
            marcadores.setMinSize(0, 0);
            celula.getChildren().add(marcadores);
        }
    }

    private VBox criarPainelCentral() {
        VBox painel = new VBox(4);
        painel.setAlignment(Pos.CENTER);
        painel.setPadding(new Insets(8));
        painel.setMinSize(0, 0);
        painel.setMaxSize(Double.MAX_VALUE, Double.MAX_VALUE);
        painel.setStyle("-fx-background-color: #f7fafc; -fx-background-radius: 12px;"
            + " -fx-border-color: #c3d0da; -fx-border-radius: 12px;");

        Label titulo = new Label("Resumo da Partida");
        titulo.setStyle("-fx-font-size: 20px; -fx-font-weight: bold; -fx-text-fill: #17324d;");

        HBox destaqueTurno = criarDestaqueJogadorAtual();

        Label estado = new Label("Estado: "
            + partida.getEstado().name().replace('_', ' '));
        estado.setStyle("-fx-font-size: 10px; -fx-text-fill: #486581;");

        Label dados = new Label(textoResultadoDados());
        dados.setWrapText(true);
        dados.setAlignment(Pos.CENTER);
        dados.setStyle("-fx-font-size: 12px; -fx-font-weight: bold; -fx-text-fill: #17324d;");

        Label casaDados = new Label(mensagemCasaDados);
        casaDados.setWrapText(true);
        casaDados.setAlignment(Pos.CENTER);
        casaDados.setStyle("-fx-font-size: 10px; -fx-text-fill: #334e68;");

        Label posicaoFinal = new Label(mensagemPosicaoFinal);
        posicaoFinal.setWrapText(true);
        posicaoFinal.setAlignment(Pos.CENTER);
        posicaoFinal.setStyle("-fx-font-size: 10px; -fx-font-weight: bold;"
            + " -fx-text-fill: #334e68;");

        Label proximaAcao = new Label(mensagemProximaAcao);
        proximaAcao.setWrapText(true);
        proximaAcao.setAlignment(Pos.CENTER);
        proximaAcao.setStyle("-fx-font-size: 10px; -fx-font-weight: bold; -fx-text-fill: #2f855a;");

        Button lancarDados = new Button("Lançar dados");
        lancarDados.setOnAction(event -> acaoLancarDados.run());
        lancarDados.setDisable(!podeLancarDados());
        lancarDados.setStyle("-fx-background-color: #2f855a; -fx-text-fill: white;"
            + " -fx-font-weight: bold; -fx-background-radius: 6px; -fx-padding: 5px 14px;");

        VBox participantes = new VBox(4);
        participantes.setFillWidth(true);
        participantes.setMinSize(0, 0);
        List<Jogador> jogadores = partida.getJogadores();
        for (int indice = 0; indice < jogadores.size(); indice++) {
            participantes.getChildren().add(
                criarCartaoJogador(jogadores.get(indice), indice)
            );
        }

        painel.getChildren().addAll(
            titulo,
            destaqueTurno,
            estado,
            dados,
            casaDados,
            posicaoFinal,
            proximaAcao,
            lancarDados,
            participantes
        );
        return painel;
    }

    private String textoResultadoDados() {
        if (resultadoDados == null) {
            return "Dado 1: —   Dado 2: —   Soma: —";
        }
        return "Dado 1: " + resultadoDados.primeiroDado()
            + "   Dado 2: " + resultadoDados.segundoDado()
            + "   Soma: " + resultadoDados.getTotal();
    }

    private boolean podeLancarDados() {
        return partida.getEstado() == EstadoPartida.EM_ANDAMENTO
            && partida.getDecisaoPendente().isEmpty()
            && partida.getDividaPendente().isEmpty();
    }

    private HBox criarDestaqueJogadorAtual() {
        Optional<Jogador> atual = partida.getJogadorAtual();
        Label marcador = new Label("●");
        marcador.setStyle("-fx-font-size: 24px; -fx-text-fill: "
            + atual.map(jogador -> corDoJogador(partida.getJogadores().indexOf(jogador)))
                .orElse("#78909c") + ";");

        Label legenda = new Label("JOGADOR ATUAL");
        legenda.setStyle("-fx-font-size: 9px; -fx-font-weight: bold; -fx-text-fill: #627d98;");
        Label nome = new Label(atual.map(Jogador::getNome).orElse("Não definido"));
        nome.setWrapText(true);
        nome.setStyle("-fx-font-size: 16px; -fx-font-weight: bold; -fx-text-fill: #17324d;");
        VBox textos = new VBox(2, legenda, nome);

        HBox destaque = new HBox(8, marcador, textos);
        destaque.setAlignment(Pos.CENTER);
        destaque.setPadding(new Insets(6, 12, 6, 12));
        destaque.setStyle("-fx-background-color: white; -fx-background-radius: 8px;"
            + " -fx-border-color: #d5e0e7; -fx-border-radius: 8px;");
        return destaque;
    }

    private HBox criarCartaoJogador(Jogador jogador, int indice) {
        Label marcador = new Label("●");
        marcador.setStyle("-fx-font-size: 20px; -fx-text-fill: "
            + corDoJogador(indice) + ";");

        Label nome = new Label(jogador.getNome());
        nome.setWrapText(true);
        nome.setStyle("-fx-font-size: 15px; -fx-font-weight: bold; -fx-text-fill: #17324d;");
        Label detalhes = new Label("Personagem: " + jogador.getPersonagem()
            + "   •   Saldo: " + moeda(jogador.getSaldo())
            + "\nSituação: " + jogador.getSituacao().name()
            + "   •   Posição: casa " + jogador.getPosicao());
        detalhes.setWrapText(true);
        detalhes.setMaxWidth(Double.MAX_VALUE);
        detalhes.setStyle("-fx-font-size: 10px; -fx-text-fill: #334e68;");

        VBox informacoes = new VBox(2, nome, detalhes);
        informacoes.setMinSize(0, 0);
        HBox cartao = new HBox(8, marcador, informacoes);
        HBox.setHgrow(informacoes, Priority.ALWAYS);
        cartao.setAlignment(Pos.CENTER_LEFT);
        cartao.setPadding(new Insets(5, 9, 5, 9));
        cartao.setMinSize(0, 0);
        cartao.setMaxWidth(Double.MAX_VALUE);
        cartao.setStyle("-fx-background-color: white; -fx-background-radius: 8px;"
            + " -fx-border-color: #d5e0e7; -fx-border-radius: 8px;"
            + " -fx-border-width: 0 0 0 3px;");
        return cartao;
    }

    private String corDoJogador(int indice) {
        return CORES_JOGADORES.get(Math.floorMod(indice, CORES_JOGADORES.size()));
    }

    private String moeda(long valor) {
        return formatoMoeda.format(valor);
    }

    private String moedaCompacta(long valor) {
        return moeda(valor).replace(",00", "");
    }
}
