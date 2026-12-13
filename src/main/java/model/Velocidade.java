package model;

import com.google.gson.annotations.SerializedName;

public record Velocidade(
    @SerializedName("kilometers_per_hour") String kmPorHora
) {}