package br.edu.ifs.ads.logica.asteroidmonitor;

import java.time.LocalDate;
import java.util.List;
import java.util.Scanner;

import br.edu.ifs.ads.logica.asteroidmonitor.model.Consulta;
import br.edu.ifs.ads.logica.asteroidmonitor.model.NasaEndpoint;
import br.edu.ifs.ads.logica.asteroidmonitor.model.RequestData;

public class NasaApi {
    public static Consulta consultarDetalhes(List<RequestData> requests, String API_KEY, String id, Scanner sc) {
        Consulta consulta = new Consulta();
        consulta.setEndpoint(NasaEndpoint.NEO_LOOKUP);
        requests.add(consulta.getRequest());
        consulta.addParams("asteroid_id", id);
        
        String url = NasaEndpoint.NEO_LOOKUP.montarUrl(API_KEY, id);

        return executarConsulta(consulta, url, sc);
    }
    public static Consulta consultarPeriodo(List<RequestData> requests, String API_KEY, LocalDate inicio, LocalDate fim, Scanner sc) {
        Consulta consulta = new Consulta();
        consulta.setEndpoint(NasaEndpoint.NEO_FEED);
        requests.add(consulta.getRequest());
        consulta.addParams("inicio", inicio.toString());
        consulta.addParams("fim", fim.toString());
        
        String url = consulta.getEndpoint().montarUrl(API_KEY, consulta.getParams());
        
        return executarConsulta(consulta, url, sc);
    }
    public static Consulta navegarConjuntoGeralAsteroides(List<RequestData> requests, String API_KEY, Scanner sc) {
        Consulta consulta = new Consulta();
        consulta.setEndpoint(NasaEndpoint.NEO_BROWSE);
        requests.add(consulta.getRequest());
        String url = consulta.getEndpoint().montarUrl(API_KEY);

        return executarConsulta(consulta, url, sc);
    }
    private static Consulta executarConsulta(Consulta consulta, String url, Scanner sc) {
        String json = Utilidades.httpGetRequest(consulta, url);
        
        if(!consulta.getSuccess())
            return null;
        
        consulta.getRequest().setResponse(json);
        
        Utilidades.limpaTela();
        System.out.println(consulta.toString());
        Utilidades.aguardarEnter(sc);

        return consulta;
    }
    public static Consulta healthCheck(List<RequestData> requests, String API_KEY) {
        final String asteoideId = "2000433";
        Consulta consulta = new Consulta();
        consulta.setEndpoint(NasaEndpoint.NEO_LOOKUP);
        requests.add(consulta.getRequest());
        consulta.addParams("asteroid_id", asteoideId);
        String url = NasaEndpoint.NEO_LOOKUP.montarUrl(API_KEY, asteoideId);
        System.out.println("Verificando conexão com API da NASA...");
        String json = Utilidades.httpGetRequest(consulta, url);
        consulta.getRequest().setResponse(json);
        return consulta;
    }
}
