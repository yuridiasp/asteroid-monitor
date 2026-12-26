package br.edu.ifs.ads.logica.asteroidmonitor;

import java.time.LocalDate;
import java.util.List;

import br.edu.ifs.ads.logica.asteroidmonitor.model.Consulta;
import br.edu.ifs.ads.logica.asteroidmonitor.model.NasaEndpoint;
import br.edu.ifs.ads.logica.asteroidmonitor.model.RequestData;

public class NasaApi {
    public static Consulta consultarDetalhes(List<RequestData> requests, String API_KEY, String id) {
        Consulta consulta = new Consulta();
        consulta.setEndpoint(NasaEndpoint.NEO_LOOKUP);
        requests.add(consulta.getRequest());
        consulta.addParams("asteroid_id", id);
        
        String url = NasaEndpoint.NEO_LOOKUP.montarUrl(API_KEY, id);

        return executarConsulta(consulta, url);
    }
    public static Consulta consultarPeriodo(List<RequestData> requests, String API_KEY, LocalDate inicio, LocalDate fim) {
        Consulta consulta = new Consulta();
        consulta.setEndpoint(NasaEndpoint.NEO_FEED);
        requests.add(consulta.getRequest());
        consulta.addParams("inicio", inicio.toString());
        consulta.addParams("fim", fim.toString());
        
        String url = consulta.getEndpoint().montarUrl(API_KEY, consulta.getParams());
        
        return executarConsulta(consulta, url);
    }
    public static Consulta navegarConjuntoGeralAsteroides(List<RequestData> requests, String API_KEY) {
        Consulta consulta = new Consulta();
        consulta.setEndpoint(NasaEndpoint.NEO_BROWSE);
        requests.add(consulta.getRequest());
        String url = consulta.getEndpoint().montarUrl(API_KEY);

        return executarConsulta(consulta, url);
    }
    private static Consulta executarConsulta(Consulta consulta, String url) {
        String json = Utilidades.httpGetRequest(consulta, url);

        if(!consulta.getSuccess())
            return null;
        
        consulta.getRequest().setResponse(json);

        return consulta;
    }
}
