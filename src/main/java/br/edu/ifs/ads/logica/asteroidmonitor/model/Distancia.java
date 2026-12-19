package br.edu.ifs.ads.logica.asteroidmonitor.model;

import com.google.gson.annotations.SerializedName;

public record Distancia(
    @SerializedName("kilometers") String quilometros
) {}