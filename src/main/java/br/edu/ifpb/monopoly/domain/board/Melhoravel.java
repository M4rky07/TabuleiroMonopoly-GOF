package br.edu.ifpb.monopoly.domain.board;

import java.util.List;

/**
 * Define o comportamento das propriedades que podem receber melhorias.
 */
public interface Melhoravel {

    void adicionarMelhoria(Melhoria melhoria);

    void removerMelhoria(Melhoria melhoria);

    List<Melhoria> getMelhorias();

    long calcularAcrescimoAluguel();
}