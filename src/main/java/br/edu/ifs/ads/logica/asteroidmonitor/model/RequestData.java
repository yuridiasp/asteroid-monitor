package br.edu.ifs.ads.logica.asteroidmonitor.model;

import java.time.LocalDateTime;

import br.edu.ifs.ads.logica.asteroidmonitor.utils.RequestStatus;

public class RequestData {
    private NasaEndpoint endpoint;
    private LocalDateTime instante;
    private Integer statusCode;
    private double latenciaMs;
    private boolean sucesso;
    private RequestStatus requestStatus;
    private String response;
    private String query;

    RequestData() {
        this.instante = LocalDateTime.now();
    }

    // SETTERS
    public void setEndpoint(NasaEndpoint endpoint) {
        this.endpoint = endpoint;
    }
    public void setResponse(String response) {
        this.response = response;
    }
    public void setLatenciaMs(double latenciaMs) {
        this.latenciaMs = latenciaMs;
    }
    public void setStatusCode(Integer statusCode) {
        this.statusCode = statusCode;
    }
    public void setSucesso(boolean sucesso) {
        this.sucesso = sucesso;
    }
    public void setRequestStatus(RequestStatus requestStatus) {
        this.requestStatus = requestStatus;
    }
    public void setQuery(String query) {
        this.query = query.replaceAll("([?&]api_key=)[^&]*", "$1***");
    }

    // GETTERS
    public NasaEndpoint getEndpoint() {
        return endpoint;
    }
    public LocalDateTime getInstante() {
        return instante;
    }
    public double getLatenciaMs() {
        return latenciaMs;
    }
    public Integer getStatusCode() {
        return statusCode;
    }
    public RequestStatus getRequestStatus() {
        return requestStatus;
    }
    public boolean getSucesso() {
        return sucesso;
    }
    public String getResponse() {
        return response;
    }
    public String getQuery() {
        return query;
    }
}
