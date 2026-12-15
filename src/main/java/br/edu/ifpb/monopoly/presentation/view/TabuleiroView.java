
package br.edu.ifpb.monopoly.presentation.view;

import br.edu.ifpb.monopoly.presentation.TabuleiroApresentacao;
import br.edu.ifpb.monopoly.presentation.TabuleiroApresentacao.Casa;
import br.edu.ifpb.monopoly.presentation.TabuleiroApresentacao.Jogador;
import br.edu.ifpb.monopoly.presentation.TabuleiroApresentacao.TipoCasa;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.geometry.VPos;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.Tooltip;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.ColumnConstraints;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.RowConstraints;
import javafx.scene.layout.VBox;

import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class TabuleiroView extends BorderPane {

    private static final int QUANTIDADE_CASAS = 24;
    private static final int TAMANHO_GRADE = 7;

    private static final List<String> CORES_JOGADORES = List.of(
        "#176b5b", "#a65324", "#365a9c", "#8a4778"
    );

    private final NumberFormat formatoMoeda =
        NumberFormat.getCurrencyInstance(Locale.forLanguageTag("pt-BR"));

    private TabuleiroApresentacao dadosApresentacao;

    private Runnable acaoLancarDados = () -> { };
    private Runnable acaoAceitarCompra = () -> { };
    private Runnable acaoRecusarCompra = () -> { };
    private Runnable acaoResolverDivida = () -> { };
    private Runnable acaoVenderMelhorias = () -> { };
    private Runnable acaoDeclararFalencia = () -> { };

    private boolean aceitarCompraConfigurado;
    private boolean recusarCompraConfigurado;
    private boolean resolverDividaConfigurado;
    private boolean venderMelhoriasConfigurado;
    private boolean declararFalenciaConfigurado;

    private String nomeJogadorDecidindo;
    private String nomePropriedadePendente;
    private Long precoPropriedadePendente;

    private String nomeDevedor;
    private String nomeCredor;
    private Long valorOriginalDivida;
    private Long valorRestanteDivida;
    private String motivoDivida;

    private String mensagemCasaDados = "Casa alcançada pelos dados: —";
    private String mensagemPosicaoFinal = "Posição final após os efeitos: —";
    private String mensagemProximaAcao = "Lance os dados para iniciar sua jogada.";

    public TabuleiroView(TabuleiroApresentacao dados) {
        if (dados == null) {
            throw new IllegalArgumentException(
                "Os dados de apresentação são obrigatórios."
            );
        }

        this.dadosApresentacao = dados;

        mensagemCasaDados = dados.mensagemCasaDados();
        mensagemPosicaoFinal = dados.mensagemPosicaoFinal();
        mensagemProximaAcao = dados.mensagemProximaAcao();

        setPadding(new Insets(8));
        setStyle("-fx-background-color: #e8eef2;");
        setTop(criarCabecalho());
        setCenter(criarGrade());
    }

    public void configurarAcaoLancarDados(Runnable acao) {
        acaoLancarDados = validarAcao(acao);
        atualizar();
    }

    public void configurarAcaoAceitarCompra(Runnable acao) {
        acaoAceitarCompra = validarAcao(acao);
        aceitarCompraConfigurado = true;
        atualizar();
    }

    public void configurarAcaoRecusarCompra(Runnable acao) {
        acaoRecusarCompra = validarAcao(acao);
        recusarCompraConfigurado = true;
        atualizar();
    }

    public void configurarAcaoResolverDivida(Runnable acao) {
        acaoResolverDivida = validarAcao(acao);
        resolverDividaConfigurado = true;
        atualizar();
    }

    public void configurarAcaoVenderMelhorias(Runnable acao) {
        acaoVenderMelhorias = validarAcao(acao);
        venderMelhoriasConfigurado = true;
        atualizar();
    }

    public void configurarAcaoDeclararFalencia(Runnable acao) {
        acaoDeclararFalencia = validarAcao(acao);
        declararFalenciaConfigurado = true;
        atualizar();
    }

    private Runnable validarAcao(Runnable acao) {
        if (acao == null) {
            throw new IllegalArgumentException("A ação é obrigatória.");
        }
        return acao;
    }

    public void apresentarDecisaoCompra(
        String nomeJogador,
        String nomePropriedade,
        long preco
    ) {
        nomeJogadorDecidindo = nomeJogador;
        nomePropriedadePendente = nomePropriedade;
        precoPropriedadePendente = preco;
        atualizar();
    }

    public void apresentarDivida(
        String nomeDevedor,
        String nomeCredor,
        long valorOriginal,
        long valorRestante,
        String motivo
    ) {
        this.nomeDevedor = nomeDevedor;
        this.nomeCredor = nomeCredor;
        valorOriginalDivida = valorOriginal;
        valorRestanteDivida = valorRestante;
        motivoDivida = motivo;
        atualizar();
    }

    public void limparDecisaoCompra() {
        nomeJogadorDecidindo = null;
        nomePropriedadePendente = null;
        precoPropriedadePendente = null;
        atualizar();
    }

    public void limparDivida() {
        nomeDevedor = null;
        nomeCredor = null;
        valorOriginalDivida = null;
        valorRestanteDivida = null;
        motivoDivida = null;
        atualizar();
    }

    public void apresentarEstado(TabuleiroApresentacao dados) {
        if (dados == null) {
            throw new IllegalArgumentException(
                "Os dados de apresentação são obrigatórios."
            );
        }

        dadosApresentacao = dados;
        mensagemCasaDados = dados.mensagemCasaDados();
        mensagemPosicaoFinal = dados.mensagemPosicaoFinal();
        mensagemProximaAcao = dados.mensagemProximaAcao();

        atualizar();
    }

    public void apresentarMensagem(String mensagem) {
        mensagemProximaAcao = mensagem;
        atualizar();
    }

    public void atualizar() {
        setCenter(criarGrade());
    }

    private Node criarCabecalho() {
        Label titulo = new Label("Monopoly Digital");

        titulo.setStyle(
            "-fx-font-size: 25px;"
                + " -fx-font-weight: bold;"
                + " -fx-text-fill: #17324d;"
        );

        BorderPane.setMargin(titulo, new Insets(0, 0, 10, 4));

        return titulo;
    }

    private GridPane criarGrade() {
        List<Casa> casas = dadosApresentacao.casas();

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
        grade.setStyle(
            "-fx-background-color: #315b45;"
                + " -fx-background-radius: 8px;"
        );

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

        ScrollPane painelCentral = criarPainelCentral();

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

        Label posicao = new Label(
            "CASA " + indice + " · " + tipoDaCasa(casa.tipo())
        );

        posicao.setWrapText(true);
        posicao.setMaxWidth(Double.MAX_VALUE);
        posicao.setAlignment(Pos.CENTER);
        posicao.setStyle(
            "-fx-font-size: 8px;"
                + " -fx-font-weight: bold;"
                + " -fx-text-fill: #52606d;"
        );

        Label nome = new Label(casa.nome());

        nome.setWrapText(true);
        nome.setMaxWidth(Double.MAX_VALUE);
        nome.setAlignment(Pos.CENTER);
        nome.setStyle(
            "-fx-font-size: 11px;"
                + " -fx-font-weight: bold;"
                + " -fx-text-fill: #102a43;"
        );

        celula.getChildren().addAll(posicao, nome);

        adicionarDetalhes(celula, casa);
        adicionarJogadores(celula, indice);

        return celula;
    }

    private String estiloDaCasa(Casa casa) {
        String cor = switch (casa.tipo()) {
            case TERRENO -> "#fff8e7";
            case ESTABELECIMENTO -> "#e8f5f2";
            case EMPRESA -> "#fff0db";
            case INICIO -> "#e5f6eb";
            case IMPOSTO -> "#fde8e7";
            case PRISAO -> "#eee8fb";
            case SORTE_REVES -> "#e8f1fb";
            case VISITA_PRISAO -> "#f1edf8";
            case DESCANSO -> "#f5f7fa";
            case OUTRA -> "#edf2f7";
        };

        return "-fx-background-color: " + cor
            + "; -fx-background-radius: 5px; -fx-border-color: #cbd5df;"
            + " -fx-border-radius: 5px;";
    }

    private String tipoDaCasa(TipoCasa tipo) {
        return switch (tipo) {
            case TERRENO -> "Terreno";
            case ESTABELECIMENTO -> "Estabelecimento";
            case EMPRESA -> "Empresa";
            case INICIO -> "Início";
            case IMPOSTO -> "Imposto";
            case PRISAO -> "Prisão";
            case VISITA_PRISAO -> "Visita à prisão";
            case SORTE_REVES -> "Sorte ou Revés";
            case DESCANSO -> "Descanso";
            case OUTRA -> "Casa";
        };
    }

    private void adicionarDetalhes(VBox celula, Casa casa) {
        List<String> detalhes = new ArrayList<>();
        List<String> detalhesComplementares = new ArrayList<>();

        if (casa.valorImposto() != null) {
            detalhes.add(
                "Imposto: " + moedaCompacta(casa.valorImposto())
            );
        }

        if (casa.preco() != null) {
            detalhes.add(
                "Preço: " + moedaCompacta(casa.preco())
            );

            String dono = casa.dono() == null
                ? "Disponível"
                : casa.dono();

            detalhes.add("Dono: " + dono);
        }

        if (casa.aluguelBase() != null) {
            detalhesComplementares.add(
                "Aluguel base: " + moedaCompacta(casa.aluguelBase())
            );
        }

        if (!casa.melhorias().isEmpty()) {
            detalhesComplementares.add(
                "Melhorias: " + String.join(", ", casa.melhorias())
            );
        }

        if (!detalhes.isEmpty()) {
            Label informacao = new Label(
                String.join("\n", detalhes)
            );

            informacao.setWrapText(true);
            informacao.setMaxWidth(Double.MAX_VALUE);
            informacao.setMinSize(0, 0);
            informacao.setAlignment(Pos.CENTER);
            informacao.setStyle(
                "-fx-font-size: 9px;"
                    + " -fx-text-fill: #334e68;"
            );

            if (!detalhesComplementares.isEmpty()) {
                informacao.setTooltip(
                    new Tooltip(String.join("\n", detalhesComplementares))
                );
            }

            celula.getChildren().add(informacao);
        }
    }

    private void adicionarJogadores(VBox celula, int indiceCasa) {
        List<Jogador> jogadores = dadosApresentacao.jogadores();

        FlowPane marcadores = new FlowPane();

        marcadores.setAlignment(Pos.CENTER);
        marcadores.setHgap(3);
        marcadores.setVgap(2);
        marcadores.setRowValignment(VPos.CENTER);

        for (int indiceJogador = 0;
             indiceJogador < jogadores.size();
             indiceJogador++) {

            Jogador jogador = jogadores.get(indiceJogador);

            if (jogador.posicao() != indiceCasa) {
                continue;
            }

            Label identificacao = new Label(
                Integer.toString(indiceJogador + 1)
            );

            identificacao.setAlignment(Pos.CENTER);
            identificacao.setMinSize(15, 15);
            identificacao.setPrefSize(15, 15);
            identificacao.setMaxSize(15, 15);

            identificacao.setTooltip(
                new Tooltip(
                    jogador.nome() + " · " + jogador.personagem()
                )
            );

            identificacao.setStyle(
                "-fx-background-color: " + corDoJogador(indiceJogador)
                    + "; -fx-background-radius: 8px;"
                    + " -fx-font-size: 8px;"
                    + " -fx-font-weight: bold;"
                    + " -fx-text-fill: white;"
            );

            marcadores.getChildren().add(identificacao);
        }

        if (!marcadores.getChildren().isEmpty()) {
            marcadores.setMinSize(0, 0);
            celula.getChildren().add(marcadores);
        }
    }

    private ScrollPane criarPainelCentral() {
        VBox painel = new VBox(4);

        painel.setAlignment(Pos.CENTER);
        painel.setPadding(new Insets(8));
        painel.setMinSize(0, 0);
        painel.setMaxSize(Double.MAX_VALUE, Double.MAX_VALUE);
        painel.setStyle(
            "-fx-background-color: #f7fafc;"
                + " -fx-background-radius: 12px;"
                + " -fx-border-color: #c3d0da;"
                + " -fx-border-radius: 12px;"
        );

        Label titulo = new Label("Resumo da Partida");

        titulo.setStyle(
            "-fx-font-size: 20px;"
                + " -fx-font-weight: bold;"
                + " -fx-text-fill: #17324d;"
        );

        HBox destaqueTurno = criarDestaqueJogadorAtual();

        Label estado = new Label(
            "Estado: " + dadosApresentacao.estado().replace('_', ' ')
        );

        estado.setStyle(
            "-fx-font-size: 10px;"
                + " -fx-text-fill: #486581;"
        );

        Label dados = new Label(textoResultadoDados());

        dados.setWrapText(true);
        dados.setAlignment(Pos.CENTER);
        dados.setStyle(
            "-fx-font-size: 12px;"
                + " -fx-font-weight: bold;"
                + " -fx-text-fill: #17324d;"
        );

        Label casaDados = new Label(mensagemCasaDados);

        casaDados.setWrapText(true);
        casaDados.setAlignment(Pos.CENTER);
        casaDados.setStyle(
            "-fx-font-size: 10px;"
                + " -fx-text-fill: #334e68;"
        );

        Label posicaoFinal = new Label(mensagemPosicaoFinal);

        posicaoFinal.setWrapText(true);
        posicaoFinal.setAlignment(Pos.CENTER);
        posicaoFinal.setStyle(
            "-fx-font-size: 10px;"
                + " -fx-font-weight: bold;"
                + " -fx-text-fill: #334e68;"
        );

        Label proximaAcao = new Label(mensagemProximaAcao);

        proximaAcao.setWrapText(true);
        proximaAcao.setAlignment(Pos.CENTER);
        proximaAcao.setStyle(
            "-fx-font-size: 10px;"
                + " -fx-font-weight: bold;"
                + " -fx-text-fill: #2f855a;"
        );

        Button lancarDados = new Button("Lançar dados");

        lancarDados.setOnAction(event -> acaoLancarDados.run());
        lancarDados.setDisable(!podeLancarDados());
        lancarDados.setStyle(
            "-fx-background-color: #2f855a;"
                + " -fx-text-fill: white;"
                + " -fx-font-weight: bold;"
                + " -fx-background-radius: 6px;"
                + " -fx-padding: 5px 14px;"
        );

        VBox participantes = new VBox(4);

        participantes.setFillWidth(true);
        participantes.setMinSize(0, 0);

        List<Jogador> jogadores = dadosApresentacao.jogadores();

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
            lancarDados
        );

        if (nomeJogadorDecidindo != null) {
            painel.getChildren().add(criarPainelDecisaoCompra());
        }

        if (nomeDevedor != null) {
            painel.getChildren().add(criarPainelDivida());
        }

        painel.getChildren().add(participantes);

        ScrollPane rolagem = new ScrollPane(painel);

        rolagem.setFitToWidth(true);
        rolagem.setFitToHeight(false);
        rolagem.setMinSize(0, 0);
        rolagem.setMaxSize(Double.MAX_VALUE, Double.MAX_VALUE);
        rolagem.setStyle(
            "-fx-background: #f7fafc;"
                + " -fx-background-color: transparent;"
                + " -fx-background-radius: 12px;"
                + " -fx-border-color: transparent;"
        );

        return rolagem;
    }

    private VBox criarPainelDecisaoCompra() {
        VBox painel = criarPainelPendente("Compra pendente");

        painel.getChildren().add(
            new Label("Jogador: " + nomeJogadorDecidindo)
        );

        painel.getChildren().add(
            new Label("Propriedade: " + nomePropriedadePendente)
        );

        painel.getChildren().add(
            new Label("Preço: " + moeda(precoPropriedadePendente))
        );

        Button aceitar = new Button("Aceitar compra");

        aceitar.setDisable(!aceitarCompraConfigurado);
        aceitar.setOnAction(event -> acaoAceitarCompra.run());

        Button recusar = new Button("Recusar compra");

        recusar.setDisable(!recusarCompraConfigurado);
        recusar.setOnAction(event -> acaoRecusarCompra.run());

        HBox botoes = new HBox(5, aceitar, recusar);

        botoes.setAlignment(Pos.CENTER);

        painel.getChildren().add(botoes);

        return painel;
    }

    private VBox criarPainelDivida() {
        VBox painel = criarPainelPendente("Dívida pendente");

        painel.getChildren().add(
            new Label("Devedor: " + nomeDevedor)
        );

        if (nomeCredor != null) {
            painel.getChildren().add(
                new Label("Credor: " + nomeCredor)
            );
        }

        painel.getChildren().add(
            new Label("Motivo: " + motivoDivida)
        );

        painel.getChildren().add(
            new Label("Valor original: " + moeda(valorOriginalDivida))
        );

        painel.getChildren().add(
            new Label("Valor restante: " + moeda(valorRestanteDivida))
        );

        Button pagar = new Button("Pagar dívida");

        pagar.setDisable(!resolverDividaConfigurado);
        pagar.setOnAction(event -> acaoResolverDivida.run());

        Button vender = new Button("Vender melhorias");

        vender.setDisable(!venderMelhoriasConfigurado);
        vender.setOnAction(event -> acaoVenderMelhorias.run());

        Button falir = new Button("Declarar falência");

        falir.setDisable(!declararFalenciaConfigurado);
        falir.setOnAction(event -> acaoDeclararFalencia.run());

        FlowPane botoes = new FlowPane(
            5, 5, pagar, vender, falir
        );

        botoes.setAlignment(Pos.CENTER);

        painel.getChildren().add(botoes);

        return painel;
    }

    private VBox criarPainelPendente(String titulo) {
        VBox painel = new VBox(3);

        painel.setAlignment(Pos.CENTER);
        painel.setPadding(new Insets(6));
        painel.setMaxWidth(Double.MAX_VALUE);
        painel.setStyle(
            "-fx-background-color: #fff8e7;"
                + " -fx-background-radius: 8px;"
                + " -fx-border-color: #d5c89f;"
                + " -fx-border-radius: 8px;"
        );

        Label rotulo = new Label(titulo);

        rotulo.setStyle(
            "-fx-font-size: 12px;"
                + " -fx-font-weight: bold;"
                + " -fx-text-fill: #17324d;"
        );

        painel.getChildren().add(rotulo);

        return painel;
    }

    private String textoResultadoDados() {
        TabuleiroApresentacao.ResultadoDados resultadoDados =
            dadosApresentacao.resultadoDados();

        if (resultadoDados == null) {
            return "Dado 1: —   Dado 2: —   Soma: —";
        }

        return "Dado 1: " + resultadoDados.primeiroDado()
            + "   Dado 2: " + resultadoDados.segundoDado()
            + "   Soma: " + resultadoDados.total();
    }

    private boolean podeLancarDados() {
        return dadosApresentacao.podeLancarDados();
    }

    private HBox criarDestaqueJogadorAtual() {
        int indiceAtual = dadosApresentacao.indiceJogadorAtual();

        Jogador atual = indiceAtual >= 0
            && indiceAtual < dadosApresentacao.jogadores().size()
                ? dadosApresentacao.jogadores().get(indiceAtual)
                : null;

        Label marcador = new Label("●");

        marcador.setStyle(
            "-fx-font-size: 24px;"
                + " -fx-text-fill: "
                + (atual == null
                    ? "#78909c"
                    : corDoJogador(indiceAtual))
                + ";"
        );

        Label legenda = new Label("JOGADOR ATUAL");

        legenda.setStyle(
            "-fx-font-size: 9px;"
                + " -fx-font-weight: bold;"
                + " -fx-text-fill: #627d98;"
        );

        Label nome = new Label(
            atual == null ? "Não definido" : atual.nome()
        );

        nome.setWrapText(true);
        nome.setStyle(
            "-fx-font-size: 16px;"
                + " -fx-font-weight: bold;"
                + " -fx-text-fill: #17324d;"
        );

        VBox textos = new VBox(2, legenda, nome);

        HBox destaque = new HBox(8, marcador, textos);

        destaque.setAlignment(Pos.CENTER);
        destaque.setPadding(new Insets(6, 12, 6, 12));
        destaque.setStyle(
            "-fx-background-color: white;"
                + " -fx-background-radius: 8px;"
                + " -fx-border-color: #d5e0e7;"
                + " -fx-border-radius: 8px;"
        );

        return destaque;
    }

    private HBox criarCartaoJogador(Jogador jogador, int indice) {
        Label marcador = new Label("●");

        marcador.setStyle(
            "-fx-font-size: 20px;"
                + " -fx-text-fill: " + corDoJogador(indice) + ";"
        );

        Label nome = new Label(jogador.nome());

        nome.setWrapText(true);
        nome.setStyle(
            "-fx-font-size: 15px;"
                + " -fx-font-weight: bold;"
                + " -fx-text-fill: #17324d;"
        );

        Label detalhes = new Label(
            "Personagem: " + jogador.personagem()
                + "   •   Saldo: " + moeda(jogador.saldo())
                + "\nSituação: " + jogador.situacao()
                + "   •   Posição: casa " + jogador.posicao()
        );

        detalhes.setWrapText(true);
        detalhes.setMaxWidth(Double.MAX_VALUE);
        detalhes.setStyle(
            "-fx-font-size: 10px;"
                + " -fx-text-fill: #334e68;"
        );

        VBox informacoes = new VBox(2, nome, detalhes);

        informacoes.setMinSize(0, 0);

        HBox cartao = new HBox(8, marcador, informacoes);

        HBox.setHgrow(informacoes, Priority.ALWAYS);

        cartao.setAlignment(Pos.CENTER_LEFT);
        cartao.setPadding(new Insets(5, 9, 5, 9));
        cartao.setMinSize(0, 0);
        cartao.setMaxWidth(Double.MAX_VALUE);
        cartao.setStyle(
            "-fx-background-color: white;"
                + " -fx-background-radius: 8px;"
                + " -fx-border-color: #d5e0e7;"
                + " -fx-border-radius: 8px;"
                + " -fx-border-width: 0 0 0 3px;"
        );

        return cartao;
    }

    private String corDoJogador(int indice) {
        return CORES_JOGADORES.get(
            Math.floorMod(indice, CORES_JOGADORES.size())
        );
    }

    private String moeda(long valor) {
        return formatoMoeda.format(valor);
    }

    private String moedaCompacta(long valor) {
        return moeda(valor).replace(",00", "");
    }
}
