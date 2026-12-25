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
import java.util.Locale;
import java.util.OptionalDouble;
import java.util.Scanner;

import br.edu.ifs.ads.logica.asteroidmonitor.model.Consulta;

public class Utilidades {
    public static void aguardarEnter(Scanner scanner) {
        System.out.println("\nPressione ENTER para continuar...");
        scanner.nextLine();
    }
    public static void limpaTela() {
        System.out.print("\033[H\033[2J\033[3J");
        System.out.flush();
    }
    public static String formatarValor(OptionalDouble valor, String unidade) {
        return valor.isPresent()
            ? String.format(
                Locale.forLanguageTag("pt-BR"),
                "%,.2f %s",
                valor.getAsDouble(),
                unidade
            )
            : "N/D";
    }
    public static String lerId(String initalMessage, Scanner sc) {
        String id = "";
        do {
            Utilidades.limpaTela();
            System.out.println(initalMessage + "(0 para cancelar)");
            id = sc.nextLine().trim().replaceAll("\\D", "");
            if(id.equals("0"))
                return null;
            else if ((id.isBlank() || id.isEmpty())) {
                System.out.println("ID informado é inválido!");
                id = "";
                Utilidades.aguardarEnter(sc);
            }
        } while (id.isBlank() || id.isEmpty());

        return id;
    }
    public static LocalDate lerData(String initalMessage, Scanner sc) {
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
    public static boolean validarPeriodo(String inicio, String fim, int janelaBusca) {
        LocalDate inicioLocalDate = Utilidades.converterStringToDate(inicio);
        LocalDate fimLocalDate = Utilidades.converterStringToDate(fim);
        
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
    public static DateTimeFormatter getDateFormatter() {
        return DateTimeFormatter
            .ofPattern("dd/MM/uuuu")
            .withResolverStyle(ResolverStyle.STRICT);
    }
    public static DateTimeFormatter getDateFormatter(String format) {
        return DateTimeFormatter
            .ofPattern(format)
            .withResolverStyle(ResolverStyle.STRICT);
    }
}
