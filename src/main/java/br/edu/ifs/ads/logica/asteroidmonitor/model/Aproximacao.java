package br.edu.ifs.ads.logica.asteroidmonitor.model;

import com.google.gson.annotations.SerializedName;

public record Aproximacao(
    @SerializedName("close_approach_date") String data,
    @SerializedName("relative_velocity") Velocidade velocidade,
    @SerializedName("miss_distance") Distancia distancia
) {
    public double distanciaKm() {
        return Double.parseDouble(distancia().quilometros());
    }

    public double velocidadeKmH() {
        return Double.parseDouble(velocidade().kmPorHora());
    }
}
