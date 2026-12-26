package br.edu.ifs.ads.logica.asteroidmonitor;

import java.util.List;
import java.util.Map;
import java.util.OptionalDouble;

import br.edu.ifs.ads.logica.asteroidmonitor.model.Aproximacao;
import br.edu.ifs.ads.logica.asteroidmonitor.model.AsteroideModel;
import br.edu.ifs.ads.logica.asteroidmonitor.model.Consulta;
import br.edu.ifs.ads.logica.asteroidmonitor.model.NeoFeedResponse;

public class Estatistica {
    public static void exibirRelatorio(Consulta consulta) {
        NeoFeedResponse response = NeoFeedResponse.neoFeedStringParse(consulta.getResponse());
        final Map<String, AsteroideModel> asteroides = Asteroide.consolidarAsteroides(response);

        final int asteroidesUnicos = asteroides.size();
        
        // TODO: agrupar stream's
        final List<Aproximacao> todasAproximacoes = asteroides
            .values()
            .stream()
            .flatMap(a -> a.aproximacoes().stream())
            .toList();

        final int aproximacoes = todasAproximacoes.size();
        final long classificacoesConhecidas = asteroides
            .values()
            .stream()
            .filter(a -> a.perigoso() != null)
            .count();
        final long potencialmentePerigosos = asteroides
            .values()
            .stream()
            .filter(a -> Boolean.TRUE.equals(a.perigoso()))
            .count();
        final double potencialmentePerigososPercent =
            classificacoesConhecidas > 0
                ? potencialmentePerigosos * 100.0 / classificacoesConhecidas
                : 0.0;
        final OptionalDouble velocidadeMedia = todasAproximacoes
            .stream()
            .mapToDouble(Aproximacao::velocidadeKmH)
            .average();
        final OptionalDouble distanciaMinima = todasAproximacoes
            .stream()
            .mapToDouble(Aproximacao::distanciaKm)
            .min();
        final OptionalDouble diametroEstimado = asteroides
            .values()
            .stream()
            .map(AsteroideModel::diametroMedioMetros)
            .flatMapToDouble(OptionalDouble::stream)
            .average();

        System.out.println("============================================");
        System.out.println("    RELATÓRIO ESTATÍSTICO");
        System.out.println("============================================");

        System.out.printf("Período: %s%n", consulta.getPeriodo());
        System.out.printf("Asteroides únicos: %d%n", asteroidesUnicos);
        System.out.printf("Aproximações: %d%n", aproximacoes);
        System.out.printf("Classificação conhecida: %d%n", classificacoesConhecidas);
        System.out.printf("Potencialmente perigosos: %d (%,.2f%%)%n",
            potencialmentePerigosos, potencialmentePerigososPercent);
        System.out.printf("Velocidade média: %s%n", Utilidades.formatarValor(velocidadeMedia, "km\\h"));
        System.out.printf("Diâmetro médio estimado: %s%n", Utilidades.formatarValor(diametroEstimado, "km"));
        System.out.printf("Distância mínima: %s%n", Utilidades.formatarValor(distanciaMinima, "km"));
    }
    
    public static void exibirComparacaoAsteroides(List<AsteroideModel> doisAsteroides) {
        if (doisAsteroides.size() == 2) {
            AsteroideModel firstAsteroide = doisAsteroides.get(0);
            AsteroideModel secondAsteroide = doisAsteroides.get(1);

            double firstDiametro = (firstAsteroide.diametro() != null) ? (firstAsteroide.diametro().quilometros().minimo() + firstAsteroide.diametro().quilometros().maximo()) / 2 : 0.0;
            String firstClassificacao = firstAsteroide.perigoso() ? "Potencialmente Perigoso" : "Seguro";
            
            double secondDiametro = (secondAsteroide.diametro() != null) ? (secondAsteroide.diametro().quilometros().minimo() + secondAsteroide.diametro().quilometros().maximo()) / 2 : 0.0;
            String secondClassificacao = secondAsteroide.perigoso() ? "Potencialmente Perigoso" : "Seguro";
            
            System.out.println("==========================================");
            System.out.println("    COMPARAÇÃO DE ASTEROIDES");
            System.out.println("==========================================");
    
            System.out.println(String.format("ID: %s    |   %s\n", firstAsteroide.id(), secondAsteroide.id()));
            System.out.println(String.format("Nome: %s  |    %s\n", firstAsteroide.nome(), secondAsteroide.nome()));
            System.out.println(String.format("Diâmetro Médio: %.2f km    |   %.2f km\n", firstDiametro, secondDiametro));
            System.out.println(String.format("Classificação: %s   |   %s\n", firstClassificacao, secondClassificacao));
            System.out.println(String.format("Velocidade: %s km\\h   |   %s km\\h\n", firstAsteroide.maiorVelocidadeKmH().getAsDouble(), secondAsteroide.maiorVelocidadeKmH().getAsDouble()));
            System.out.println(String.format("Distância: %s km   |   %s km\n", firstAsteroide.menorDistanciaKm().getAsDouble(), secondAsteroide.menorDistanciaKm().getAsDouble()));
        } else {
            System.out.println("A lista a ser comparada deve ser ter tamanho 2.");
        }
    }
}
