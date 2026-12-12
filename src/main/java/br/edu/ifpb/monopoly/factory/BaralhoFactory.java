
package br.edu.ifpb.monopoly.factory;

import br.edu.ifpb.monopoly.domain.card.Baralho;
import br.edu.ifpb.monopoly.domain.card.Carta;
import br.edu.ifpb.monopoly.domain.card.CartaHeranca;
import br.edu.ifpb.monopoly.domain.card.CartaPremioLoteria;
import br.edu.ifpb.monopoly.domain.card.CartaInvestimento;
import br.edu.ifpb.monopoly.domain.card.CartaRestituicaoImposto;
import br.edu.ifpb.monopoly.domain.card.CartaDespesasInesperadas;
import br.edu.ifpb.monopoly.domain.card.CartaReformaEmergencial;
import br.edu.ifpb.monopoly.domain.card.CartaMultaTransito;
import br.edu.ifpb.monopoly.domain.card.CartaDespesasMedicas;
import br.edu.ifpb.monopoly.domain.card.CartaAvanceTres;
import br.edu.ifpb.monopoly.domain.card.CartaRetorneDuas;
import br.edu.ifpb.monopoly.domain.card.CartaVisiteInicio;
import br.edu.ifpb.monopoly.domain.card.CartaVaParaPrisao;

import java.util.List;

/**
 * Fábrica responsável pela criação do baralho padrão
 * de cartas de Sorte ou Revés.
 */
public final class BaralhoFactory {

    private BaralhoFactory() {
        // Impede a instanciação da fábrica.
    }

    public static Baralho criarBaralhoPadrao() {

        List<Carta> cartas = List.of(
            new CartaHeranca(),
            new CartaPremioLoteria(),
            new CartaInvestimento(),
            new CartaRestituicaoImposto(),

            new CartaDespesasInesperadas(),
            new CartaReformaEmergencial(),
            new CartaMultaTransito(),
            new CartaDespesasMedicas(),

            new CartaAvanceTres(),
            new CartaRetorneDuas(),
            new CartaVisiteInicio(),
            new CartaVaParaPrisao()
        );

        return new Baralho(cartas);
    }
}
