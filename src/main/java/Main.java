import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.format.ResolverStyle;
import java.util.function.Function;

import com.google.gson.Gson;

import model.NasaEndpoint;
import model.NeoFeedResponse;

public class Main {
    public static void main(String[] args) {
        final String API_KEY = System.getenv("NASA_API_KEY");
        final LocalDate START_DATE = LocalDate.of(2026, 12, 10);
        final LocalDate END_DATE = LocalDate.of(2026, 12, 12);
        NeoFeedResponse result = consultarPeriodo(API_KEY, START_DATE, END_DATE);

        System.out.println(result);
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

    // NasaApi.java
    //static JsonObject consultarDetalhes(String id);
    static NeoFeedResponse consultarPeriodo(String API_KEY, LocalDate inicio, LocalDate fim) {
        String query = NasaEndpoint.NEO_FEED.montarUrl(API_KEY, inicio, fim);
        
        String jsonDaNasa = httpRequest(query);

        Gson gson = new Gson();
        NeoFeedResponse resposta = gson.fromJson(jsonDaNasa, NeoFeedResponse.class);

        return resposta;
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
    static boolean validarData(String data) {
        DateTimeFormatter formatter = DateTimeFormatter
            .ofPattern("dd/MM/uuuu")
            .withResolverStyle(ResolverStyle.STRICT);

        try {
            LocalDate.parse(data, formatter);
            return true;
        } catch (DateTimeParseException e) {
            return false;
        }
    }
    static boolean validarPeriodo(LocalDate inicio, LocalDate fim) {
        LocalDate hoje = LocalDate.now();

        return inicio != null
            && fim != null
            && !inicio.isAfter(fim)
            && !fim.isAfter(hoje);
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

