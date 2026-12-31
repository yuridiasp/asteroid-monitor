package br.edu.ifs.ads.logica.asteroidmonitor.accumulator;

import java.util.DoubleSummaryStatistics;
import java.util.OptionalDouble;

import br.edu.ifs.ads.logica.asteroidmonitor.model.AsteroideModel;
import br.edu.ifs.ads.logica.asteroidmonitor.model.RelatorioAsteroide;

public class AcumuladorAsteroides {
    private long asteroidesUnicos;
    private long aproximacoes;
    private long classificacoesConhecidas;
    private long potencialmentePerigosos;
    private DoubleSummaryStatistics velocidade = new DoubleSummaryStatistics();
    private DoubleSummaryStatistics distancia = new DoubleSummaryStatistics();
    private DoubleSummaryStatistics diametro = new DoubleSummaryStatistics();

    public void acumular(AsteroideModel asteroide) {
        asteroidesUnicos++;

        if(asteroide.perigoso() != null)
            classificacoesConhecidas++;

        if(Boolean.TRUE.equals(asteroide.perigoso()))
            potencialmentePerigosos++;

        asteroide.diametroMedioMetros().ifPresent(diametro::accept);

        asteroide.aproximacoes().forEach(aprox -> {
            aproximacoes++;

            velocidade.accept(aprox.velocidadeKmH());
            distancia.accept(aprox.distanciaKm());
        });
    }

    public void combinar(AcumuladorAsteroides acumulador) {
        asteroidesUnicos += acumulador.asteroidesUnicos;
        aproximacoes += acumulador.aproximacoes;
        classificacoesConhecidas += acumulador.asteroidesUnicos;
        potencialmentePerigosos += acumulador.potencialmentePerigosos;

        velocidade.combine(acumulador.velocidade);
        distancia.combine(acumulador.distancia);
        diametro.combine(acumulador.diametro);
    }

    public long getAproximacoes() {
        return aproximacoes;
    }

    public long getAsteroidesUnicos() {
        return asteroidesUnicos;
    }

    public long getClassificacoesConhecidas() {
        return classificacoesConhecidas;
    }

    public DoubleSummaryStatistics getDiametro() {
        return diametro;
    }

    public DoubleSummaryStatistics getDistancia() {
        return distancia;
    }

    public long getPotencialmentePerigosos() {
        return potencialmentePerigosos;
    }

    public DoubleSummaryStatistics getVelocidade() {
        return velocidade;
    }

    private static OptionalDouble obterMedia(DoubleSummaryStatistics estatisticas) {
        return estatisticas.getCount() > 0
            ? OptionalDouble.of(estatisticas.getAverage())
            : OptionalDouble.empty();
    }

    private static OptionalDouble obterMinimo(DoubleSummaryStatistics estatisticas) {
        return estatisticas.getCount() > 0
            ? OptionalDouble.of(estatisticas.getMin())
            : OptionalDouble.empty();
    }

    public RelatorioAsteroide gerarRelatorio(String periodo) {
        final double porcentagemPerigosos =
            classificacoesConhecidas > 0
                ? potencialmentePerigosos * 100.0
                    / classificacoesConhecidas
                : 0.0;

        return new RelatorioAsteroide(
            periodo,
            asteroidesUnicos,
            aproximacoes,
            classificacoesConhecidas,
            potencialmentePerigosos,
            porcentagemPerigosos,
            obterMedia(velocidade),
            obterMedia(diametro),
            obterMinimo(distancia)
        );
    }
}
