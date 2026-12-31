package br.edu.ifs.ads.logica.asteroidmonitor;

import java.util.DoubleSummaryStatistics;
import java.util.List;
import java.util.Map;

import br.edu.ifs.ads.logica.asteroidmonitor.accumulator.AcumuladorAproximacoes;
import br.edu.ifs.ads.logica.asteroidmonitor.accumulator.AcumuladorAsteroides;
import br.edu.ifs.ads.logica.asteroidmonitor.model.Aproximacao;
import br.edu.ifs.ads.logica.asteroidmonitor.model.AsteroideModel;
import br.edu.ifs.ads.logica.asteroidmonitor.model.Consulta;
import br.edu.ifs.ads.logica.asteroidmonitor.model.EstatisticasHistoricasRecord;
import br.edu.ifs.ads.logica.asteroidmonitor.model.NeoFeedResponse;
import br.edu.ifs.ads.logica.asteroidmonitor.model.NeoLookupResponse;
import br.edu.ifs.ads.logica.asteroidmonitor.model.RelatorioAsteroide;

public class Estatistica {
    public static RelatorioAsteroide calcularRelatorio(Consulta consulta) {
        NeoFeedResponse response = NeoFeedResponse.neoFeedStringParse(consulta.getResponse());
        final Map<String, AsteroideModel> asteroides = Asteroide.consolidarAsteroides(response);

        AcumuladorAsteroides acumulador = asteroides.values().stream().collect(
            AcumuladorAsteroides::new,
            AcumuladorAsteroides::acumular,
            AcumuladorAsteroides::combinar
        );

        return acumulador.gerarRelatorio(consulta.getPeriodo());
    }
    public static void exibirRelatorio(Consulta consulta) {
        RelatorioAsteroide relatorio = calcularRelatorio(consulta);

        System.out.println("============================================");
        System.out.println("    RELATÓRIO ESTATÍSTICO");
        System.out.println("============================================");

        System.out.printf("Período: %s%n", relatorio.periodo());
        System.out.printf("Asteroides únicos: %d%n", relatorio.asteroidesUnicos());
        System.out.printf("Aproximações: %d%n", relatorio.contagemAproximacoes());
        System.out.printf("Classificação conhecida: %d%n", relatorio.contagemClassificacoesConhecidas());
        System.out.printf("Potencialmente perigosos: %d (%,.2f%%)%n", relatorio.contagemPerigosos(), relatorio.porcentagemPerigosos());
        System.out.printf("Velocidade média: %s%n", Utilidades.formatarValor(relatorio.velocidadeMedia(), "km/h"));
        System.out.printf("Diâmetro médio estimado: %s%n", Utilidades.formatarValor(relatorio.diametroMedio(), "km"));
        System.out.printf("Distância mínima: %s%n", Utilidades.formatarValor(relatorio.distanciaMinima(), "km"));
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
    public static double calcularIntervaloMedio(List<Aproximacao> aproximacoes) {
        DoubleSummaryStatistics estatisticas = aproximacoes.stream()
            .mapToDouble(Aproximacao::instanteEpoch)
            .summaryStatistics();

        double primeiroInstante = estatisticas.getMin();
        double ultimoInstante = estatisticas.getMax();
        long quantidade = estatisticas.getCount();

        double intervalo = ((ultimoInstante - primeiroInstante) / (quantidade - 1)) / 86400000;

        return intervalo;
    }
    public static EstatisticasHistoricasRecord hACalcularEstatisticasHistoricas(NeoLookupResponse response) {
        final long agora = System.currentTimeMillis();

        AcumuladorAproximacoes acumulador = response.aproximacoes().stream().collect(
            () -> new AcumuladorAproximacoes(agora),
            AcumuladorAproximacoes::acumular,
            AcumuladorAproximacoes::combinar
        );

        return acumulador.gerarRelatorio();
    }
    public static void hAExibirEstatisticasHistoricas(NeoLookupResponse response) {
        EstatisticasHistoricasRecord estatisticas = hACalcularEstatisticasHistoricas(response);
        
        System.out.println("==============================================================");
        System.out.println("            ESTATÍSTICAS HISTÓRICAS");
        System.out.println("==============================================================");
        System.out.println("");
        System.out.printf("Total de aproximações.............................%d%n", estatisticas.totalAproximacoes());
        System.out.printf("Total de aproximações passadas....................%d%n", estatisticas.totalAproximacoesPassadas());
        System.out.printf("Total de aproximações futuras.....................%d%n", estatisticas.totalAproximacoesFuturas());
        System.out.printf("Primeira aproximação disponível...................%s%n", Utilidades.converterDateToString(Utilidades.dataAproximacao(estatisticas.dataPrimeiraAproximacao())));
        System.out.printf("Última aproximação passada........................%s%n", Utilidades.converterDateToString(Utilidades.dataAproximacao(estatisticas.dataUltimaAproximacao())));
        System.out.printf("Próxima aproximação prevista......................%S%n", Utilidades.converterDateToString(Utilidades.dataAproximacao(estatisticas.dataProximaAproximacao())));
        System.out.printf("Menor distância de aproximação....................%s%n", Utilidades.formatarValor(estatisticas.menorDistanciaProximacao(), "km"));
        System.out.printf("Maior distância de aproximação....................%s%n", Utilidades.formatarValor(estatisticas.maiorDistanciaProximacao(), "km"));
        System.out.printf("Velocidade média relativa.........................%s%n", Utilidades.formatarValor(estatisticas.velocidadeMediaRelativa(), "km/h"));
        System.out.printf("Intervalo médio entre aproximações consecutivas...%s%n", Utilidades.formatarValor(estatisticas.intervaloMedioAproximacoes(), "dias"));
        System.out.println("");
        System.out.println("==============================================================");
    }
}
