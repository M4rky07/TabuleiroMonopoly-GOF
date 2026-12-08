package br.edu.ifpb.monopoly.domain.model;

public class Jogador {

    private final String nome;
    private final String personagem;
    private long saldo;
    private int posicao;
    private SituacaoJogador situacao;

    public Jogador(String nome, String personagem, long saldoInicial) {
        if (nome == null || nome.isBlank()) {
            throw new IllegalArgumentException("O nome do jogador é obrigatório.");
        }

        if (personagem == null || personagem.isBlank()) {
            throw new IllegalArgumentException("O personagem é obrigatório.");
        }

        if (saldoInicial < 0) {
            throw new IllegalArgumentException("O saldo inicial não pode ser negativo.");
        }

        this.nome = nome;
        this.personagem = personagem;
        this.saldo = saldoInicial;
        this.posicao = 0;
        this.situacao = SituacaoJogador.ATIVO;
    }

    public String getNome() {
        return nome;
    }

    public String getPersonagem() {
        return personagem;
    }

    public long getSaldo() {
        return saldo;
    }

    public int getPosicao() {
        return posicao;
    }

    public SituacaoJogador getSituacao() {
        return situacao;
    }

    public void atualizarPosicao(int novaPosicao) {
        if (novaPosicao < 0) {
            throw new IllegalArgumentException("A posição não pode ser negativa.");
        }

        this.posicao = novaPosicao;
    }

    public void creditar(long valor) {
        if (valor <= 0) {
            throw new IllegalArgumentException("O valor do crédito deve ser positivo.");
        }

        saldo = Math.addExact(saldo, valor);
    }

    public void debitar(long valor) {
        if (valor <= 0) {
            throw new IllegalArgumentException("O valor do débito deve ser positivo.");
        }

        if (valor > saldo) {
            throw new IllegalStateException("Saldo insuficiente.");
        }

        saldo -= valor;
    }

    public void alterarSituacao(SituacaoJogador situacao) {
        if (situacao == null) {
            throw new IllegalArgumentException("A situação do jogador é obrigatória.");
        }

        this.situacao = situacao;
    }
}