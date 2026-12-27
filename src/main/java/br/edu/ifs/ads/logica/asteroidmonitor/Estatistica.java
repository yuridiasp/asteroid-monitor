package br.edu.ifs.ads.logica.asteroidmonitor;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.DoubleSummaryStatistics;
import java.util.List;
import java.util.Map;
import java.util.OptionalDouble;

import br.edu.ifs.ads.logica.asteroidmonitor.model.Aproximacao;
import br.edu.ifs.ads.logica.asteroidmonitor.model.AsteroideModel;
import br.edu.ifs.ads.logica.asteroidmonitor.model.Consulta;
import br.edu.ifs.ads.logica.asteroidmonitor.model.NeoFeedResponse;
import br.edu.ifs.ads.logica.asteroidmonitor.model.NeoLookupResponse;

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
        System.out.printf("Velocidade média: %s%n", Utilidades.formatarValor(velocidadeMedia, "km/h"));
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
            System.out.println(String.format("Velocidade: %s km/h   |   %s km/h\n", firstAsteroide.maiorVelocidadeKmH().getAsDouble(), secondAsteroide.maiorVelocidadeKmH().getAsDouble()));
            System.out.println(String.format("Distância: %s km   |   %s km\n", firstAsteroide.menorDistanciaKm().getAsDouble(), secondAsteroide.menorDistanciaKm().getAsDouble()));
        } else {
            System.out.println("A lista a ser comparada deve ser ter tamanho 2.");
        }
    }
    public static void hAExibirEstatisticasHistoricas(NeoLookupResponse response) {
        DateTimeFormatter formatter = Utilidades.getDateFormatter();
        final int totalAproximacoes = response
            .aproximacoes()
            .size();
        final List<Aproximacao> aproximacoesPassadas = response
            .aproximacoes()
            .stream()
            .filter(a -> LocalDate.parse(a.data()).isBefore(LocalDate.now()))
            .toList();
        final List<Aproximacao> aproximacoesFuturas = response
            .aproximacoes()
            .stream()
            .filter(a -> LocalDate.parse(a.data()).isAfter(LocalDate.now()))
            .toList();
        final long totalAproximacoesFuturas = aproximacoesFuturas
            .size();
        final long totalAproximacoesPassadas = aproximacoesPassadas
            .size();
        final OptionalDouble menorDistanciaAprox = response
            .aproximacoes()
            .stream()
            .mapToDouble(Aproximacao::distanciaKm)
            .min();
        final OptionalDouble maiorDistanciaAprox = response
            .aproximacoes()
            .stream()
            .mapToDouble(Aproximacao::distanciaKm)
            .max();
        final OptionalDouble velocidadeMediaRelativaAprox = response
            .aproximacoes()
            .stream()
            .mapToDouble(Aproximacao::velocidadeKmH)
            .average();

        final OptionalDouble primeiraAproxDisp = aproximacoesPassadas
            .stream()
            .mapToDouble(Aproximacao::instanteEpoch)
            .min();
            final OptionalDouble ultimaAproxDisp = aproximacoesPassadas
            .stream()
            .mapToDouble(Aproximacao::instanteEpoch)
            .max();
        final OptionalDouble proximaAproxDisp = aproximacoesFuturas
            .stream()
            .mapToDouble(Aproximacao::instanteEpoch)
            .min();
        DoubleSummaryStatistics estatisticas = response.aproximacoes().stream()
            .mapToDouble(Aproximacao::instanteEpoch)
            .summaryStatistics();

        double primeiroInstante = estatisticas.getMin();
        double ultimoInstante = estatisticas.getMax();
        long quantidade = estatisticas.getCount();

        double intervalo = ((ultimoInstante - primeiroInstante) / (quantidade - 1)) / 86400000;
        
        System.out.println("==============================================================");
        System.out.println("            ESTATÍSTICAS HISTÓRICAS");
        System.out.println("==============================================================");
        System.out.println("");
        System.out.printf("Total de aproximações.............................%d%n", totalAproximacoes);
        System.out.printf("Total de aproximações passadas....................%d%n", totalAproximacoesPassadas);
        System.out.printf("Total de aproximações futuras.....................%d%n", totalAproximacoesFuturas);
        System.out.printf("Primeira aproximação disponível...................%s%n", Utilidades.dataAproximacao(primeiraAproxDisp).map(d -> d.format(formatter)).orElse("N/D"));
        System.out.printf("Última aproximação passada........................%s%n", Utilidades.dataAproximacao(ultimaAproxDisp).map(d -> d.format(formatter)).orElse("N/D"));
        System.out.printf("Próxima aproximação prevista......................%S%n", Utilidades.dataAproximacao(proximaAproxDisp).map(d -> d.format(formatter)).orElse("N/D"));
        System.out.printf("Menor distância de aproximação....................%s%n", Utilidades.formatarValor(menorDistanciaAprox, "km"));
        System.out.printf("Maior distância de aproximação....................%s%n", Utilidades.formatarValor(maiorDistanciaAprox, "km"));
        System.out.printf("Velocidade média relativa.........................%s%n", Utilidades.formatarValor(velocidadeMediaRelativaAprox, "km/h"));
        System.out.printf("Intervalo médio entre aproximações consecutivas...%,.2f dias%n", intervalo);
        System.out.println("");
        System.out.println("==============================================================");
    }
}
