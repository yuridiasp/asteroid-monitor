package br.edu.ifs.ads.logica.asteroidmonitor;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

import com.google.gson.Gson;

import br.edu.ifs.ads.logica.asteroidmonitor.model.AsteroideModel;
import br.edu.ifs.ads.logica.asteroidmonitor.model.Consulta;
import br.edu.ifs.ads.logica.asteroidmonitor.model.NasaEndpoint;
import br.edu.ifs.ads.logica.asteroidmonitor.model.NeoFeedResponse;

public class NasaApi {
    static void consultarDetalhes(Consulta consulta, String id, Scanner sc) {
        AsteroideModel asteroide = Asteroide.findAteroideByID(consulta, id);

        if(asteroide == null) {
            System.out.println("Asteroide não encontrado.");
        } else {
            List<AsteroideModel> foundList = new ArrayList<>();
            foundList.add(asteroide);
            System.out.println("==========================================");
            System.out.println("    Asteroid " + id + " encontrado:");
            Asteroide.exibirAsteroids(foundList);
        }
    }
    static void consultarDetalhesNEOLOOKUP(String API_KEY, String id) {
        Consulta consulta = new Consulta(NasaEndpoint.NEO_LOOKUP);
        consulta.addParams("asteroid_id", id);
        
        String url = NasaEndpoint.NEO_LOOKUP.montarUrl(API_KEY, id);

        String json = Utilidades.httpGetRequest(consulta, url);

        System.out.println(json);
    }
    static Consulta consultarPeriodo(Consulta currentConsulta, String API_KEY, LocalDate inicio, LocalDate fim) {
        Consulta consulta = new Consulta(NasaEndpoint.NEO_FEED);
        consulta.addParams("inicio", inicio.toString());
        consulta.addParams("fim", fim.toString());
        
        String url = consulta.getEndpoint().montarUrl(API_KEY, consulta.getParams());
        
        String jsonDaNasa = Utilidades.httpGetRequest(consulta, url);

        Gson gson = new Gson();
        NeoFeedResponse resposta = gson.fromJson(jsonDaNasa, NeoFeedResponse.class);

        if(!consulta.getSuccess())
            return currentConsulta;
        
        consulta.setResponse(resposta);

        return consulta;
    }
}
