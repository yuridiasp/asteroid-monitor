package br.edu.ifs.ads.logica.asteroidmonitor.model;

import java.util.OptionalDouble;

public record RelatorioAsteroide (
    String periodo,
    long asteroidesUnicos,
    long contagemAproximacoes,
    long contagemClassificacoesConhecidas,
    long contagemPerigosos,
    double porcentagemPerigosos,
    OptionalDouble velocidadeMedia,
    OptionalDouble diametroMedio,
    OptionalDouble distanciaMinima
) {}