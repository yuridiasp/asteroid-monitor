package br.edu.ifs.ads.logica.asteroidmonitor.model;

import com.google.gson.annotations.SerializedName;

import java.util.List;
import java.util.Map;
import java.util.OptionalDouble;
import java.util.function.Function;
import java.util.stream.Collectors;
import java.util.stream.Stream;

// Objeto de cada asteroide
public record AsteroideModel(
    String id,
    @SerializedName("name") String nome,
    @SerializedName("is_potentially_hazardous_asteroid") Boolean perigoso,
    @SerializedName("estimated_diameter") DiametroEstimado diametro,
    @SerializedName("absolute_magnitude_h") double magnetudeAbsoluta,
    @SerializedName("close_approach_data") List<Aproximacao> aproximacoes
) {
    public OptionalDouble diametroMedioMetros() {
        if (diametro() == null || diametro().metros() == null) {
            return OptionalDouble.empty();
        }

        return OptionalDouble.of(diametro().metros().medio());
    }
    public OptionalDouble menorDistanciaKm() {
        return aproximacoes()
            .stream()
            .mapToDouble(Aproximacao::distanciaKm)
            .min();
    }
    public OptionalDouble maiorVelocidadeKmH() {
        return aproximacoes()
            .stream()
            .mapToDouble(Aproximacao::velocidadeKmH)
            .max();
    }
    public AsteroideModel mesclar(final AsteroideModel outro) {
        if (!id().equals(outro.id())) {
            throw new IllegalArgumentException(
                "Não é possível mesclar asteroides com IDs diferentes."
            );
        }

        final Map<ChaveAproximacao, Aproximacao> aproximacoesUnicas =
            Stream.concat(
                aproximacoes().stream(),
                outro.aproximacoes().stream()
            )
            .collect(Collectors.toMap(
                Aproximacao::chave,
                Function.identity(),
                (existente, duplicado) -> existente
            ));

        return new AsteroideModel(
            id(),
            nome(),
            perigoso(),
            diametro(),
            magnetudeAbsoluta(),
            List.copyOf(aproximacoesUnicas.values())
        );
    }
}