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
        int option = -1;
        Scanner leia = new Scanner(System.in);
        Consulta consulta = null;
        do {
            try {
                limpaTela();
                exibirMenu(consulta);
                String entrada = leia.nextLine().trim();
                option = Integer.parseInt(entrada);
                boolean forceClose = false;
                switch (option) {
                    case 1:
                        limpaTela();
                        boolean isInvalidPeriod = true;
                        do {
                            LocalDate START_DATE = null, END_DATE = null;
                            START_DATE = LerData("Informe a data inicial de busca no formato DD/MM/YYYY:", leia);
        
                            if (START_DATE == null)
                                forceClose = true;
                            
                            if(!forceClose) {
                                END_DATE = LerData("Informe a data final de busca no formato DD/MM/YYYY:", leia);
                                
                                if (END_DATE == null)
                                    forceClose = true;
        
                                if(!forceClose) {
                                    isInvalidPeriod = !validarPeriodo(START_DATE, END_DATE, janelaBusca);
                                    System.out.println("Realizando busca... Favor aguarde!");
                                    consulta = consultarPeriodo(consulta, API_KEY, START_DATE, END_DATE);
                                }
                            }
                        } while (isInvalidPeriod && !forceClose);
                        if (consulta != null) {
                            limpaTela();
                            System.out.println(consulta.toString());;
                            aguardarEnter(leia);
                        }
                        break;
                    case 2:
                        limpaTela();
                        if(consulta == null) {
                            System.out.println("A consulta de asteroides está vazia. Faça uma primeira consulta através da opção 1!");
                        } else {
                            exibirAsteroid(consulta.getResponse());
                        }
                        aguardarEnter(leia);
                        break;
                    case 3:
                        limpaTela();
                        System.out.println("3 - Consultar detalhes de um asteroide");
                        aguardarEnter(leia);
                        break;
                    case 4:
                        limpaTela();
                        System.out.println("4 - Listar asteroides potencialmente perigosos");
                        aguardarEnter(leia);
                        break;
                    case 5:
                        limpaTela();
                        System.out.println("5 - Rankings de asteroides");
                        aguardarEnter(leia);
                        break;
                    case 6:
                        limpaTela();
                        System.out.println("6 - Comparar asteroides");
                        aguardarEnter(leia);
                        break;
                    case 7:
                        limpaTela();
                        System.out.println("7 - Relatório estatístico");
                        aguardarEnter(leia);
                        break;
                    case 8:
                        limpaTela();
                        System.out.println("8 - Desempenho da API");
                        aguardarEnter(leia);
                        break;
                    case 9:
                        limpaTela();
                        System.out.println("9 - Comparar dimensoes");
                        aguardarEnter(leia);
                        break;
                    case 10:
                        limpaTela();
                        System.out.println("10 - Historico de aproximacoes");
                        aguardarEnter(leia);
                        break;
                    case 0:
                        limpaTela();
                        System.out.println("===================[ FIM ]==================");
                        break;
                    default:
                        limpaTela();
                        System.out.println("Opção inválida!");
                        aguardarEnter(leia);
                        break;
                }
            } catch (Exception e) {
                limpaTela();
                System.out.println("Opção inválida! Digite apenas o número.");
                aguardarEnter(leia);
                limpaTela();
            }
        } while(option != 0);
        
        leia.close();
    }

    static NeoFeedResponse RetornaJSONFicticio() {
        final String json = "{\"element_count\": 1,\"near_earth_objects\": {\"2026-12-12\": [{\"id\": \"123456\",\"name\": \"Objeto de teste\",\"absolute_magnitude_h\": 22.0,\"estimated_diameter\": {\"kilometers\": {\"estimated_diameter_min\": 0.1,\"estimated_diameter_max\": 0.2},\"meters\": {\"estimated_diameter_min\": 100.0,\"estimated_diameter_max\": 200.0},\"miles\": {\"estimated_diameter_min\": 0.0621371,\"estimated_diameter_max\": 0.1242742},\"feet\": {\"estimated_diameter_min\": 328.084,\"estimated_diameter_max\": 656.168}},\"is_potentially_hazardous_asteroid\": false,\"close_approach_data\": [{\"close_approach_date\": \"2026-12-12\",\"relative_velocity\": {\"kilometers_per_second\": \"11.6666667\",\"kilometers_per_hour\": \"42000.0\",\"miles_per_hour\": \"26097.59\"},\"miss_distance\": {\"astronomical\": \"0.023396\",\"lunar\": \"9.10104\",\"kilometers\": \"3500000.0\",\"miles\": \"2174799.1\"},\"orbiting_body\": \"Earth\"}]}]}}";
        Gson gson = new Gson();
        NeoFeedResponse jsonResult = gson.fromJson(json, NeoFeedResponse.class);
        
        return jsonResult;
    }

    // MENU
    static void exibirMenu(Consulta consulta) {
        System.out.println("============================================");
        System.out.println("ASTEROID MONITOR");
        System.out.println("Near Earth Objects Monitoring System");
        System.out.println("============================================");
        System.out.println("");
        System.out.println("[ONLINE] Serviço NASA NeoWs conectado");
        System.out.println("");
        
        if(consulta == null) 
            System.out.println("[CONSULTA]: Vazio");
        else
            System.out.println("[CONSULTA]: " + consulta.getResponse().totalElementos() + " elemento(s) encontrados.");
        
        System.out.println("");
        System.out.println("1 - Consultar asteroides por período");
        System.out.println("2 - Listar asteroides encontrados");
        System.out.println("3 - Consultar detalhes de um asteroide");
        System.out.println("4 - Listar asteroides potencialmente perigosos");
        System.out.println("5 - Rankings de asteroides");
        System.out.println("6 - Comparar asteroides");
        System.out.println("7 - Relatório estatístico");
        System.out.println("8 - Desempenho da API");
        System.out.println("9 - Comparar dimensoes");
        System.out.println("10 - Historico de aproximacoes");
        System.out.println("0 - Encerrar aplicação");
        System.out.println("");
        System.out.println("============================================");
        System.out.println("Selecione uma opção: ");
    }

    // NasaApi
    //static JsonObject consultarDetalhes(String id);
    static Consulta consultarPeriodo(Consulta currentConsulta, String API_KEY, LocalDate inicio, LocalDate fim) {
        Consulta consulta = new Consulta(NasaEndpoint.NEO_FEED);
        consulta.addParams("inicio", inicio.toString());
        consulta.addParams("fim", fim.toString());
        
        String url = consulta.getEndpoint().montarUrl(API_KEY, consulta.getParams());
        
        String jsonDaNasa = httpGetRequest(consulta, url);

        Gson gson = new Gson();
        NeoFeedResponse resposta = gson.fromJson(jsonDaNasa, NeoFeedResponse.class);

        if(!consulta.getSuccess())
            return currentConsulta;
        
        consulta.setResponse(resposta);

        return consulta;
    }

    // UI
        // exibir o ID, o nome, o diâmetro, a velocidade, a distância e a classificação de perigo
    static void exibirAsteroid(NeoFeedResponse response) {
        DateTimeFormatter formatter = DateTimeFormatter
            .ofPattern("dd/MM/uuuu")
            .withResolverStyle(ResolverStyle.STRICT);
        List<Asteroide> todosAsteroides = response.asteroidesPorData()
            .values()
            .stream()
            .flatMap(List::stream)
            .toList();

        for (int i = 0; i < todosAsteroides.size(); i++) {
            Asteroide asteroide = todosAsteroides.get(i);
            double diametro = (asteroide.diametro() != null) ? (asteroide.diametro().quilometros().minimo() + asteroide.diametro().quilometros().maximo()) / 2 : 0.0;
            String classificacao = asteroide.perigoso() ? "Potencialmente Perigoso" : "Seguro";

            if(i == 0)
                System.out.println("==========================================");
            System.out.println(String.format("ID: %s | Nome: %s\n", asteroide.id(), asteroide.nome()));
            System.out.println(String.format("Diâmetro Médio: %.2f km\n", diametro));
            System.out.println(String.format("Classificação: %s\n", classificacao));
            
            // Listar aproximações
            List<Aproximacao> aproximacoes = asteroide.aproximacoes();
            if (aproximacoes.size() == 0)
                System.out.println("Aproximações: Nenhuma registrada no período.\n");
            else
                for (int j = 0; j < aproximacoes.size(); j++) {
                    LocalDate data = LocalDate.parse(aproximacoes.get(j).data());
                    double velocidade = (aproximacoes.get(j).velocidade() != null) 
                        ? Double.parseDouble(aproximacoes.get(j).velocidade().kmPorHora()) : 0.0;
                    double distancia = (aproximacoes.get(j).distancia() != null) 
                        ? Double.parseDouble(aproximacoes.get(j).distancia().quilometros()) : 0.0;
                    System.out.println("  -> Data de Aproximação: " + data.format(formatter));
                    System.out.println(String.format("     Velocidade Relativa: %,.2f km/h\n", velocidade));
                    System.out.println(String.format("     Distância da Terra: %,.2f km\n", distancia));
                    if (j < aproximacoes.size() - 1) {
                        System.out.println("---");
                    }
                }
            System.out.println("==========================================");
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
    public static void aguardarEnter(Scanner scanner) {
        System.out.println("\nPressione ENTER para continuar...");
        scanner.nextLine();
    }
    public static void limpaTela() {
        System.out.print("\033[H\033[2J\033[3J");
        System.out.flush();
    }
    public static LocalDate LerData(String initalMessage, Scanner sc) {
        String input = null;
        LocalDate date = null;

        do {
            limpaTela();
            System.out.println(initalMessage + "(0 para cancelar)");
            input = sc.nextLine();
            date = converterStringToDate(input);
            if(date == null && !input.equals("0")) {
                System.out.println("Data informada é inválida!");
                aguardarEnter(sc);
            }
        } while (date == null && !input.equals("0"));

        return date;
    }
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

