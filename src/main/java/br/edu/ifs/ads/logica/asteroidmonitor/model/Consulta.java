package br.edu.ifs.ads.logica.asteroidmonitor.model;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.Map;

import br.edu.ifs.ads.logica.asteroidmonitor.Utilidades;

public class Consulta {
    private Map<String, String> params = new HashMap<>();
    private final RequestData request;

    public Consulta() {
        this.request = new RequestData();
    }

    public void setEndpoint(NasaEndpoint endpoint) {
        this.request.setEndpoint(endpoint);
    }
    public void setHttpCode(int httpCode) {
        this.request.setStatusCode(httpCode);
    }

    public void setLatencia(double latencia) {
        this.request.setLatenciaMs(latencia);
    }

    public void setSuccess(boolean success) {
        this.request.setSucesso(success);
    }

    public void setResponse(String response) {
        this.request.setResponse(response);
    }
    public RequestData getRequest() {
        return request;
    }
    public String getPeriodo() {
        return String.format("%s | %s", Utilidades.converterDateToString(Utilidades.converterStringToDate(this.getParams().get("inicio"), "uuuu-MM-dd")), Utilidades.converterDateToString(Utilidades.converterStringToDate(this.getParams().get("fim"), "uuuu-MM-dd")));
    }

    public NasaEndpoint getEndpoint() {
        return this.request.getEndpoint();
    }

    public int getHttpCode() {
        return this.request.getStatusCode();
    }

    public LocalDateTime getInstante() {
        return this.request.getInstante();
    }

    public double getLatencia() {
        return this.request.getLatenciaMs();
    }

    public Map<String, String> getParams() {
        return this.params;
    }

    public String getResponse() {
        return this.request.getResponse();
    }

    public boolean getSuccess() {
        return this.request.getSucesso();
    }

    public void addParams(String K, String V) {
        this.params.put(K, V);
    }

    public String toStringFEED() {
        DateTimeFormatter fmt = DateTimeFormatter.ofPattern("dd/MM/yyyy");
        String dataFormatada = (request.getInstante() != null) ? request.getInstante().format(fmt) : "N/A";
        String statusTexto = this.request.getSucesso() ? "SUCESSO" : "FALHA";

        // Limita o tamanho da resposta para não inundar o console
        String resumoResposta = "Vazio";
        if (this.getResponse() != null) {
            NeoFeedResponse response = NeoFeedResponse.neoFeedStringParse(this.getResponse());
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
            Caminho  : %s
            Data     : %s
            Status   : %d (%s)
            Latência : %.2f ms
            Params   : %s
            Resposta : %s
            ========================================""",
            statusTexto,
            this.request.getEndpoint() != null ? this.request.getEndpoint().getName() : "Não informado",
            this.request.getEndpoint() != null ? this.request.getEndpoint().getPath() : "Não informado",
            dataFormatada,
            this.request.getStatusCode(),
            statusTexto,
            this.request.getLatenciaMs(),
            params.isEmpty() ? "Nenhum" : params,
            resumoResposta
        );
    }

    public String toStringBrowse() {
        DateTimeFormatter fmt = DateTimeFormatter.ofPattern("dd/MM/yyyy");
        String dataFormatada = (request.getInstante() != null) ? request.getInstante().format(fmt) : "N/A";
        String statusTexto = this.request.getSucesso() ? "SUCESSO" : "FALHA";

        // Limita o tamanho da resposta para não inundar o console
        String resumoResposta = "Vazio";
        if (this.getResponse() != null) {
            NeoBrowseResponse response = NeoBrowseResponse.neoBrowseStringParse(this.getResponse());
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
            this.request.getEndpoint() != null ? this.request.getEndpoint().getPath() : "Não informado",
            dataFormatada,
            this.request.getStatusCode(),
            statusTexto,
            this.request.getLatenciaMs(),
            params.isEmpty() ? "Nenhum" : params,
            resumoResposta
        );
    }

    public String toStringLOOKUP() {
        DateTimeFormatter fmt = DateTimeFormatter.ofPattern("dd/MM/yyyy");
        String dataFormatada = (request.getInstante() != null) ? request.getInstante().format(fmt) : "N/A";
        String statusTexto = this.request.getSucesso() ? "SUCESSO" : "FALHA";

        // Limita o tamanho da resposta para não inundar o console
        String resumoResposta = "Vazio";
        if (this.getResponse() != null) {
            NeoLookupResponse response = NeoLookupResponse.neoLookupStringParse(this.getResponse());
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
            this.request.getEndpoint() != null ? this.request.getEndpoint().getPath() : "Não informado",
            dataFormatada,
            this.request.getStatusCode(),
            statusTexto,
            this.request.getLatenciaMs(),
            params.isEmpty() ? "Nenhum" : params,
            resumoResposta
        );
    }

    @Override
    public String toString() {
        if(this.getEndpoint() == NasaEndpoint.NEO_FEED)
            return toStringFEED();
        if(this.getEndpoint() == NasaEndpoint.NEO_BROWSE)
            return toStringBrowse();
        if(this.getEndpoint() == NasaEndpoint.NEO_LOOKUP)
            return toStringLOOKUP();
        else
            return "Método toString não implementado para o endpoint solicitado.";
    }
}
