package br.edu.ifs.ads.logica.asteroidmonitor.model;

import java.util.OptionalDouble;
import java.util.OptionalLong;

public record EstatisticasHistoricasRecord (
    long totalAproximacoes,
    long totalAproximacoesPassadas,
    long totalAproximacoesFuturas,
    OptionalLong dataPrimeiraAproximacao,
    OptionalLong dataUltimaAproximacao,
    OptionalLong dataProximaAproximacao,
    OptionalDouble menorDistanciaProximacao,
    OptionalDouble maiorDistanciaProximacao,
    OptionalDouble velocidadeMediaRelativa,
    OptionalDouble intervaloMedioAproximacoes
) {}