package br.edu.ifs.ads.logica.asteroidmonitor;

import java.util.List;

import br.edu.ifs.ads.logica.asteroidmonitor.accumulator.AcumuladorRequests;
import br.edu.ifs.ads.logica.asteroidmonitor.model.MetricasDesempenho;
import br.edu.ifs.ads.logica.asteroidmonitor.model.RequestData;

public class Desempenho {
    public static MetricasDesempenho calcularMetricas(List<RequestData> requests) {
        AcumuladorRequests acumulador = requests.stream().collect(
            AcumuladorRequests::new,
            AcumuladorRequests::acumular,
            AcumuladorRequests::combinar
        );

        return acumulador.gerarMetricas();
    }
    public static void exibirMetricas(List<RequestData> requests) {
        MetricasDesempenho metricas = calcularMetricas(requests);

        System.out.println("==================================================");
        System.out.println("            DESEMPENHO DA API");
        System.out.println("==================================================");
        System.out.println("");
        System.out.println("REQUISIÇÕES");
        System.out.printf("Total de requisições........... %d%n", metricas.totalRequisicoes());
        System.out.printf("Bem-sucedidas.................. %d%n", metricas.requisicoesBemsucedidas());
        System.out.printf("Malsucedidas................... %d%n", metricas.requisicoesMalsucedidas());
        System.out.printf("Taxa de sucesso................ %s%n", Utilidades.formatarValor(metricas.taxaSucesso().stream().map(v -> v * 100.0).findFirst(), "%"));
        System.out.printf("Taxa de falha.................. %s%n", Utilidades.formatarValor(metricas.taxaFalha().stream().map(v -> v * 100.0).findFirst(), "%"));
        System.out.println("");
        System.out.println("LATÊNCIA");
        System.out.printf("Latência média geral........... %s%n", Utilidades.formatarValor(metricas.latenciaMediaGeral(), "ms"));
        System.out.printf("Latência média de sucesso...... %s%n", Utilidades.formatarValor(metricas.latenciaMediaSucesso(), "ms"));
        System.out.printf("Latência mínima................ %s%n", Utilidades.formatarValor(metricas.latenciaMinima(), "ms"));
        System.out.printf("Latência máxima................ %s%n", Utilidades.formatarValor(metricas.latenciaMaxima(), "ms"));
        System.out.println("");
        System.out.println("DESEMPENHO POR ENDPOINT");
        System.out.printf("FEED........................... %d requisições%n", metricas.totalRequestFEED());
        System.out.printf("Latência média................. %s%n", Utilidades.formatarValor(metricas.latenciaMediaFEED(), "ms"));
        System.out.println("");
        System.out.printf("LOOKUP......................... %d requisições%n", metricas.totalRequestLOOKUP());
        System.out.printf("Latência média................. %s%n", Utilidades.formatarValor(metricas.latenciaMediaLOOKUP(), "ms"));
        System.out.println("");
        System.out.printf("BROWSE......................... %d requisições%n", metricas.totalRequestBROWSE());
        System.out.printf("Latência média................. %s%n", Utilidades.formatarValor(metricas.latenciaMediaBROWSE(), "ms"));
        System.out.println("");
        System.out.println("FALHAS");
        System.out.printf("HTTP 400....................... %d%n", metricas.falhasHTTP400());
        System.out.printf("HTTP 401....................... %d%n", metricas.falhasHTTP401());
        System.out.printf("HTTP 403....................... %d%n", metricas.falhasHTTP403());
        System.out.printf("HTTP 404....................... %d%n", metricas.falhasHTTP404());
        System.out.printf("HTTP 429....................... %d%n", metricas.falhasHTTP429());
        System.out.printf("HTTP 5xx....................... %d%n", metricas.falhasHTTP5xx());
        System.out.printf("HTTP 5xx....................... %d%n", metricas.falhasHTTP5xx());
        System.out.printf("Connection Timeout............. %d%n", metricas.falhasConnectionTimeout());
        System.out.printf("Request Timeout................ %d%n", metricas.falhasRequestTimeout());
        System.out.println("");
        System.out.println("==================================================");
    }

    static void registrarTentativaHttp(RequestData request) {}
}
