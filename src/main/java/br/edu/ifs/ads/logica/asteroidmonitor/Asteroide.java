package br.edu.ifs.ads.logica.asteroidmonitor;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.OptionalLong;
import java.util.function.Function;
import java.util.stream.Collectors;

import br.edu.ifs.ads.logica.asteroidmonitor.model.Aproximacao;
import br.edu.ifs.ads.logica.asteroidmonitor.model.AsteroideModel;
import br.edu.ifs.ads.logica.asteroidmonitor.model.Consulta;
import br.edu.ifs.ads.logica.asteroidmonitor.model.Navigation;
import br.edu.ifs.ads.logica.asteroidmonitor.model.NeoFeedResponse;
import br.edu.ifs.ads.logica.asteroidmonitor.model.NeoLookupResponse;

public class Asteroide {
    public static Map<String, AsteroideModel> consolidarAsteroides(NeoFeedResponse response) {
        return response.asteroidesPorData()
            .values()
            .stream()
            .flatMap(List::stream)
            .collect(Collectors.toMap(
                AsteroideModel::id,
                Function.identity(),
                AsteroideModel::mesclar
            ));
    }
    public static AsteroideModel findAteroideByID(Consulta consulta, String id) {
        NeoFeedResponse response = NeoFeedResponse.neoFeedStringParse(consulta.getResponse());
        AsteroideModel asteroide = response.asteroidesPorData()
            .values()
            .stream()
            .flatMap(List::stream)
            .filter(a -> a.id().equals(id))
            .findFirst()
                .orElse(null);

        return asteroide;
    }
    public static AsteroideModel consultarDetalhes(Consulta consulta, String id) {
        AsteroideModel asteroide = findAteroideByID(consulta, id);

        if(asteroide == null) {
            System.out.println("Asteroide não encontrado.");
        } else {
            List<AsteroideModel> foundList = new ArrayList<>();
            foundList.add(asteroide);
            System.out.println("==========================================");
            System.out.println("    Asteroid " + asteroide.id() + " encontrado:");
            Asteroide.exibirDetalhesAsteroid(asteroide);
        }

        return asteroide;
    }
    public static List<AsteroideModel> filtrarPerigosos(Consulta consulta) {
        NeoFeedResponse response = NeoFeedResponse.neoFeedStringParse(consulta.getResponse());
        final Map<String, AsteroideModel> asteroides = Asteroide.consolidarAsteroides(response);

        return asteroides
            .values()
            .stream()
            .filter(a -> Boolean.TRUE.equals(a.perigoso()))
            .toList();
    }
    public static void ordenarPorDiametro(Consulta consulta) {
        NeoFeedResponse response = NeoFeedResponse.neoFeedStringParse(consulta.getResponse());
        List<AsteroideModel> todosAsteroides = response.asteroidesPorData()
            .values()
            .stream()
            .flatMap(List::stream)
            .toList();

        final List<AsteroideModel> ordenadosPorDistancia = todosAsteroides.stream().sorted(
            Comparator.comparingDouble(
                a -> a.diametro().quilometros().medio()
            ))
            .toList();

        exibirAsteroids(ordenadosPorDistancia);
    }
    public static void ordenarPorVelocidade(Consulta consulta) {
        NeoFeedResponse response = NeoFeedResponse.neoFeedStringParse(consulta.getResponse());
        List<AsteroideModel> todosAsteroides = response.asteroidesPorData()
            .values()
            .stream()
            .flatMap(List::stream)
            .toList();

        final List<AsteroideModel> ordenadosPorVelocidade = todosAsteroides.stream()
            .sorted(Comparator.comparingDouble(
                (AsteroideModel a) -> a.maiorVelocidadeKmH()
                    .orElse(Double.NEGATIVE_INFINITY)
            ).reversed())
            .toList();

        exibirAsteroids(ordenadosPorVelocidade);

    }
    public static void ordenarPorDistancia(Consulta consulta) {
        NeoFeedResponse response = NeoFeedResponse.neoFeedStringParse(consulta.getResponse());
        List<AsteroideModel> todosAsteroides = response.asteroidesPorData()
            .values()
            .stream()
            .flatMap(List::stream)
            .toList();

        final List<AsteroideModel> ordenadosPorDistancia = todosAsteroides.stream()
            .sorted(Comparator.comparingDouble(
                a -> a.menorDistanciaKm()
                    .orElse(Double.POSITIVE_INFINITY)
            ))
            .toList();

        exibirAsteroids(ordenadosPorDistancia);
    }
    public static void exibirAsteroids(List<AsteroideModel> todosAsteroides) {
        for (int i = 0; i < todosAsteroides.size(); i++) {
            AsteroideModel asteroide = todosAsteroides.get(i);
            double diametro = (asteroide.diametro() != null) ? (asteroide.diametro().quilometros().minimo() + asteroide.diametro().quilometros().maximo()) / 2 : 0.0;
            String classificacao = Boolean.TRUE.equals(asteroide.perigoso()) ? "Potencialmente Perigoso" : "Seguro";

            if(i == 0)
                System.out.println("==========================================");
            
            System.out.println(String.format("ID: %s | Nome: %s\n", asteroide.id(), asteroide.nome()));
            System.out.println(String.format("Diâmetro Médio: %.2f km\n", diametro));
            System.out.println(String.format("Classificação: %s\n", classificacao));
            System.out.println(String.format("Velocidade: %s km/h\n", asteroide.maiorVelocidadeKmH().getAsDouble()));
            System.out.println(String.format("Distância: %s km\n", asteroide.menorDistanciaKm().getAsDouble()));
            System.out.println("==========================================");
        }
    }
    public static void exibirDetalhesAsteroid(AsteroideModel asteroide) {        
        double diametro = (asteroide.diametro() != null) ? (asteroide.diametro().quilometros().minimo() + asteroide.diametro().quilometros().maximo()) / 2 : 0.0;
        String classificacao = asteroide.perigoso() ? "Potencialmente Perigoso" : "Seguro";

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
                System.out.println("  -> Data de Aproximação: " + Utilidades.converterDateToString(data));
                System.out.println(String.format("     Velocidade Relativa: %,.2f km/h\n", velocidade));
                System.out.println(String.format("     Distância da Terra: %,.2f km\n", distancia));
                if (j < aproximacoes.size() - 1) {
                    System.out.println("---");
                }
            }
        System.out.println("==========================================");
    }
    public static void compararDimensoes(AsteroideModel asteroide) {
        double automovel = 0.0045;
        double onibus = 0.012;
        double edificio10Andares = 0.03;
        double cristoRedentor = 0.038;
        double campoFutebol = 0.105;
        double torreEiffel = 0.330;
        double diametroMedio = asteroide.diametro().quilometros().medio();
        System.out.println("==================================================");
        System.out.println("            COMPARAÇÃO DE DIMENSÕES");
        System.out.println("==================================================");
        System.out.println("");
        System.out.printf("Asteroide...................... %s%n", asteroide.nome());
        System.out.printf("ID............................. %s%n", asteroide.id());
        System.out.printf("Diâmetro mínimo................ %,.2f km%n", asteroide.diametro().quilometros().minimo());
        System.out.printf("Diâmetro máximo................ %,.2f km%n", asteroide.diametro().quilometros().maximo());
        System.out.printf("Diâmetro médio estimado........ %,.2f km%n", asteroide.diametro().quilometros().medio());
        System.out.println("");
        System.out.println("COMPARAÇÕES");
        System.out.println("");
        System.out.printf("Automóvel...................... %,.2f vezes%n", diametroMedio > 0.0 ? diametroMedio / automovel : 0.0);
        System.out.printf("Ônibus......................... %,.2f vezes%n", diametroMedio > 0.0 ? diametroMedio / onibus : 0.0);
        System.out.printf("Edifício de 10 andares......... %,.2f vezes%n", diametroMedio > 0.0 ? diametroMedio / edificio10Andares : 0.0);
        System.out.printf("Cristo Redentor................ %,.2f vezes%n", diametroMedio > 0.0 ? diametroMedio / cristoRedentor : 0.0);
        System.out.printf("Campo de futebol............... %,.2f vezes%n", diametroMedio > 0.0 ? diametroMedio / campoFutebol : 0.0);
        System.out.printf("Torre Eiffel................... %,.2f vezes%n", diametroMedio > 0.0 ? diametroMedio / torreEiffel : 0.0);
        System.out.println("");
        System.out.println("==================================================");
    }
    public static void exibirListaAproximacoes(List<Aproximacao> aproximacoes, String subtitle, Navigation nav) {
        System.out.println("==========================================================");
        System.out.println("            HISTÓRICO DE APROXIMAÇÕES");
        System.out.println("==========================================================");
        System.out.println("");
        System.out.println(subtitle);
        System.out.println("");
        if(nav.getTotalRegistros() > 0) {
            System.out.println("Data          Velocidade (km/h)        Distância (km)");
            System.out.println("----------------------------------------------------------");
            for(int i = (nav.getLimite() * nav.getCurrentPage()) - nav.getLimite(); (i < nav.getTotalRegistros() && i < (nav.getLimite() * nav.getCurrentPage())); i++) {
                System.out.printf("%s            %s          %s%n", Utilidades.converterDateToString(Utilidades.dataAproximacao(OptionalLong.of(aproximacoes.get(i).instanteEpoch()))), aproximacoes.get(i).velocidadeKmH(), aproximacoes.get(i).distanciaKm());
            }
            System.out.println("");
            System.out.println("----------------------------------------------------------");
            System.out.printf("Página %d de %d | Total: %d registros%n", nav.getCurrentPage(), nav.getLastPage(), nav.getTotalRegistros());
            System.out.println("");
            if(nav.canNextPage())
                System.out.println("[1] Próxima página");
            if(nav.canPreviousPage())
                System.out.println("[2] Página anterior");
            System.out.println("[0] Voltar");
        } else {
            System.out.println("Não há informações de aproximação para o asteroide/período informado.");
        }
        System.out.println("");
        System.out.println("==========================================================");
        System.out.println("Selecione uma opção: ");
    }
    public static Navigation hAListarTodasAproximacoes(NeoLookupResponse response, Navigation currentNav) {
        String title = "[TODAS AS APROXIMAÇÕES]";

        Navigation nav = new Navigation(response.aproximacoes().size(), currentNav.getCurrentPage());

        exibirListaAproximacoes(response.aproximacoes(), title, nav);

        return nav;
    }
    public static Navigation hAListarAproximacoesPassadas(NeoLookupResponse response, Navigation currentNav) {
        List<Aproximacao> aproximacoesPassadas = response
            .aproximacoes()
            .stream()
            .filter(a -> LocalDate.parse(a.data()).isBefore(LocalDate.now()))
            .toList();
        String title = "[APROXIMAÇÕES PASSADAS]";

        Navigation nav = new Navigation(aproximacoesPassadas.size(), currentNav.getCurrentPage());

        exibirListaAproximacoes(aproximacoesPassadas, title, nav);

        return nav;
    }
    public static Navigation hAListarAproximacoesFuturas(NeoLookupResponse response, Navigation currentNav) {
        List<Aproximacao> aproximacoesFuturas = response
            .aproximacoes()
            .stream()
            .filter(a -> LocalDate.parse(a.data()).isAfter(LocalDate.now()))
            .toList();
        String title = "[APROXIMAÇÕES FUTURAS]";

        Navigation nav = new Navigation(aproximacoesFuturas.size(), currentNav.getCurrentPage());

        exibirListaAproximacoes(aproximacoesFuturas, title, nav);

        return nav;
    }
    public static Navigation hAConsultarProximacoesPorPeriodo(NeoLookupResponse response, LocalDate inicio, LocalDate fim, Navigation currentNav) {
        List<Aproximacao> aproximacoesPorPeriodo = response
            .aproximacoes()
            .stream()
            .filter(a -> LocalDate.parse(a.data()).isAfter(inicio) && LocalDate.parse(a.data()).isBefore(fim))
            .toList();

        Navigation nav = new Navigation(aproximacoesPorPeriodo.size(), currentNav.getCurrentPage());

        String title = "[APROXIMAÇÕES POR PERÍODO] " + inicio + " | " + fim;

        exibirListaAproximacoes(aproximacoesPorPeriodo, title, nav);

        return nav;
    }
}
