package br.edu.ifs.ads.logica.asteroidmonitor.model;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.Map;

public class Consulta {
    private boolean success;
    private int httpCode;
    private double latencia;
    private Map<String, String> params = new HashMap<>();
    private LocalDate instante;
    private NeoFeedResponse response;
    private NasaEndpoint endpoint;

    public Consulta(NasaEndpoint endpoint) {
        this.endpoint = endpoint;
        this.instante = LocalDate.now();
    }

    public void setHttpCode(int httpCode) {
        this.httpCode = httpCode;
    }

    public void setLatencia(double latencia) {
        this.latencia = latencia;
    }

    public void setSuccess(boolean success) {
        this.success = success;
    }

    public void setResponse(NeoFeedResponse response) {
        this.response = response;
    }

    public String getPeriodo() {
        return String.format("%s | %s", this.getParams().get("inicio"), this.getParams().get("fim"));
    }

    public NasaEndpoint getEndpoint() {
        return endpoint;
    }

    public int getHttpCode() {
        return httpCode;
    }

    public LocalDate getInstante() {
        return instante;
    }

    public double getLatencia() {
        return latencia;
    }

    public Map<String, String> getParams() {
        return params;
    }

    public NeoFeedResponse getResponse() {
        return response;
    }

    public boolean getSuccess() {
        return this.success;
    }

    public void addParams(String K, String V) {
        this.params.put(K, V);
    }

    @Override
    public String toString() {
        DateTimeFormatter fmt = DateTimeFormatter.ofPattern("dd/MM/yyyy");
        String dataFormatada = (instante != null) ? instante.format(fmt) : "N/A";
        String statusTexto = success ? "SUCESSO" : "FALHA";

        // Limita o tamanho da resposta para não inundar o console
        String resumoResposta = "Vazio";
        if (response != null) {
            String limpa = response.toString().replaceAll("\\s+", " ").trim();
            resumoResposta = (limpa.length() > 200)
                    ? limpa.substring(0, 200) + "... [truncado]"
                    : limpa;
        }

        return String.format(
            """
            ========================================
            CONSULTA HTTP [%s]
            ----------------------------------------
            Endpoint : %s
            Data     : %s
            Status   : %d (%s)
            Latência : %.2f ms
            Params   : %s
            Resposta : %s
            ========================================""",
            statusTexto,
            endpoint != null ? endpoint : "Não informado",
            dataFormatada,
            httpCode,
            statusTexto,
            latencia,
            params.isEmpty() ? "Nenhum" : params,
            resumoResposta
        );
    }
}
