package br.edu.ifs.ads.logica.asteroidmonitor.accumulator;

import java.util.DoubleSummaryStatistics;
import java.util.LongSummaryStatistics;
import java.util.OptionalDouble;
import java.util.OptionalLong;

import br.edu.ifs.ads.logica.asteroidmonitor.model.Aproximacao;
import br.edu.ifs.ads.logica.asteroidmonitor.model.EstatisticasHistoricasRecord;

public class AcumuladorAproximacoes {
    private long quantidade;
    private long instanteReferencia;
    private final LongSummaryStatistics instanteEpochAproximacoes = new LongSummaryStatistics();
    private final LongSummaryStatistics aproximacoesPassadas = new LongSummaryStatistics();
    private final LongSummaryStatistics aproximacoesFuturas = new LongSummaryStatistics();
    private final DoubleSummaryStatistics velocidade = new DoubleSummaryStatistics();
    private final DoubleSummaryStatistics distancia = new DoubleSummaryStatistics();

    public AcumuladorAproximacoes(long instanteReferencia) {
        this.instanteReferencia = instanteReferencia;
    }

    public void acumular(Aproximacao aproximacao) {
        quantidade++;

        instanteEpochAproximacoes.accept(aproximacao.instanteEpoch());

        if(aproximacao.instanteEpoch() > this.instanteReferencia)
            aproximacoesFuturas.accept(aproximacao.instanteEpoch());
        else
            aproximacoesPassadas.accept(aproximacao.instanteEpoch());

        velocidade.accept(aproximacao.velocidadeKmH());
        distancia.accept(aproximacao.distanciaKm());
    }

    public void combinar(AcumuladorAproximacoes acumulador) {
        quantidade += acumulador.quantidade;
        instanteEpochAproximacoes.combine(acumulador.instanteEpochAproximacoes);
        aproximacoesPassadas.combine(acumulador.aproximacoesPassadas);
        aproximacoesFuturas.combine(acumulador.aproximacoesFuturas);
        velocidade.combine(acumulador.velocidade);
        distancia.combine(acumulador.distancia);
    }

    public long getQuantidade() {
        return quantidade;
    }

    public DoubleSummaryStatistics getDistancia() {
        return distancia;
    }

    public DoubleSummaryStatistics getVelocidade() {
        return velocidade;
    }

    private OptionalDouble obterMinimo(DoubleSummaryStatistics estatistics) {
        return estatistics.getCount() > 0
            ? OptionalDouble.of(estatistics.getMin())
            : OptionalDouble.empty();
    }

    private static OptionalLong obterMinimo(LongSummaryStatistics estatisticas) {
        return estatisticas.getCount() > 0
            ? OptionalLong.of(estatisticas.getMin())
            : OptionalLong.empty();
    }

    private OptionalDouble obterMedia(DoubleSummaryStatistics estatistics) {
        return estatistics.getCount() > 0
            ? OptionalDouble.of(estatistics.getAverage())
            : OptionalDouble.empty();
    }
    
    private OptionalDouble obterMax(DoubleSummaryStatistics estatistics) {
        return estatistics.getCount() > 0
            ? OptionalDouble.of(estatistics.getMax())
            : OptionalDouble.empty();
    }

    private OptionalLong obterMax(LongSummaryStatistics estatistics) {
        return estatistics.getCount() > 0
            ? OptionalLong.of(estatistics.getMax())
            : OptionalLong.empty();
    }

    private OptionalDouble obterIntervaloMedio(LongSummaryStatistics estatisticas) {
        if (estatisticas.getCount() < 2) {
            return OptionalDouble.empty();
        }

        return OptionalDouble.of(
            (estatisticas.getMax() - estatisticas.getMin())
                / (estatisticas.getCount() - 1.0)
        );
    }

    public OptionalDouble obterIntervaloMedioDias(LongSummaryStatistics estatisticas) {
        return obterIntervaloMedio(estatisticas)
            .stream()
            .map(ms -> ms / 86_400_000.0)
            .findFirst();
    }

    public EstatisticasHistoricasRecord gerarRelatorio() {
        return new EstatisticasHistoricasRecord(
            quantidade,
            aproximacoesPassadas.getCount(),
            aproximacoesFuturas.getCount(),
            obterMinimo(aproximacoesPassadas),
            obterMax(aproximacoesPassadas),
            obterMinimo(aproximacoesFuturas),
            obterMinimo(distancia),
            obterMax(distancia),
            obterMedia(velocidade),
            obterIntervaloMedioDias(instanteEpochAproximacoes)
        );
    }
}
