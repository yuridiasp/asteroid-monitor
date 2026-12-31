package br.edu.ifs.ads.logica.asteroidmonitor.model;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.util.Map;
import java.util.StringJoiner;

public enum NasaEndpoint {
    NEO_FEED("Neo_FEED", "/neo/rest/v1/feed", "Asteroides próximos por período"),
    NEO_LOOKUP("Neo_LOOKUP", "/neo/rest/v1/neo/", "Detalhes de um asteroide específico"),
    NEO_BROWSE("Neo_BROWSE", "/neo/rest/v1/neo/browse", "Lista geral de asteroides"),
    APOD("APOD", "/planetary/apod", "Foto Astronômica do Dia");

    private static final String BASE_URL = "https://api.nasa.gov";
    private final String path;
    private final String descricao;
    private final String name;

    NasaEndpoint(String name, String path, String descricao) {
        this.name = name;
        this.path = path;
        this.descricao = descricao;
    }

    public String getName() {
        return name;
    }

    public String getPath() {
        return path;
    }

    public String getDescricao() {
        return descricao;
    }

    // 1. Apenas com a API Key (ex.: NEO_BROWSE ou APOD do dia)
    public String montarUrl(String apiKey) {
        return BASE_URL + this.path + "?api_key=" + encode(apiKey);
    }

    // 2. Sobrecarga específica para intervalo de datas (ideal para NEO_FEED)
    public String montarUrl(String apiKey, LocalDate startDate, LocalDate endDate) {
        return montarUrl(apiKey, Map.of(
            "start_date", startDate.toString(),
            "end_date", endDate.toString()
        ));
    }

    // 3. Sobrecarga genérica para qualquer combinação de parâmetros
    public String montarUrl(String apiKey, Map<String, String> parametros) {
        StringJoiner query = new StringJoiner("&", "?", "");
        query.add("api_key=" + encode(apiKey));

        if (parametros != null) {
            parametros.forEach((chave, valor) -> {
                if (valor != null && !valor.isBlank()) {
                    query.add(encode(chave) + "=" + encode(valor));
                }
            });
        }

        return BASE_URL + this.path + query;
    }

    public String montarUrl(String apiKey, String id) {
        return BASE_URL + this.path + id + "?api_key=" + encode(apiKey);
    }

    private static String encode(String valor) {
        return URLEncoder.encode(valor, StandardCharsets.UTF_8);
    }
}
