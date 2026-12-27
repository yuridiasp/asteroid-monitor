package br.edu.ifs.ads.logica.asteroidmonitor.model;

import com.google.gson.Gson;
import com.google.gson.annotations.SerializedName;
import java.util.List;

public record NeoBrowseResponse(
    @SerializedName("links") Links links,
    @SerializedName("page") Pagina pagina,
    @SerializedName("near_earth_objects")
    List<AsteroideModel> asteroides
) {
    public record Links(
        @SerializedName("next") String proxima,
        @SerializedName("prev") String anterior,
        @SerializedName("self") String atual
    ) {}

    public record Pagina(
        @SerializedName("size") int tamanho,
        @SerializedName("total_elements") int totalElementos,
        @SerializedName("total_pages") int totalPaginas,
        @SerializedName("number") int numero
    ) {}

    public static NeoBrowseResponse neoBrowseStringParse(String json) {
        return new Gson().fromJson(json, NeoBrowseResponse.class);
    }
}