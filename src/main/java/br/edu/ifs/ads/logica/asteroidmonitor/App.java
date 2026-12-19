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
import java.util.function.Function;

import com.google.gson.Gson;

import br.edu.ifs.ads.logica.asteroidmonitor.model.Aproximacao;
import br.edu.ifs.ads.logica.asteroidmonitor.model.Asteroide;
import br.edu.ifs.ads.logica.asteroidmonitor.model.NasaEndpoint;
import br.edu.ifs.ads.logica.asteroidmonitor.model.NeoFeedResponse;

public class App {
    public static void main(String[] args) {
        /* final String API_KEY = System.getenv("NASA_API_KEY");
        final LocalDate START_DATE = LocalDate.of(2026, 12, 10);
        final LocalDate END_DATE = LocalDate.of(2026, 12, 12); */
        //NeoFeedResponse response = CriarJSONFicticio();
        //exibirAsteroid(response);
        System.out.println(validarPeriodo("abc", "15/12/2026"));
    }

    static NeoFeedResponse CriarJSONFicticio() {
        String json = "{\"element_count\": 1,\"near_earth_objects\": {\"2026-12-12\": [{\"id\": \"123456\",\"name\": \"Objeto de teste\",\"absolute_magnitude_h\": 22.0,\"estimated_diameter\": {\"meters\": {\"estimated_diameter_min\": 100.0,\"estimated_diameter_max\": 200.0}},\"is_potentially_hazardous_asteroid\": false,\"close_approach_data\": [{\"close_approach_date\": \"2026-12-12\",\"relative_velocity\": {\"kilometers_per_hour\": \"42000.0\" },\"miss_distance\": {\"kilometers\": \"3500000.0\" },\"orbiting_body\": \"Earth\"}]}]}}";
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
        System.out.println("01 - Consultar asteroides por período");
        System.out.println("02 - Listar asteroides encontrados");
        System.out.println("03 - Consultar detalhes de um asteroide");
        System.out.println("04 - Listar asteroides potencialmente perigosos");
        System.out.println("05 - Rankings de asteroides");
        System.out.println("06 - Comparar asteroides");
        System.out.println("07 - Relatório estatístico");
        System.out.println("08 - Desempenho da API");
        System.out.println("00 - Encerrar aplicação");
        System.out.println("");
        System.out.println("============================================");
        System.out.println("Selecione uma opção: ");
    }

    // NasaApi
    //static JsonObject consultarDetalhes(String id);
    static NeoFeedResponse consultarPeriodo(String API_KEY, LocalDate inicio, LocalDate fim) {
        String query = NasaEndpoint.NEO_FEED.montarUrl(API_KEY, inicio, fim);
        
        String jsonDaNasa = httpRequest(query);

        Gson gson = new Gson();
        NeoFeedResponse resposta = gson.fromJson(jsonDaNasa, NeoFeedResponse.class);

        return resposta;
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
    static double calculaLatencia(String query, Function<String, String> httpRequest) {
        long inicio = System.nanoTime();
        double latenciaMs = 0;
        try {
            String result = httpRequest(query);
            System.out.println(result);
        } catch (Exception e) {
            System.out.println("Houve um erro: " + e);
        } finally {
            latenciaMs = (System.nanoTime() - inicio) / 1_000_000.0;
        }
        return latenciaMs;
    }

    static LocalDate converterStringToDate(String data) {
        DateTimeFormatter formatter = DateTimeFormatter
            .ofPattern("dd/MM/uuuu")
            .withResolverStyle(ResolverStyle.STRICT);

        try {
            return LocalDate.parse(data, formatter);
        } catch (DateTimeParseException e) {
            return null;
        }
    }
    public static boolean validarPeriodo(String inicio, String fim) {
        LocalDate inicioLocalDate = converterStringToDate(inicio);
        LocalDate fimLocalDate = converterStringToDate(fim);
        
        return validarPeriodo(inicioLocalDate, fimLocalDate);
    }
    static boolean validarPeriodo(LocalDate inicio, LocalDate fim) {
        if(inicio == null) {
            System.out.println("Data de início do período inválida");
            return false;
        }
        if(fim == null) {
            System.out.println("Data de fim do período inválida");
            return false;
        }
        
        if (fim.isAfter(LocalDate.now())) {
            System.out.println("Data fim não pode posterior a data de hoje");
            return false;
        }

        final int janelaBusca = 7;
        long diferencaEntreDatas = ChronoUnit.DAYS.between(inicio, fim);
        
        if(diferencaEntreDatas > janelaBusca) {
            System.out.println("Período informado é superior ao limite de " + janelaBusca + " dias entre as datas.");
            return false;
        }

        if(diferencaEntreDatas < 0) {
            System.out.println("Data de início não pode ser posterior à data de fim do período.");
            return false;
        }

        return true;
    }
    static String httpRequest(String query) {
        String url = query;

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

            // 4. Verifica o código de status (200 = Sucesso)
            if (response.statusCode() == 200) {                
                return response.body();
            } else {
                System.out.println("Erro na consulta à API. Código HTTP: " + response.statusCode());
                return null;
            }

        } catch (Exception e) {
            System.out.println("Falha ao conectar na API: " + e.getMessage());
            return null;
        }
    }
}

