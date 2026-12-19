package br.edu.ifs.ads.logica.asteroidmonitor.model;

import com.google.gson.annotations.SerializedName;
import java.util.List;

// Objeto de cada asteroide
public record Asteroide(
    String id,
    @SerializedName("name") String nome,
    @SerializedName("is_potentially_hazardous_asteroid") boolean perigoso,
    @SerializedName("estimated_diameter") DiametroEstimado diametro,
    @SerializedName("close_approach_data") List<Aproximacao> aproximacoes
) {}