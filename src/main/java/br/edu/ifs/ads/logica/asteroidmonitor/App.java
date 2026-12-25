package br.edu.ifs.ads.logica.asteroidmonitor;

import java.time.LocalDate;
import java.util.List;
import java.util.Scanner;

import br.edu.ifs.ads.logica.asteroidmonitor.model.AsteroideModel;
import br.edu.ifs.ads.logica.asteroidmonitor.model.Consulta;

public class App {
    public static void main(String[] args) {
        final int janelaBusca = 7;
        final String API_KEY = System.getenv("NASA_API_KEY");
        int option = 5;
        Scanner leia = new Scanner(System.in);
        Consulta consulta = new Consulta(null);
        consulta.setResponse(TestJson.RetornaJSONFicticio());
        do {
            try {
                Utilidades.limpaTela();
                Menu.exibirMenuPrincipal(consulta);
                //String entrada = leia.nextLine().trim();
                //option = Integer.parseInt(entrada);
                boolean forceClose = false;
                switch (option) {
                    case 1:
                        Utilidades.limpaTela();
                        boolean isInvalidPeriod = true;
                        do {
                            LocalDate START_DATE = null, END_DATE = null;
                            START_DATE = Utilidades.LerData("Informe a data inicial de busca no formato DD/MM/YYYY:", leia);
        
                            if (START_DATE == null)
                                forceClose = true;
                            
                            if(!forceClose) {
                                END_DATE = Utilidades.LerData("Informe a data final de busca no formato DD/MM/YYYY:", leia);
                                
                                if (END_DATE == null)
                                    forceClose = true;
        
                                if(!forceClose) {
                                    isInvalidPeriod = !Utilidades.validarPeriodo(START_DATE, END_DATE, janelaBusca);
                                    System.out.println("Realizando busca... Favor aguarde!");
                                    consulta = NasaApi.consultarPeriodo(consulta, API_KEY, START_DATE, END_DATE);
                                }
                            }
                        } while (isInvalidPeriod && !forceClose);
                        if (consulta != null) {
                            Utilidades.limpaTela();
                            System.out.println(consulta.toString());;
                            Utilidades.aguardarEnter(leia);
                        }
                        break;
                    case 2:
                        Utilidades.limpaTela();
                        if(consulta == null) {
                            System.out.println("A consulta de asteroides está vazia. Faça uma primeira consulta através da opção 1!");
                        } else {
                            List<AsteroideModel> todosAsteroides = consulta.getResponse().asteroidesPorData()
                                .values()
                                .stream()
                                .flatMap(List::stream)
                                .toList();
                            Asteroide.exibirAsteroids(todosAsteroides);
                        }
                        Utilidades.aguardarEnter(leia);
                        break;
                    case 3:
                        String id = "";
                        do {
                            Utilidades.limpaTela();
                            System.out.println("Informe o ID do asteroide: ");
                            id = leia.nextLine().trim().replaceAll("\\D", "");
                            if (id.isBlank() || id.isEmpty()) {
                                System.out.println("ID informado é inválido!");
                                id = "";
                                Utilidades.aguardarEnter(leia);
                            }
                        } while (id.isBlank() || id.isEmpty());
                        if (!id.isBlank() && !id.isEmpty()) {
                            Utilidades.limpaTela();
                            NasaApi.consultarDetalhes(consulta, id, leia);
                            Utilidades.aguardarEnter(leia);
                            Utilidades.limpaTela();
                        }
                        break;
                    case 4:
                        Utilidades.limpaTela();
                        List<AsteroideModel> asteroidesPerigosos = Asteroide.filtrarPerigosos(consulta.getResponse());
                        Asteroide.exibirAsteroids(asteroidesPerigosos);
                        Utilidades.aguardarEnter(leia);
                        break;
                    case 5:
                        int subOption = -1;
                        do {
                            Utilidades.limpaTela();
                            try {
                                subOption = -1;
                                Menu.exibirRankingSubMenu();

                                String subEntrada = leia.nextLine().trim();
                                subOption = Integer.parseInt(subEntrada);
                                switch (subOption) {
                                    case 1:
                                        Utilidades.limpaTela();
                                        Asteroide.ordenarPorDiametro(consulta);
                                        Utilidades.aguardarEnter(leia);
                                        break;
                                    case 2:
                                        Utilidades.limpaTela();
                                        Asteroide.ordenarPorVelocidade(consulta);
                                        Utilidades.aguardarEnter(leia);
                                        break;
                                    case 3:
                                        Utilidades.limpaTela();
                                        Asteroide.ordenarPorDistancia(consulta);
                                        Utilidades.aguardarEnter(leia);
                                        break;
                                    case 0:
                                        Utilidades.limpaTela();
                                        break;
                                    default:
                                        System.out.println("Opção inválida!");
                                        Utilidades.aguardarEnter(leia);
                                        break;
                                    }
                                } catch (Exception e) {
                                    System.out.println("Opção inválida! Digite apenas o número.");
                                    Utilidades.aguardarEnter(leia);
                            }
                        } while (subOption != 0);
                        break;
                    case 6:
                        Utilidades.limpaTela();
                        System.out.println("6 - Comparar asteroides");
                        Utilidades.aguardarEnter(leia);
                        break;
                    case 7:
                        Utilidades.limpaTela();
                        System.out.println("7 - Relatório estatístico");
                        Utilidades.aguardarEnter(leia);
                        break;
                    case 8:
                        Utilidades.limpaTela();
                        System.out.println("8 - Desempenho da API");
                        Utilidades.aguardarEnter(leia);
                        break;
                    case 9:
                        Utilidades.limpaTela();
                        System.out.println("9 - Comparar dimensoes");
                        Utilidades.aguardarEnter(leia);
                        break;
                    case 10:
                        Utilidades.limpaTela();
                        System.out.println("10 - Historico de aproximacoes");
                        Utilidades.aguardarEnter(leia);
                        break;
                    case 0:
                        Utilidades.limpaTela();
                        System.out.println("===================[ FIM ]==================");
                        break;
                    default:
                        Utilidades.limpaTela();
                        System.out.println("Opção inválida!");
                        Utilidades.aguardarEnter(leia);
                        break;
                }
            } catch (Exception e) {
                Utilidades.limpaTela();
                System.out.println("Opção inválida! Digite apenas o número.");
                Utilidades.aguardarEnter(leia);
                Utilidades.limpaTela();
            }
        } while(option != 0);
        
        leia.close();
    }
    
    /*
    static List<Aproximacao> interpretarFeed(JsonObject json, LocalDate inicio, LocalDate fim);

    // Estatisticas
    static void exibirRelatorio(Consulta consulta);
    static void comparar(Aproximacao a, Aproximacao b);

    // Desempenho
    static void registrar(TentativaHttp tentativa);
    static void exibirMetricas(); */
}

