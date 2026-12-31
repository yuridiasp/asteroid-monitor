package br.edu.ifs.ads.logica.asteroidmonitor.accumulator;

import java.util.DoubleSummaryStatistics;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.Map;
import java.util.OptionalDouble;

import br.edu.ifs.ads.logica.asteroidmonitor.model.MetricasDesempenho;
import br.edu.ifs.ads.logica.asteroidmonitor.model.NasaEndpoint;
import br.edu.ifs.ads.logica.asteroidmonitor.model.RequestData;
import br.edu.ifs.ads.logica.asteroidmonitor.utils.RequestStatus;

public class AcumuladorRequests {
    private final DoubleSummaryStatistics latencia = new DoubleSummaryStatistics(); 
    private final DoubleSummaryStatistics latenciaSucesso = new DoubleSummaryStatistics();
    private final DoubleSummaryStatistics latenciaFalha = new DoubleSummaryStatistics();
    private final Map<NasaEndpoint, DoubleSummaryStatistics> latenciaPorEndpoint = new EnumMap<>(NasaEndpoint.class);
    private final Map<Integer, Long> falhasPorCodigoHTTP = new HashMap<>();
    private final Map<RequestStatus, Long> requisicoesPorStatus = new EnumMap<>(RequestStatus.class);

    public void acumular(RequestData request) {
        final double latenciaMs = request.getLatenciaMs();
        final Integer codigoHTTP = request.getStatusCode();
        final RequestStatus status = request.getRequestStatus();

        latencia.accept(latenciaMs);
        
        if (request.getSucesso()) {
            latenciaSucesso.accept(latenciaMs);
        } else {
            latenciaFalha.accept(latenciaMs);

            if(codigoHTTP != null) {
                falhasPorCodigoHTTP.merge(codigoHTTP, 1L, Long::sum);
            }
        }

        if (status != null) {
            requisicoesPorStatus.merge(status, 1L, Long::sum);
        }

        latenciaPorEndpoint
            .computeIfAbsent(request.getEndpoint(), endpoint -> new DoubleSummaryStatistics())
            .accept(latenciaMs);
    }

    public void combinar(AcumuladorRequests acumulador) {
        latencia.combine(acumulador.latencia);
        latenciaSucesso.combine(acumulador.latenciaSucesso);
        latenciaFalha.combine(acumulador.latenciaFalha);
        
        acumulador
            .latenciaPorEndpoint
            .forEach((endpoint, estatistics) -> latenciaPorEndpoint
                .computeIfAbsent(endpoint, chave -> new DoubleSummaryStatistics())
                .combine(estatistics)
            );
        acumulador
            .falhasPorCodigoHTTP
            .forEach((codigo, quantidade) -> falhasPorCodigoHTTP
                .merge(codigo, quantidade, Long::sum)
            );
        acumulador
            .requisicoesPorStatus
            .forEach((status, quantidade) -> requisicoesPorStatus
                .merge(status, quantidade, Long::sum)
            );
    }
    private OptionalDouble calcularTaxaSegura(long total, long indicator) {
        return total > 0
            ? OptionalDouble.of((double) indicator / total)
            : OptionalDouble.empty();
    }
    private OptionalDouble obterMinimo(DoubleSummaryStatistics estatistics) {
        return estatistics.getCount() > 0
            ? OptionalDouble.of(estatistics.getMin())
            : OptionalDouble.empty();
    }
    private OptionalDouble obterMedia(DoubleSummaryStatistics estatistics) {
        return estatistics.getCount() > 0
            ? OptionalDouble.of(estatistics.getAverage())
            : OptionalDouble.empty();
    }
    private OptionalDouble obterMaximo(DoubleSummaryStatistics estatistics) {
        return estatistics.getCount() > 0
            ? OptionalDouble.of(estatistics.getMax())
            : OptionalDouble.empty();
    }
    private DoubleSummaryStatistics obterEstatisticas(NasaEndpoint endpoint) {
        return latenciaPorEndpoint.getOrDefault(endpoint, new DoubleSummaryStatistics());
    }
    private long obterQuantidadePorStatus(RequestStatus status) {
        return requisicoesPorStatus.getOrDefault(status, 0L);
    }
    private long obterFalhasHTTP(int codigo) {
        return falhasPorCodigoHTTP.getOrDefault(codigo, 0L);
    }
    private long obterFalhasHTTP(int minimo, int maximo) {
        return falhasPorCodigoHTTP.entrySet()
            .stream()
            .filter(e -> e.getKey() >= minimo
                && e.getKey() <= maximo)
            .mapToLong(Map.Entry::getValue)
            .sum();
    }
    public MetricasDesempenho gerarMetricas() {
        final DoubleSummaryStatistics neoFEED = obterEstatisticas(NasaEndpoint.NEO_FEED);
        final DoubleSummaryStatistics neoLOOKUP = obterEstatisticas(NasaEndpoint.NEO_LOOKUP);
        final DoubleSummaryStatistics neoBROWSE = obterEstatisticas(NasaEndpoint.NEO_BROWSE);

        return new MetricasDesempenho(
            latencia.getCount(),
            latenciaSucesso.getCount(),
            latenciaFalha.getCount(),
            calcularTaxaSegura(latencia.getCount(), latenciaSucesso.getCount()),
            calcularTaxaSegura(latencia.getCount(), latenciaFalha.getCount()),
            obterMedia(latencia),
            obterMedia(latenciaSucesso),
            obterMinimo(latencia),
            obterMaximo(latencia),
            neoFEED.getCount(),
            obterMedia(neoFEED),
            neoLOOKUP.getCount(),
            obterMedia(neoLOOKUP),
            neoBROWSE.getCount(),
            obterMedia(neoBROWSE),
            obterFalhasHTTP(400),
            obterFalhasHTTP(401),
            obterFalhasHTTP(403),
            obterFalhasHTTP(404),
            obterFalhasHTTP(429),
            obterFalhasHTTP(500, 599),
            obterQuantidadePorStatus(RequestStatus.CONNECTION_TIMEOUT),
            obterQuantidadePorStatus(RequestStatus.REQUEST_TIMEOUT)
        );
    }
}