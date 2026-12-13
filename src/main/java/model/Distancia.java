package model;

import com.google.gson.annotations.SerializedName;

public record Distancia(
    @SerializedName("kilometers") String quilometros
) {}