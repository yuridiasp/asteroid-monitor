package br.edu.ifs.ads.logica.asteroidmonitor;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Scanner;
import java.util.function.Function;
import java.util.stream.Collectors;

import br.edu.ifs.ads.logica.asteroidmonitor.model.Aproximacao;
import br.edu.ifs.ads.logica.asteroidmonitor.model.AsteroideModel;
import br.edu.ifs.ads.logica.asteroidmonitor.model.Consulta;
import br.edu.ifs.ads.logica.asteroidmonitor.model.NeoFeedResponse;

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
        List<AsteroideModel> todosAsteroides = response.asteroidesPorData()
            .values()
            .stream()
            .flatMap(List::stream)
            .toList();

        for (int i = 0; i < todosAsteroides.size(); i++) {
            if(todosAsteroides.get(i).id().equals(id))
                return todosAsteroides.get(i);
        }

        return null;
    }
    public static void consultarDetalhes(Consulta consulta, String id, Scanner sc) {
        AsteroideModel asteroide = Asteroide.findAteroideByID(consulta, id);

        if(asteroide == null) {
            System.out.println("Asteroide não encontrado.");
        } else {
            List<AsteroideModel> foundList = new ArrayList<>();
            foundList.add(asteroide);
            System.out.println("==========================================");
            System.out.println("    Asteroid " + id + " encontrado:");
            Asteroide.exibirDetalhesAsteroid(asteroide);
        }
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
            System.out.println(String.format("Velocidade: %s km\\h\n", asteroide.maiorVelocidadeKmH().getAsDouble()));
            System.out.println(String.format("Distância: %s km\n", asteroide.menorDistanciaKm().getAsDouble()));
            System.out.println("==========================================");
        }
    }
    public static void exibirDetalhesAsteroid(AsteroideModel asteroide) {
        DateTimeFormatter formatter = Utilidades.getDateFormatter();
        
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
