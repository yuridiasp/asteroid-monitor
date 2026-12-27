package br.edu.ifs.ads.logica.asteroidmonitor.model;

import com.google.gson.annotations.SerializedName;

public record DadosOrbitais(
    @SerializedName("orbital_period")
    Double periodoOrbital,

    @SerializedName("eccentricity")
    Double excentricidade,

    @SerializedName("inclination")
    Double inclinacao,

    @SerializedName("perihelion_distance")
    Double perielio,

    @SerializedName("aphelion_distance")
    Double afelio,

    @SerializedName("minimum_orbit_intersection")
    Double distanciaMinimaOrbital,

    @SerializedName("first_observation_date")
    String primeiraObservacao,

    @SerializedName("last_observation_date")
    String ultimaObservacao,

    @SerializedName("observations_used")
    Integer observacoesUtilizadas,

    @SerializedName("orbit_class")
    ClasseOrbital classeOrbital
) {
    public record ClasseOrbital(
        @SerializedName("orbit_class_type")
        String tipo,

        @SerializedName("orbit_class_description")
        String descricao,

        @SerializedName("orbit_class_range")
        String intervalo
    ) {}
}