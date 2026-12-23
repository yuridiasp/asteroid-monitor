package br.edu.ifs.ads.logica.asteroidmonitor.model;

public sealed interface iResult<T, E> permits iResult.Success, iResult.Failure {
    record Success<T, E>(T values) implements iResult<T, E> {}
    record Failure<T, E>(E error)  implements iResult<T, E> {}
}
