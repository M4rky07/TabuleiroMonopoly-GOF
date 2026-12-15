package br.edu.ifpb.monopoly.presentation;

import java.util.List;

/** Snapshot imutável dos dados necessários para desenhar a tela da partida. */
public record TabuleiroApresentacao(
    /** Casas na ordem em que aparecem no tabuleiro; a lista não pode ser nula. */
    List<Casa> casas,
    /** Jogadores na ordem usada para cartões, marcadores e cores; não pode ser nula. */
    List<Jogador> jogadores,
    /** Nome do estado da partida; obrigatório. */
    String estado,
    /** Índice do jogador atual em {@code jogadores}; {@code -1} significa que não há atual. */
    int indiceJogadorAtual,
    /** Resultado dos dados, ou {@code null} antes de haver lançamento. */
    ResultadoDados resultadoDados,
    /** Mensagem sobre a casa alcançada pelos dados; obrigatória. */
    String mensagemCasaDados,
    /** Mensagem sobre a posição final; obrigatória. */
    String mensagemPosicaoFinal,
    /** Próxima ação ou mensagem de status; obrigatória. */
    String mensagemProximaAcao,
    /** Indica se o botão de lançamento deve estar habilitado. */
    boolean podeLancarDados
) {

    public TabuleiroApresentacao {
        if (casas == null) {
            throw new IllegalArgumentException("A lista de casas não pode ser nula.");
        }
        if (jogadores == null) {
            throw new IllegalArgumentException("A lista de jogadores não pode ser nula.");
        }
        casas = List.copyOf(casas);
        jogadores = List.copyOf(jogadores);
        if (indiceJogadorAtual < -1 || indiceJogadorAtual >= jogadores.size()) {
            throw new IllegalArgumentException(
                "O índice do jogador atual deve ser -1 ou um índice válido da lista de jogadores."
            );
        }
        if (estado == null || mensagemCasaDados == null
            || mensagemPosicaoFinal == null || mensagemProximaAcao == null) {
            throw new IllegalArgumentException("Os textos da apresentação são obrigatórios.");
        }
    }

    public record Casa(
        /** Categoria visual da casa; obrigatória. */
        TipoCasa tipo,
        /** Nome da casa; obrigatório. */
        String nome,
        /** Valor do imposto, ou {@code null} se não se aplicar. */
        Long valorImposto,
        /** Preço da propriedade, ou {@code null} se a casa não for propriedade. */
        Long preco,
        /** Nome do proprietário; {@code null} indica que a propriedade está disponível. */
        String dono,
        /** Aluguel base, ou {@code null} se não se aplicar. */
        Long aluguelBase,
        /** Melhorias existentes; {@code null} é tratado como lista vazia. */
        List<String> melhorias
    ) {
        public Casa {
            if (tipo == null || nome == null) {
                throw new IllegalArgumentException("Tipo e nome da casa são obrigatórios.");
            }
            melhorias = melhorias == null ? List.of() : List.copyOf(melhorias);
        }
    }

    public enum TipoCasa {
        TERRENO,
        ESTABELECIMENTO,
        EMPRESA,
        INICIO,
        IMPOSTO,
        PRISAO,
        SORTE_REVES,
        VISITA_PRISAO,
        DESCANSO,
        OUTRA
    }

    public record Jogador(
        String nome,
        String personagem,
        long saldo,
        String situacao,
        int posicao
    ) {
        public Jogador {
            if (nome == null || personagem == null || situacao == null) {
                throw new IllegalArgumentException("Os dados textuais do jogador são obrigatórios.");
            }
        }
    }

    public record ResultadoDados(int primeiroDado, int segundoDado, int total) {
    }
}
