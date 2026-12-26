package br.edu.ifs.ads.logica.asteroidmonitor;

import java.util.List;
import java.util.Objects;
import java.util.OptionalDouble;

import br.edu.ifs.ads.logica.asteroidmonitor.model.NasaEndpoint;
import br.edu.ifs.ads.logica.asteroidmonitor.model.RequestData;
import br.edu.ifs.ads.logica.asteroidmonitor.utils.RequestStatus;

public class Desempenho {
    public static void exibirMetricas(List<RequestData> requests) {
        // TODO: separar responsabilidades > contas e exibição
        // TODO: agrupar stream's
        final int totalRequisicoes = requests.size();
        final long requisicoesBemsucedidas = requests
            .stream()
            .filter(r -> r.getSucesso())
            .count();
        final long requisicoesMalsucedidas = requests
            .stream()
            .filter(r -> !r.getSucesso())
            .count();
        final double taxaSucesso = 
            totalRequisicoes > 0
            ? requisicoesBemsucedidas / totalRequisicoes * 100.0
            : 0.0;
        final double taxaFalha = 
            totalRequisicoes > 0
            ? requisicoesMalsucedidas / totalRequisicoes * 100.0
            : 0.0;
        final OptionalDouble latenciaMediaGeral = requests
            .stream()
            .mapToDouble(RequestData::getLatenciaMs)
            .average();
        final OptionalDouble latenciaMediaSucesso = requests
            .stream()
            .filter(r -> r.getSucesso())
            .mapToDouble(RequestData::getLatenciaMs)
            .average();
        final OptionalDouble latenciaMinima = requests
            .stream()
            .mapToDouble(RequestData::getLatenciaMs)
            .min();
        final OptionalDouble latenciaMaxima = requests
            .stream()
            .mapToDouble(RequestData::getLatenciaMs)
            .max();
        final long totalRequestsFEED = requests
            .stream()
            .filter(r -> r.getEndpoint().getPath() == NasaEndpoint.NEO_FEED.getPath())
            .count();
        final OptionalDouble latenciaMediaFEED = requests
            .stream()
            .filter(r -> r.getEndpoint().getPath() == NasaEndpoint.NEO_FEED.getPath())
            .mapToDouble(RequestData::getLatenciaMs)
            .average();
        final long totalRequestsLOOKUP = requests
            .stream()
            .filter(r -> r.getEndpoint().getPath() == NasaEndpoint.NEO_LOOKUP.getPath())
            .count();
        final OptionalDouble latenciaMediaLOOKUP = requests
            .stream()
            .filter(r -> r.getEndpoint().getPath() == NasaEndpoint.NEO_LOOKUP.getPath())
            .mapToDouble(RequestData::getLatenciaMs)
            .average();
        final long totalRequestsBROWSE = requests
            .stream()
            .filter(r -> r.getEndpoint().getPath() == NasaEndpoint.NEO_BROWSE.getPath())
            .count();
        final OptionalDouble latenciaMediaBROWSE = requests
            .stream()
            .filter(r -> r.getEndpoint().getPath() == NasaEndpoint.NEO_BROWSE.getPath())
            .mapToDouble(RequestData::getLatenciaMs)
            .average();
        final long totalRequestsAPOD = requests
            .stream()
            .filter(r -> r.getEndpoint().getPath() == NasaEndpoint.APOD.getPath())
            .count();
        final OptionalDouble latenciaMediaAPOD = requests
            .stream()
            .filter(r -> r.getEndpoint().getPath() == NasaEndpoint.APOD.getPath())
            .mapToDouble(RequestData::getLatenciaMs)
            .average();

        final List<RequestData> falhasHTTP = requests
            .stream()
            .filter(r -> !r.getSucesso())
            .filter(r -> r.getStatusCode() != null)
            .toList();
        final long falhasHTTP400 = falhasHTTP
            .stream()
            .filter(r -> !r.getSucesso() && Objects.equals(r.getStatusCode(), 400))
            .count();
        final long falhasHTTP401 = falhasHTTP
            .stream()
            .filter(r -> !r.getSucesso() && Objects.equals(r.getStatusCode(), 401))
            .count();
        final long falhasHTTP403 = falhasHTTP
            .stream()
            .filter(r -> !r.getSucesso() && Objects.equals(r.getStatusCode(), 403))
            .count();
        final long falhasHTTP404 = falhasHTTP
            .stream()
            .filter(r -> !r.getSucesso() && Objects.equals(r.getStatusCode(), 404))
            .count();
        final long falhasHTTP429 = falhasHTTP
            .stream()
            .filter(r -> !r.getSucesso() && Objects.equals(r.getStatusCode(), 429))
            .count();
        final long falhasHTTP5xx = falhasHTTP
            .stream()
            .filter(r -> !r.getSucesso()
                && r.getStatusCode() != null
                && r.getStatusCode() >= 500
                && r.getStatusCode() <= 599)
            .count();
        final long falhasConnectionTimeout = requests
            .stream()
            .filter(r -> r.getRequestStatus()
                == RequestStatus.CONNECTION_TIMEOUT)
            .count();

        final long falhasRequestTimeout = requests
            .stream()
            .filter(r -> r.getRequestStatus()
                == RequestStatus.REQUEST_TIMEOUT)
            .count();
        System.out.println("==================================================");
        System.out.println("            DESEMPENHO DA API");
        System.out.println("==================================================");
        System.out.println("");
        System.out.println("REQUISIÇÕES");
        System.out.printf("Total de requisições........... %d%n", totalRequisicoes);
        System.out.printf("Bem-sucedidas.................. %d%n", requisicoesBemsucedidas);
        System.out.printf("Malsucedidas................... %d%n", requisicoesMalsucedidas);
        System.out.printf("Taxa de sucesso................ %,.2f%%%n", taxaSucesso);
        System.out.printf("Taxa de falha.................. %,.2f%%%n", taxaFalha);
        System.out.println("");
        System.out.println("LATÊNCIA");
        System.out.printf("Latência média geral........... %s%n", Utilidades.formatarValor(latenciaMediaGeral, "ms"));
        System.out.printf("Latência média de sucesso...... %s%n", Utilidades.formatarValor(latenciaMediaSucesso, "ms"));
        System.out.printf("Latência mínima................ %s%n", Utilidades.formatarValor(latenciaMinima, "ms"));
        System.out.printf("Latência máxima................ %s%n", Utilidades.formatarValor(latenciaMaxima, "ms"));
        System.out.println("");
        System.out.println("DESEMPENHO POR ENDPOINT");
        System.out.printf("FEED........................... %d requisições%n", totalRequestsFEED);
        System.out.printf("Latência média................. %s%n", Utilidades.formatarValor(latenciaMediaFEED, "ms"));
        System.out.println("");
        System.out.printf("LOOKUP......................... %d requisições%n", totalRequestsLOOKUP);
        System.out.printf("Latência média................. %s%n", Utilidades.formatarValor(latenciaMediaLOOKUP, "ms"));
        System.out.println("");
        System.out.printf("BROWSER......................... %d requisições%n", totalRequestsBROWSE);
        System.out.printf("Latência média................. %s%n", Utilidades.formatarValor(latenciaMediaBROWSE, "ms"));
        System.out.println("");
        System.out.printf("APOD......................... %d requisições%n", totalRequestsAPOD);
        System.out.printf("Latência média................. %s%n", Utilidades.formatarValor(latenciaMediaAPOD, "ms"));
        System.out.println("");
        System.out.println("FALHAS");
        System.out.printf("HTTP 400....................... %d%n", falhasHTTP400);
        System.out.printf("HTTP 401....................... %d%n", falhasHTTP401);
        System.out.printf("HTTP 403....................... %d%n", falhasHTTP403);
        System.out.printf("HTTP 404....................... %d%n", falhasHTTP404);
        System.out.printf("HTTP 429....................... %d%n", falhasHTTP429);
        System.out.printf("HTTP 5xx....................... %d%n", falhasHTTP5xx);
        System.out.printf("HTTP 5xx....................... %d%n", falhasHTTP5xx);
        System.out.printf("Connection Timeout............. %d%n", falhasConnectionTimeout);
        System.out.printf("Request Timeout................ %d%n", falhasRequestTimeout);
        System.out.println("");
        System.out.println("==================================================");
    }

    static void registrarTentativaHttp(RequestData request) {}
}
