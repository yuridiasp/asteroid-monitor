package br.edu.ifs.ads.logica.asteroidmonitor.model;

import com.google.gson.annotations.SerializedName;

public record FaixaDiametro(
    @SerializedName("estimated_diameter_min") double minimo,
    @SerializedName("estimated_diameter_max") double maximo
) {
    public double medio() {
        return minimo / 2.0 + maximo / 2.0;
    }
}
