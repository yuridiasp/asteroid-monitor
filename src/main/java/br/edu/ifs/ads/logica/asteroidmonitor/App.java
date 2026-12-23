package br.edu.ifs.ads.logica.asteroidmonitor;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.format.ResolverStyle;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Scanner;

import com.google.gson.Gson;

import br.edu.ifs.ads.logica.asteroidmonitor.model.Aproximacao;
import br.edu.ifs.ads.logica.asteroidmonitor.model.Asteroide;
import br.edu.ifs.ads.logica.asteroidmonitor.model.Consulta;
import br.edu.ifs.ads.logica.asteroidmonitor.model.NasaEndpoint;
import br.edu.ifs.ads.logica.asteroidmonitor.model.NeoFeedResponse;

public class App {
    public static void main(String[] args) {
        final int janelaBusca = 7;
        final String API_KEY = System.getenv("NASA_API_KEY");
        int option;
        Scanner leia = new Scanner(System.in);

        do {
            exibirMenu();
            option = leia.nextInt();
            switch (option) {
                case 1:
                    System.out.println("1 - Consultar asteroides por período");
                    break;
                case 2:
                    System.out.println("2 - Listar asteroides encontrados");
                    
                    break;
                case 3:
                    System.out.println("3 - Consultar detalhes de um asteroide");
                    
                    break;
                case 4:
                    System.out.println("4 - Listar asteroides potencialmente perigosos");
                    
                    break;
                case 5:
                    System.out.println("5 - Rankings de asteroides");
                    
                    break;
                case 6:
                    System.out.println("6 - Comparar asteroides");
                    
                    break;
                case 7:
                    System.out.println("7 - Relatório estatístico");
                    
                    break;
                case 8:
                    System.out.println("8 - Desempenho da API");
                    
                    break;
                default:
                    System.out.println("Opção inválida!");
                    break;
            }
        } while(option != 0);
        
        leia.close();

        System.out.println("===================[ FIM ]==================");
        /* try {
            final String START_DATE = "12/12/2026";
            final String END_DATE = "12/12/2026";
            boolean isValidPeriod = validarPeriodo(START_DATE, END_DATE, janelaBusca);
            
            if (isValidPeriod) {
                Consulta consulta = consultarPeriodo(API_KEY, converterStringToDate(START_DATE), converterStringToDate(END_DATE));
                //exibirAsteroid(consulta.getResponse());
                System.out.println(consulta.toString());
            }
        } catch (Exception e) {
            System.out.println(e);
        } */
    }

    static NeoFeedResponse RetornaJSONFicticio() {
        final String json = "{\"element_count\": 1,\"near_earth_objects\": {\"2026-12-12\": [{\"id\": \"123456\",\"name\": \"Objeto de teste\",\"absolute_magnitude_h\": 22.0,\"estimated_diameter\": {\"kilometers\": {\"estimated_diameter_min\": 0.1,\"estimated_diameter_max\": 0.2},\"meters\": {\"estimated_diameter_min\": 100.0,\"estimated_diameter_max\": 200.0},\"miles\": {\"estimated_diameter_min\": 0.0621371,\"estimated_diameter_max\": 0.1242742},\"feet\": {\"estimated_diameter_min\": 328.084,\"estimated_diameter_max\": 656.168}},\"is_potentially_hazardous_asteroid\": false,\"close_approach_data\": [{\"close_approach_date\": \"2026-12-12\",\"relative_velocity\": {\"kilometers_per_second\": \"11.6666667\",\"kilometers_per_hour\": \"42000.0\",\"miles_per_hour\": \"26097.59\"},\"miss_distance\": {\"astronomical\": \"0.023396\",\"lunar\": \"9.10104\",\"kilometers\": \"3500000.0\",\"miles\": \"2174799.1\"},\"orbiting_body\": \"Earth\"}]}]}}";
        Gson gson = new Gson();
        NeoFeedResponse jsonResult = gson.fromJson(json, NeoFeedResponse.class);
        
        return jsonResult;
    }

    // MENU
    static void exibirMenu() {
        System.out.println("============================================");
        System.out.println("ASTEROID MONITOR");
        System.out.println("Near Earth Objects Monitoring System");
        System.out.println("============================================");
        System.out.println("");
        System.out.println("[ONLINE] Serviço NASA NeoWs conectado");
        System.out.println("");
        System.out.println("");
        System.out.println("1 - Consultar asteroides por período");
        System.out.println("2 - Listar asteroides encontrados");
        System.out.println("3 - Consultar detalhes de um asteroide");
        System.out.println("4 - Listar asteroides potencialmente perigosos");
        System.out.println("5 - Rankings de asteroides");
        System.out.println("6 - Comparar asteroides");
        System.out.println("7 - Relatório estatístico");
        System.out.println("8 - Desempenho da API");
        System.out.println("0 - Encerrar aplicação");
        System.out.println("");
        System.out.println("============================================");
        System.out.println("Selecione uma opção: ");
    }

    // NasaApi
    //static JsonObject consultarDetalhes(String id);
    static Consulta consultarPeriodo(String API_KEY, LocalDate inicio, LocalDate fim) {
        Consulta consulta = new Consulta(NasaEndpoint.NEO_FEED);
        consulta.addParams("inicio", inicio.toString());
        consulta.addParams("fim", fim.toString());
        
        String url = consulta.getEndpoint().montarUrl(API_KEY, consulta.getParams());
        
        String jsonDaNasa = httpGetRequest(consulta, url);

        Gson gson = new Gson();
        NeoFeedResponse resposta = gson.fromJson(jsonDaNasa, NeoFeedResponse.class);
        consulta.setResponse(resposta);

        return consulta;
    }

    // UI
        // exibir o ID, o nome, o diâmetro, a velocidade, a distância e a classificação de perigo
    static void exibirAsteroid(NeoFeedResponse response) {
        List<Asteroide> todosAsteroides = response.asteroidesPorData()
            .values()
            .stream()
            .flatMap(List::stream)
            .toList();

        for (int i = 0; i < todosAsteroides.size(); i++) {
            Asteroide asteroide = todosAsteroides.get(i);
            System.out.println("=============[ " + asteroide.nome()  + " ]=============");
            System.out.println("ID: " + asteroide.id());
            System.out.println("Diametro mínimo (m): " + asteroide.diametro().metros().minimo());
            System.out.println("Diametro máximo (m): " + asteroide.diametro().metros().maximo());
            System.out.println("Perigoso: " + asteroide.perigoso());
            
            // Listar aproximações
            List<Aproximacao> aproximacoes = asteroide.aproximacoes();
            if (aproximacoes.size() > 0) {
                System.out.println("=============[ Aproximações ]=============");
            }
            for (int j = 0; j < aproximacoes.size(); j++) {
                System.out.println("Data (yyyy-mm-dd): " + aproximacoes.get(j).data());
                System.out.println("Velocidade (km/h): " + aproximacoes.get(j).velocidade().kmPorHora());
                System.out.println("Distância (km): " + aproximacoes.get(j).distancia().quilometros());
                if (j < aproximacoes.size() - 1) {
                    System.out.println("---");
                }
            }
            System.out.println("=============[ Fim Asteroide ]=============");
        }
    }

    /*// Asteroides
    static List<Aproximacao> interpretarFeed(JsonObject json, LocalDate inicio, LocalDate fim);
    static List<Aproximacao> filtrarPerigosos(List<Aproximacao> dados);
    static List<Aproximacao> ordenarPorVelocidade(List<Aproximacao> dados);
    static List<Aproximacao> ordenarPorDistancia(List<Aproximacao> dados);
    static List<Asteroide> ordenarPorDiametro(List<Asteroide> dados);

    // Estatisticas
    static void exibirRelatorio(Consulta consulta);
    static void comparar(Aproximacao a, Aproximacao b);

    // Desempenho
    static void registrar(TentativaHttp tentativa);
    static void exibirMetricas(); */

    // Utilidades
    public static LocalDate converterStringToDate(String data) {
        DateTimeFormatter formatter = DateTimeFormatter
            .ofPattern("dd/MM/uuuu")
            .withResolverStyle(ResolverStyle.STRICT);

        try {
            return LocalDate.parse(data, formatter);
        } catch (DateTimeParseException e) {
            return null;
        }
    }
    public static boolean validarPeriodo(String inicio, String fim, int janelaBusca) {
        LocalDate inicioLocalDate = converterStringToDate(inicio);
        LocalDate fimLocalDate = converterStringToDate(fim);
        
        return validarPeriodo(inicioLocalDate, fimLocalDate, janelaBusca);
    }
    public static boolean validarPeriodo(LocalDate inicio, LocalDate fim, int janelaBusca) {
        if(inicio == null)
            throw new IllegalArgumentException("Data de início do período inválida");
        if(fim == null)
            throw new IllegalArgumentException("Data de fim do período inválida");
        if (fim.isBefore(inicio))
            throw new IllegalArgumentException("Data de início não pode ser posterior à data de fim do período.");
        if (fim.isAfter(LocalDate.now()))
            throw new IllegalArgumentException("Data de fim não pode ser posterior à data de hoje.");

        long diferencaEntreDatas = ChronoUnit.DAYS.between(inicio, fim);

        return diferencaEntreDatas < janelaBusca;
    }
    public static String httpGetRequest(Consulta consulta, String url) {
        long inicio = System.nanoTime();
        double latenciaMs = 0;
        String result = null;
        consulta.setSuccess(false);

        try {
            // 1. Cria o cliente HTTP
            HttpClient client = HttpClient.newHttpClient();

            // 2. Monta a requisição (GET)
            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(url))
                    .GET()
                    .build();

            // 3. Envia a requisição e recebe a resposta como String (JSON)
            HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());

            consulta.setHttpCode(response.statusCode());

            // 4. Verifica o código de status (200 = Sucesso)
            if (response.statusCode() == 200) {
                consulta.setSuccess(true);
                result = response.body();
            } else {
                System.out.println("Erro na consulta à API. Código HTTP: " + response.statusCode());
            }

        } catch (Exception e) {
            System.out.println("Falha ao conectar na API: " + e.getMessage());
        } finally {
            latenciaMs = (System.nanoTime() - inicio) / 1_000_000.0;
        }

        consulta.setLatencia(latenciaMs);

        return result;
    }
}

