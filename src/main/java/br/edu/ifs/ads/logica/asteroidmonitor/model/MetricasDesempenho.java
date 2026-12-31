package br.edu.ifs.ads.logica.asteroidmonitor.model;

import java.util.OptionalDouble;

public record MetricasDesempenho(
    long totalRequisicoes,
    long requisicoesBemsucedidas,
    long requisicoesMalsucedidas,
    OptionalDouble taxaSucesso,
    OptionalDouble taxaFalha,
    OptionalDouble latenciaMediaGeral,
    OptionalDouble latenciaMediaSucesso,
    OptionalDouble latenciaMinima,
    OptionalDouble latenciaMaxima,
    long totalRequestFEED,
    OptionalDouble latenciaMediaFEED,
    long totalRequestLOOKUP,
    OptionalDouble latenciaMediaLOOKUP,
    long totalRequestBROWSE,
    OptionalDouble latenciaMediaBROWSE,
    long falhasHTTP400,
    long falhasHTTP401,
    long falhasHTTP403,
    long falhasHTTP404,
    long falhasHTTP429,
    long falhasHTTP5xx,
    long falhasConnectionTimeout,
    long falhasRequestTimeout
) {}
