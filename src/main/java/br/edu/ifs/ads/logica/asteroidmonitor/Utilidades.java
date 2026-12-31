package br.edu.ifs.ads.logica.asteroidmonitor;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpConnectTimeoutException;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.net.http.HttpTimeoutException;
import java.time.Duration;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.format.ResolverStyle;
import java.time.temporal.ChronoUnit;
import java.util.Locale;
import java.util.Optional;
import java.util.OptionalDouble;
import java.util.OptionalLong;
import java.util.Scanner;

import br.edu.ifs.ads.logica.asteroidmonitor.model.Consulta;
import br.edu.ifs.ads.logica.asteroidmonitor.utils.RequestStatus;

/**
 * 
 * Classe que disponibiliza métodos utilitários usados na aplicação. 
 */
public class Utilidades {
    private static final Duration CONNECTION_TIMEOUT = Duration.ofSeconds(5);
    private static final Duration REQUEST_TIMEOUT = Duration.ofSeconds(15);
    /**
     * Pausa execução do programa e exibe mensagem no console para o usuário.
     * @param scanner
      */
    public static void aguardarEnter(Scanner scanner) {
        System.out.println("\nPressione ENTER para continuar...");
        scanner.nextLine();
    }
    /**
     * Limpa a tela do console.
     */
    public static void limpaTela() {
        System.out.print("\033[H\033[2J\033[3J");
        System.out.flush();
    }
    /**
     * Formata um número em string com sua unidade.
     * @param valor
     * @param unidade
     * @return String
     */
    public static String formatarValor(double valor, String unidade) {
        return String.format(
            Locale.forLanguageTag("pt-BR"),
            "%,.2f %s",
            valor,
            unidade
        );
    }
    /**
     * Sobre carga do método {@link #formatarValor(double, String) formatarValor} que recebe um OptionalLong e sem unidade
     * @param valor
     * @param unidade
     * @return String
     */
    public static String formatarValor(OptionalLong valor) {
        return valor.isPresent()
            ? String.format(Locale.forLanguageTag("pt-BR"), "%,.2f", valor)
            : "N/D";
    }
    /**
     * Sobre carga do método {@link #formatarValor(double, String) formatarValor} que recebe um OptionalLong
     * @param valor
     * @param unidade
     * @return String
     */
    public static String formatarValor(OptionalLong valor, String unidade) {
        return valor.isPresent()
            ? formatarValor(valor.getAsLong(), unidade)
            : "N/D";
    }
    /**
     * Sobre carga do método {@link #formatarValor(double, String) formatarValor} que recebe um OptionalDouble
     * @param valor
     * @param unidade
     * @return String
     */
    public static String formatarValor(OptionalDouble valor, String unidade) {
        return valor.isPresent()
            ? formatarValor(valor.getAsDouble(), unidade)
            : "N/D";
    }
    /**
     * Sobre carga do método {@link #formatarValor(double, String) formatarValor} que recebe um OptionalDouble e sem unidade
     * @param valor
     * @param unidade
     * @return String
     */
    public static String formatarValor(OptionalDouble valor) {
        return valor.isPresent()
            ? String.format(Locale.forLanguageTag("pt-BR"), "%,.2f", valor)
            : "N/D";
    }
    /**
     * Lê um id informado pelo usuário.
     * @param initalMessage texto informativo solicitando id ao usuário
     * @param sc instância da classe Scanner
     * @return Um id, se informado, ou null se operação de leitura cancelada pelo usuário
     */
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
    /**
     * Lê uma data informada pelo usuário.
     * @param initalMessage texto informativo solicitando uma data ao usuário
     * @param sc instância da classe Scanner
     * @return Uma data, se informado, ou null se operação de leitura cancelada pelo usuário
     */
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
    /**
     * Sobrecarga do método ValidarPeriodo {@link #validarPeriodo(LocalDate, LocalDate, int) validarPeriodo}
     * @param inicio String de data no formado dd/MM/yyyy
     * @param fim String de data no formado dd/MM/yyyy
     * @param janelaBusca Inteiro que representa o limite de dias entre a data inicial e data final
     * @return Booleano que indica se o período entre datas está dentro do limmite
     */
    public static boolean validarPeriodo(String inicio, String fim, int janelaBusca) {
        LocalDate inicioLocalDate = Utilidades.converterStringToDate(inicio);
        LocalDate fimLocalDate = Utilidades.converterStringToDate(fim);
        
        return validarPeriodo(inicioLocalDate, fimLocalDate, janelaBusca);
    }
    /**
     * Valida se duas datas atendem aos requisitos de não serem nulas, cronologicamente válidas, não futuras e tenham uma diferença em dias estritamente menor que a janela de busca informada.
     * @param inicio String de data no formado dd/MM/yyyy
     * @param fim String de data no formado dd/MM/yyyy
     * @param janelaBusca Inteiro que representa o limite de dias entre a data inicial e data final
     * @return Booleano que indica se o período entre datas está dentro do limmite
     */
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
    public static boolean validarPeriodo(LocalDate inicio, LocalDate fim) {
        if(inicio == null)
            throw new IllegalArgumentException("Data de início do período inválida");
        if(fim == null)
            throw new IllegalArgumentException("Data de fim do período inválida");
        if (fim.isBefore(inicio))
            throw new IllegalArgumentException("Data de início não pode ser posterior à data de fim do período.");

        return true;
    }
    /**
     * Converte uma data do tipo String no formato dd/MM/yyyy em uma instância da classe LocalDate
     * @param data String de data no formato dd/MM/yyyy
     * @return uma instância da classe LocalDate ou null se formato inválido
     */
    public static LocalDate converterStringToDate(String data) {
        DateTimeFormatter formatter = getDateFormatter();

        try {
            return LocalDate.parse(data, formatter);
        } catch (DateTimeParseException e) {
            return null;
        }
    }
    public static LocalDate converterStringToDate(String data, String parttern) {
        DateTimeFormatter formatter = getDateFormatter(parttern);

        try {
            return LocalDate.parse(data, formatter);
        } catch (DateTimeParseException e) {
            return null;
        }
    }
    public static String converterDateToString(LocalDate data) {
        DateTimeFormatter formatter = getDateFormatter();

        try {
            return data.format(formatter);
        } catch (Exception e) {
            return "N/D";
        }
    }
    public static String converterDateToString(Optional<LocalDate> data) {
        DateTimeFormatter formatter = getDateFormatter();

        try {
            if (data.isPresent()) {
                return data.get().format(formatter);
            }
            return "N/D";
        } catch (Exception e) {
            return "N/D";
        }
    }
    /**
     * Chama o método {@link #httpGetRequestLimpo(Consulta, String) httpGetRequest} medindo a latência da chamada http.
     * @param consulta
     * @param url
     * @return
     */
    public static String httpGetRequest(Consulta consulta, String url) {
        long inicio = System.nanoTime();
        double latenciaMs = 0;
        String result = null;

        try {
            result = httpGetRequestLimpo(consulta, url);
        } catch (HttpConnectTimeoutException e) {
            consulta.getRequest().setRequestStatus(RequestStatus.CONNECTION_TIMEOUT);
            System.out.println("Tempo limite de conexão excedido.");
        } catch (HttpTimeoutException e) {
            consulta.getRequest().setRequestStatus(RequestStatus.REQUEST_TIMEOUT);
            System.out.println("Tempo limite da requisição excedido.");
        } catch (IOException e) {
            consulta.getRequest().setRequestStatus(RequestStatus.CONNECTION_ERROR);
            System.out.println("Falha na comunicação com o servidor.");
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            consulta.getRequest().setRequestStatus(RequestStatus.INTERRUPTED);
            System.out.println("Requisição interrompida.");
        } catch (Exception e) {
            System.out.println("Falha ao conectar na API: " + e.getMessage());
        } finally {
            latenciaMs = (System.nanoTime() - inicio) / 1_000_000.0;
        }

        consulta.setLatencia(latenciaMs);

        return result;
    }
    /**
     * Executa uma chamada HTTP do tipo GET.
     * @param consulta
     * @param url
     * @return
     * @throws IOException
     * @throws InterruptedException
     */
    public static String httpGetRequestLimpo(Consulta consulta, String url) throws IOException, InterruptedException {
        consulta.setSuccess(false);
        consulta.getRequest().setQuery(url);

        HttpClient client = HttpClient.newBuilder()
            .connectTimeout(CONNECTION_TIMEOUT)
            .build();

        HttpRequest request = HttpRequest.newBuilder() 
            .uri(URI.create(url))
            .timeout(REQUEST_TIMEOUT)
            .GET()
            .build();

        HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());

        consulta.setHttpCode(response.statusCode());

        if(response.statusCode() == 200) {
            consulta.setSuccess(true);
            consulta.getRequest().setRequestStatus(RequestStatus.SUCCESS);
            return response.body();
        } else if(response.statusCode() == 400) {
            consulta.getRequest().setRequestStatus(RequestStatus.HTTP_ERROR);
            System.out.println("Parâmetros inválidos. Código HTTP: " + response.statusCode());
        } else if(response.statusCode() == 401 || response.statusCode() == 403) {
            consulta.getRequest().setRequestStatus(RequestStatus.HTTP_ERROR);
            System.out.println("Verifique a chave de API e autorização. Código HTTP: " + response.statusCode());
        } else if(response.statusCode() == 404) {
            consulta.getRequest().setRequestStatus(RequestStatus.HTTP_ERROR);
            System.out.println("Recurso não localizado. Código HTTP: " + response.statusCode());
        } else if(response.statusCode() == 429) {
            consulta.getRequest().setRequestStatus(RequestStatus.HTTP_ERROR);
            System.out.println("Limite de requisições atingido; não repetir automaticamente em loop. Código HTTP: " + response.statusCode());
        } else if(response.statusCode() >= 500) {
            consulta.getRequest().setRequestStatus(RequestStatus.HTTP_ERROR);
            System.out.println("Serviço indisponível. Código HTTP: " + response.statusCode());
        } else {
            System.out.println("Erro na consulta à API. Código HTTP: " + response.statusCode());
        }
            
        return null;
    }
    /**
     * Fornece um formatter do tipo dd/MM/yyyy para formatar datas
     * @return
     */
    public static DateTimeFormatter getDateFormatter() {
        return DateTimeFormatter
            .ofPattern("dd/MM/uuuu")
            .withResolverStyle(ResolverStyle.STRICT);
    }
    /**
     * Fornece um formatter, do tipo informado no paramêtro, para formatar datas
     * @param format
     * @return
     */
    public static DateTimeFormatter getDateFormatter(String format) {
        return DateTimeFormatter
            .ofPattern(format)
            .withResolverStyle(ResolverStyle.STRICT);
    }

    public static Optional<LocalDate> dataAproximacao(OptionalLong instanteEpoch) {
        if (instanteEpoch.isEmpty()) {
            return Optional.empty();
        }

        return Optional.of(
            Instant.ofEpochMilli((long) instanteEpoch.getAsLong())
                .atOffset(ZoneOffset.UTC)
                .toLocalDate()
        );
    }
    public static Optional<LocalDate> dataAproximacao(OptionalDouble instanteEpoch) {
        if (instanteEpoch.isEmpty()) {
            return Optional.empty();
        }

        return Optional.of(
            Instant.ofEpochMilli((long) instanteEpoch.getAsDouble())
                .atOffset(ZoneOffset.UTC)
                .toLocalDate()
        );
    }
}
