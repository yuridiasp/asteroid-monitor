package br.edu.ifs.ads.logica.asteroidmonitor.model;

import java.util.List;

import com.google.gson.Gson;
import com.google.gson.annotations.SerializedName;

public record NeoLookupResponse(
    @SerializedName("id")
    String id,

    @SerializedName("name")
    String nome,

    @SerializedName("absolute_magnitude_h")
    Double magnitudeAbsoluta,

    @SerializedName("estimated_diameter")
    DiametroEstimado diametroEstimado,

    @SerializedName("is_potentially_hazardous_asteroid")
    Boolean perigoso,

    @SerializedName("is_sentry_object")
    Boolean objetoSentry,

    @SerializedName("close_approach_data")
    List<Aproximacao> aproximacoes,

    @SerializedName("orbital_data")
    DadosOrbitais dadosOrbitais,

    @SerializedName("nasa_jpl_url")
    String urlNasa
) {
    public static NeoLookupResponse neoLookupStringParse(String json) {
        return new Gson().fromJson(json, NeoLookupResponse.class);
    }
}