package br.edu.ifpb.monopoly.domain.board;

import java.util.List;

/**
 * Responsável por criar a configuração padrão do tabuleiro.
 * O tabuleiro possui 24 casas, organizadas em uma ordem fixa.
 */
public final class ConfiguracaoTabuleiro {

    private ConfiguracaoTabuleiro() {
        // Impede a instanciação desta classe utilitária.
    }

    public static Tabuleiro criar() {
        List<Casa> casas = List.of(

            // 0 - Início
            new CasaInicio(),

            // 1 - Terreno
            new Terreno("Bairro Central", 20_000L, 3_000L),

            // 2 - Sorte ou Revés
            new CasaSorteReves(),

            // 3 - Estabelecimento comercial
            new EstabelecimentoComercial("Shopping Center", 50_000L, 9_000L),

            // 4 - Terreno
            new Terreno("Vila Nova", 22_000L, 3_500L),

            // 5 - Imposto
            new CasaImposto("Imposto 1", 10_000L),

            // 6 - Terreno
            new Terreno("Jardim das Flores", 25_000L, 4_000L),

            // 7 - Sorte ou Revés
            new CasaSorteReves(),

            // 8 - Empresa
            new Empresa("Companhia de Energia", 45_000L),

            // 9 - Terreno
            new Terreno("Alto da Serra", 28_000L, 4_500L),

            // 10 - Visita à prisão
            new CasaVisitaPrisao(),

            // 11 - Terreno
            new Terreno("Parque Verde", 30_000L, 5_000L),

            // 12 - Descanso
            new CasaDescanso("Descanso"),

            // 13 - Sorte ou Revés
            new CasaSorteReves(),

            // 14 - Terreno
            new Terreno("Bela Vista", 33_000L, 5_500L),

            // 15 - Estabelecimento comercial
            new EstabelecimentoComercial("Supermercado", 40_000L, 7_000L),

            // 16 - Imposto
            new CasaImposto("Imposto 2", 20_000L),

            // 17 - Terreno
            new Terreno("Cidade Jardim", 36_000L, 6_000L),

            // 18 - Empresa
            new Empresa("Companhia de Transporte", 45_000L),

            // 19 - Sorte ou Revés
            new CasaSorteReves(),

            // 20 - Terreno
            new Terreno("Morada do Sol", 40_000L, 7_000L),

            // 21 - Descanso
            new CasaDescanso("Área de Descanso"),

            // 22 - Terreno
            new Terreno("Centro Nobre", 45_000L, 8_000L),

            // 23 - Vá para a prisão
            new CasaPrisao()
        );

        return new Tabuleiro(casas);
    }
}
