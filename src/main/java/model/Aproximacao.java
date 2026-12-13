package model;

import com.google.gson.annotations.SerializedName;

public record Aproximacao(
    @SerializedName("close_approach_date") String data,
    @SerializedName("relative_velocity") Velocidade velocidade,
    @SerializedName("miss_distance") Distancia distancia
) {}
