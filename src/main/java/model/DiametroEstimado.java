package model;

import com.google.gson.annotations.SerializedName;

// Sub-objetos aninhados
public record DiametroEstimado(
    @SerializedName("kilometers") FaixaDiametro quilometros
) {}