package br.edu.ifs.ads.logica.asteroidmonitor.model;

import com.google.gson.Gson;
import com.google.gson.annotations.SerializedName;
import java.util.List;
import java.util.Map;

// Classe raiz da resposta
public record NeoFeedResponse(
    @SerializedName("element_count") int totalElementos,
    @SerializedName("near_earth_objects") Map<String, List<AsteroideModel>> asteroidesPorData
) {
    public static NeoFeedResponse neoFeedStringParse(String json) {
        return new Gson().fromJson(json, NeoFeedResponse.class);
    }
}