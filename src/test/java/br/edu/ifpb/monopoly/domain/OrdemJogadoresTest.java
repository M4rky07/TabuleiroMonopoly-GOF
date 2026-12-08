
package br.edu.ifpb.monopoly.domain;

import br.edu.ifpb.monopoly.domain.model.Dados;
import br.edu.ifpb.monopoly.domain.model.Jogador;
import br.edu.ifpb.monopoly.domain.model.OrdemJogadores;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Random;

import static org.junit.jupiter.api.Assertions.*;

class OrdemJogadoresTest {


private static class RandomControlado extends Random {
    private final int[] valores;
    private int indice;

    RandomControlado(int... valores) {
        this.valores = valores;
    }

    @Override
    public int nextInt(int limite) {
        return valores[indice++];
    }
}

    @Test
    void deveDefinirOrdemPelaMaiorPontuacao() {
        Dados dados = new Dados(new RandomControlado(
                0, 0, // Ana: 2
                5, 5, // Bruno: 12
                2, 2, // Carlos: 6
                0, 0, // Ana: 2
                1, 1  // Carlos: 4
        ));

    OrdemJogadores ordemJogadores = new OrdemJogadores(dados);

    Jogador ana = new Jogador("Ana", "Carro", 150000);
    Jogador bruno = new Jogador("Bruno", "Chapeu", 150000);
    Jogador carlos = new Jogador("Carlos", "Navio", 150000);

    List<Jogador> ordem = ordemJogadores.definirOrdem(
            List.of(ana, bruno, carlos)
    );

    assertEquals(List.of(bruno, carlos, ana), ordem);
}


    @Test
    void deveRealizarDesempateApenasEntreJogadoresEmpatados() {
        Dados dados = new Dados(new RandomControlado(
                3, 3, // Ana: 8
                3, 3, // Bruno: 8
                2, 2, // Carlos: 6
                4, 4, // Ana: 10 no desempate
                1, 1, // Bruno: 4 no desempate
                0, 0, // Bruno: 2 na disputa pela segunda posição
                2, 2  // Carlos: 6 na disputa pela segunda posição
        ));

        OrdemJogadores ordemJogadores = new OrdemJogadores(dados);

        Jogador ana = new Jogador("Ana", "Carro", 150000);
        Jogador bruno = new Jogador("Bruno", "Chapeu", 150000);
        Jogador carlos = new Jogador("Carlos", "Navio", 150000);

        List<Jogador> ordem = ordemJogadores.definirOrdem(
                List.of(ana, bruno, carlos)
        );

        assertEquals(List.of(ana, carlos, bruno), ordem);
    }




    @Test
    void deveRetornarUmaListaImutavel() {
        OrdemJogadores ordemJogadores = new OrdemJogadores(new Dados());

        List<Jogador> jogadores = List.of(
                new Jogador("Ana", "Carro", 150000),
                new Jogador("Bruno", "Chapeu", 150000)
        );

        List<Jogador> ordem = ordemJogadores.definirOrdem(jogadores);

        assertThrows(
                UnsupportedOperationException.class,
                () -> ordem.add(new Jogador("Carlos", "Navio", 150000))
        );
    }

    @Test
    void naoDeveAceitarListaNula() {
        OrdemJogadores ordemJogadores = new OrdemJogadores(new Dados());

        assertThrows(
                IllegalArgumentException.class,
                () -> ordemJogadores.definirOrdem(null)
        );
    }

    @Test
    void naoDeveAceitarListaVazia() {
        OrdemJogadores ordemJogadores = new OrdemJogadores(new Dados());

        assertThrows(
                IllegalArgumentException.class,
                () -> ordemJogadores.definirOrdem(List.of())
        );
    }

    @Test
    void naoDeveAceitarJogadorNulo() {
        OrdemJogadores ordemJogadores = new OrdemJogadores(new Dados());

        assertThrows(
                IllegalArgumentException.class,
                () -> ordemJogadores.definirOrdem(
                        java.util.Arrays.asList(
                                new Jogador("Ana", "Carro", 150000),
                                null
                        )
                )
        );
    }

    @Test
    void naoDeveAceitarDadosNulos() {
        assertThrows(
                IllegalArgumentException.class,
                () -> new OrdemJogadores(null)
        );
    }

    @Test
    void naoDeveAceitarJogadoresDuplicados() {
        OrdemJogadores ordemJogadores = new OrdemJogadores(new Dados());

        Jogador ana = new Jogador("Ana", "Carro", 150000);

        assertThrows(
                IllegalArgumentException.class,
                () -> ordemJogadores.definirOrdem(
                        List.of(ana, ana)
                )
        );
    }


}
