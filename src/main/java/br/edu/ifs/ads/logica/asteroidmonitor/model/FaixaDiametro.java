package br.edu.ifs.ads.logica.asteroidmonitor.model;

import com.google.gson.annotations.SerializedName;

public record FaixaDiametro(
    @SerializedName("estimated_diameter_min") double minimo,
    @SerializedName("estimated_diameter_max") double maximo
) {}
