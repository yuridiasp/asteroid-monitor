package br.edu.ifs.ads.logica.asteroidmonitor.model;

import com.google.gson.annotations.SerializedName;

// Sub-objetos aninhados
public record DiametroEstimado(
    @SerializedName("kilometers") FaixaDiametro quilometros,
    @SerializedName("meters") FaixaDiametro metros
) {}