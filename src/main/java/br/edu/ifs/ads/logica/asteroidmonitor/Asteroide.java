package br.edu.ifs.ads.logica.asteroidmonitor;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

import br.edu.ifs.ads.logica.asteroidmonitor.model.Aproximacao;
import br.edu.ifs.ads.logica.asteroidmonitor.model.AsteroideModel;
import br.edu.ifs.ads.logica.asteroidmonitor.model.Consulta;
import br.edu.ifs.ads.logica.asteroidmonitor.model.NeoFeedResponse;

public class Asteroide {
    public static AsteroideModel findAteroideByID(Consulta consulta, String id) {
        List<AsteroideModel> todosAsteroides = consulta.getResponse().asteroidesPorData()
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
    public static List<AsteroideModel> filtrarPerigosos(NeoFeedResponse dados) {
        List<AsteroideModel> asteroidesPerigosos = new ArrayList<>();
        dados.asteroidesPorData().forEach((t, u) -> {
            u.forEach(a -> {
                if(a.perigoso()) {
                    asteroidesPerigosos.add(a);
                }
            });
        });

        return asteroidesPerigosos;
    }
    public static void ordenarPorDiametro(Consulta consulta) {
        List<AsteroideModel> todosAsteroides = consulta.getResponse().asteroidesPorData()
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
        List<AsteroideModel> todosAsteroides = consulta.getResponse().asteroidesPorData()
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
        List<AsteroideModel> todosAsteroides = consulta.getResponse().asteroidesPorData()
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
    public static void exibirComparacaoAsteroides(List<AsteroideModel> doisAsteroides) {
        if (doisAsteroides.size() == 2) {
            AsteroideModel firstAsteroide = doisAsteroides.get(0);
            AsteroideModel secondAsteroide = doisAsteroides.get(1);

            double firstDiametro = (firstAsteroide.diametro() != null) ? (firstAsteroide.diametro().quilometros().minimo() + firstAsteroide.diametro().quilometros().maximo()) / 2 : 0.0;
            String firstClassificacao = firstAsteroide.perigoso() ? "Potencialmente Perigoso" : "Seguro";
            
            double secondDiametro = (secondAsteroide.diametro() != null) ? (secondAsteroide.diametro().quilometros().minimo() + secondAsteroide.diametro().quilometros().maximo()) / 2 : 0.0;
            String secondClassificacao = secondAsteroide.perigoso() ? "Potencialmente Perigoso" : "Seguro";
            
            System.out.println("==========================================");
            System.out.println("    COMPARAÇÃO DE ASTEROIDES");
            System.out.println("==========================================");
    
            System.out.println(String.format("ID: %s    |   %s\n", firstAsteroide.id(), secondAsteroide.id()));
            System.out.println(String.format("Nome: %s  |    %s\n", firstAsteroide.nome(), secondAsteroide.nome()));
            System.out.println(String.format("Diâmetro Médio: %.2f km    |   %.2f km\n", firstDiametro, secondDiametro));
            System.out.println(String.format("Classificação: %s   |   %s\n", firstClassificacao, secondClassificacao));
            System.out.println(String.format("Velocidade: %s km\\h   |   %s km\\h\n", firstAsteroide.maiorVelocidadeKmH().getAsDouble(), secondAsteroide.maiorVelocidadeKmH().getAsDouble()));
            System.out.println(String.format("Distância: %s km   |   %s km\n", firstAsteroide.menorDistanciaKm().getAsDouble(), secondAsteroide.menorDistanciaKm().getAsDouble()));
        } else {
            System.out.println("A lista a ser comparada deve ser ter tamanho 2.");
        }
    }
    public static void exibirAsteroids(List<AsteroideModel> todosAsteroides) {
        for (int i = 0; i < todosAsteroides.size(); i++) {
            AsteroideModel asteroide = todosAsteroides.get(i);
            double diametro = (asteroide.diametro() != null) ? (asteroide.diametro().quilometros().minimo() + asteroide.diametro().quilometros().maximo()) / 2 : 0.0;
            String classificacao = asteroide.perigoso() ? "Potencialmente Perigoso" : "Seguro";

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
