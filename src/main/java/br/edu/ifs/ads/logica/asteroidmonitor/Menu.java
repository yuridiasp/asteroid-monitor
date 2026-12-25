package br.edu.ifs.ads.logica.asteroidmonitor;

import br.edu.ifs.ads.logica.asteroidmonitor.model.Consulta;

public class Menu {
    public static void exibirMenuPrincipal(Consulta consulta) {
        System.out.println("============================================");
        System.out.println("ASTEROID MONITOR");
        System.out.println("Near Earth Objects Monitoring System");
        System.out.println("============================================");
        System.out.println("");
        System.out.println("[ONLINE] Serviço NASA NeoWs conectado");
        System.out.println("");
        
        if(consulta == null) 
            System.out.println("[CONSULTA]: Vazio");
        else {
            System.out.println("[CONSULTA]: " + consulta.getResponse().totalElementos() + " elemento(s) encontrados.");
            System.out.println("[PERÍODO]: " + consulta.getPeriodo());

        }
        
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
    public static void exibirRankingSubMenu() {
        System.out.println("============================================");
        System.out.println("    RANKING DE ASTEROIDES");
        System.out.println("============================================");
        System.out.println("1 - Ranking por diâmetro");
        System.out.println("2 - Ranking por velocidade");
        System.out.println("3 - Ranking por distância");
        System.out.println("0 - Voltar");
        System.out.println("Selecione uma opção: ");
    }
}
