
package br.edu.ifpb.monopoly.factory;

import br.edu.ifpb.monopoly.application.service.Partida;
import br.edu.ifpb.monopoly.domain.model.EstadoPartida;
import br.edu.ifpb.monopoly.domain.model.Jogador;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class PartidaFactoryTest {

    @Test
    void deveCriarPartidaComConfiguracaoPadrao() {
        Jogador jogador1 =
            new Jogador("Arthur", "Carro", 150_000L);

        Jogador jogador2 =
            new Jogador("Pedro", "Chapéu", 150_000L);

        Partida partida = PartidaFactory.criarPartidaPadrao(
            jogador1,
            jogador2
        );

        assertNotNull(partida);
        assertEquals(2, partida.getJogadores().size());
        assertEquals(24, partida.getTabuleiro().getQuantidadeCasas());
        assertEquals(
            EstadoPartida.NAO_INICIADA,
            partida.getEstado()
        );
    }

    @Test
    void deveCriarPartidaComBaralhoConfigurado() {
        Jogador jogador1 =
            new Jogador("Arthur", "Carro", 150_000L);

        Jogador jogador2 =
            new Jogador("Pedro", "Chapéu", 150_000L);

        Partida partida = PartidaFactory.criarPartidaPadrao(
            jogador1,
            jogador2
        );

        assertNotNull(partida.sortearCarta());
    }

    @Test
    void deveRejeitarJogadorNulo() {
        Jogador jogador =
            new Jogador("Pedro", "Chapéu", 150_000L);

        assertThrows(
            NullPointerException.class,
            () -> PartidaFactory.criarPartidaPadrao(null, jogador)
        );
    }
}
