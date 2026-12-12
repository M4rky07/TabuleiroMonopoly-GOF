
package br.edu.ifpb.monopoly.factory;

import br.edu.ifpb.monopoly.domain.card.*;

import org.junit.jupiter.api.Test;

import java.util.HashSet;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

class BaralhoFactoryTest {

    @Test
    void deveCriarBaralhoComDozeCartas() {
        var baralho = BaralhoFactory.criarBaralhoPadrao();

        assertEquals(12, baralho.getQuantidadeCartas());
    }

    @Test
    void deveConterTodasAsDozeCartasAprovadas() {
        var baralho = BaralhoFactory.criarBaralhoPadrao();

        Set<Class<?>> classesEncontradas = new HashSet<>();

        for (int i = 0; i < 12; i++) {
            classesEncontradas.add(
                baralho.sortearCarta().getClass()
            );
        }

        Set<Class<?>> classesEsperadas = Set.of(
            CartaHeranca.class,
            CartaPremioLoteria.class,
            CartaInvestimento.class,
            CartaRestituicaoImposto.class,
            CartaDespesasInesperadas.class,
            CartaReformaEmergencial.class,
            CartaMultaTransito.class,
            CartaDespesasMedicas.class,
            CartaAvanceTres.class,
            CartaRetorneDuas.class,
            CartaVisiteInicio.class,
            CartaVaParaPrisao.class
        );

        assertEquals(classesEsperadas, classesEncontradas);
    }
}
