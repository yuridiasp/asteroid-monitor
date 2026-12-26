package br.edu.ifs.ads.logica.asteroidmonitor;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

import br.edu.ifs.ads.logica.asteroidmonitor.model.AsteroideModel;
import br.edu.ifs.ads.logica.asteroidmonitor.model.Consulta;
import br.edu.ifs.ads.logica.asteroidmonitor.model.NeoFeedResponse;
import br.edu.ifs.ads.logica.asteroidmonitor.model.RequestData;

public class App {
    public static void main(String[] args) {
        final int janelaBusca = 7;
        final String API_KEY = System.getenv("NASA_API_KEY");
        int option = -1;
        Scanner leia = new Scanner(System.in);
        List<RequestData> requests = new ArrayList<>();
        Consulta consulta = null;
        do {
            try {
                Utilidades.limpaTela();
                Menu.exibirMenuPrincipal(consulta);
                String entrada = leia.nextLine().trim();
                option = Integer.parseInt(entrada);
                boolean forceClose = false;
                switch (option) {
                    case 1:
                        Utilidades.limpaTela();
                        boolean isInvalidPeriod = true;
                        do {
                            LocalDate START_DATE = null, END_DATE = null;
                            START_DATE = Utilidades.lerData("Informe a data inicial de busca no formato DD/MM/YYYY:", leia);
        
                            forceClose = (START_DATE == null);
                            
                            if(!forceClose) {
                                END_DATE = Utilidades.lerData("Informe a data final de busca no formato DD/MM/YYYY:", leia);
                                
                                forceClose = (END_DATE == null);
        
                                if(!forceClose) {
                                    isInvalidPeriod = !Utilidades.validarPeriodo(START_DATE, END_DATE, janelaBusca);
                                    System.out.println("Realizando busca... Favor aguarde!");
                                    Consulta newConsulta = NasaApi.consultarPeriodo(requests, API_KEY, START_DATE, END_DATE);

                                    if(newConsulta != null) {
                                        consulta = newConsulta;
                                    }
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
                            NeoFeedResponse response = NeoFeedResponse.neoFeedStringParse(consulta.getResponse());
                            List<AsteroideModel> todosAsteroides = response.asteroidesPorData()
                                .values()
                                .stream()
                                .flatMap(List::stream)
                                .toList();
                            Asteroide.exibirAsteroids(todosAsteroides);
                        }
                        Utilidades.aguardarEnter(leia);
                        break;
                    case 3:
                        Utilidades.limpaTela();
                        if (consulta == null) {
                            System.out.println("A consulta de asteroides está vazia. Faça uma primeira consulta através da opção 1!");
                            Utilidades.aguardarEnter(leia);
                        } else {
                            String idAsteroide = "";
                            AsteroideModel asteroideConsultado = null;
                            do {
                                idAsteroide = Utilidades.lerId("Informe o ID do asteroide a ser comparado: ", leia);
        
                                forceClose = (idAsteroide == null);
        
                                if(!forceClose) {
                                    asteroideConsultado = Asteroide.findAteroideByID(consulta, idAsteroide);
                                    if(asteroideConsultado == null) {
                                        System.out.println("Asteroide não encontrado.");
                                        Utilidades.aguardarEnter(leia);
                                    }
                                }
                            } while (!forceClose && asteroideConsultado == null);

                            if(!forceClose) {
                                Utilidades.limpaTela();
                                Asteroide.consultarDetalhes(asteroideConsultado);
                                Utilidades.aguardarEnter(leia);
                            }
                        }
                        break;
                    case 4:
                        Utilidades.limpaTela();
                        if (consulta == null) {
                            System.out.println("A consulta de asteroides está vazia. Faça uma primeira consulta através da opção 1!");
                            Utilidades.aguardarEnter(leia);
                        } else {
                            List<AsteroideModel> asteroidesPerigosos = Asteroide.filtrarPerigosos(consulta);
                            Asteroide.exibirAsteroids(asteroidesPerigosos);
                            Utilidades.aguardarEnter(leia);
                        }
                        break;
                    case 5:
                        Utilidades.limpaTela();
                        if (consulta == null) {
                            System.out.println("A consulta de asteroides está vazia. Faça uma primeira consulta através da opção 1!");
                            Utilidades.aguardarEnter(leia);
                        } else {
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
                        }
                        break;
                    case 6:
                        Utilidades.limpaTela();
                        if (consulta == null) {
                            System.out.println("A consulta de asteroides está vazia. Faça uma primeira consulta através da opção 1!");
                            Utilidades.aguardarEnter(leia);
                        } else {
                            String firstId = null, secondId = null;
                            AsteroideModel firstAsteroide = null, secondAsteroide = null;
                            do {
                                firstId = Utilidades.lerId("Informe o ID do 1º asteroide:", leia);
                                
                                forceClose = (firstId == null);
                                
                                if(!forceClose){
                                    firstAsteroide = Asteroide.findAteroideByID(consulta, firstId);
                                    
                                    if(firstAsteroide == null) {
                                        System.out.println("Asteroide não encontrado.");
                                        Utilidades.aguardarEnter(leia);
                                    }
                                }
                            } while (!forceClose && firstAsteroide == null);
                            
                            while (!forceClose && secondAsteroide == null) {
                                secondId = Utilidades.lerId("Informe o ID do 2º asteroide:", leia);
                                
                                forceClose = (secondId == null);

                                if(!forceClose) {
                                    secondAsteroide = Asteroide.findAteroideByID(consulta, secondId);
        
                                    if(secondAsteroide == null) {
                                        System.out.println("Asteroide não encontrado.");
                                        Utilidades.aguardarEnter(leia);
                                    }
                                }
                            }
                            if(firstAsteroide != null && secondAsteroide != null) {
                                List<AsteroideModel> asteroidesComparados = new ArrayList<>();
                                asteroidesComparados.add(firstAsteroide);
                                asteroidesComparados.add(secondAsteroide);
                                Utilidades.limpaTela();
                                Estatistica.exibirComparacaoAsteroides(asteroidesComparados);
                                Utilidades.aguardarEnter(leia);
                            }
                        }
                        break;
                    case 7:
                        Utilidades.limpaTela();
                        if (consulta == null) {
                            System.out.println("A consulta de asteroides está vazia. Faça uma primeira consulta através da opção 1!");
                            Utilidades.aguardarEnter(leia);
                        } else {
                            Utilidades.limpaTela();
                            Estatistica.exibirRelatorio(consulta);
                            Utilidades.aguardarEnter(leia);
                        }
                        break;
                    case 8:
                        Utilidades.limpaTela();
                        Desempenho.exibirMetricas(requests);
                        Utilidades.aguardarEnter(leia);
                        break;
                    case 9:
                        Utilidades.limpaTela();
                        if (consulta == null) {
                            System.out.println("A consulta de asteroides está vazia. Faça uma primeira consulta através da opção 1!");
                            Utilidades.aguardarEnter(leia);
                        } else {
                            String idAsteroide = "";
                            AsteroideModel asteroideComparado = null;
                            do {
                                idAsteroide = Utilidades.lerId("Informe o ID do asteroide a ser comparado: ", leia);
        
                                forceClose = (idAsteroide == null);
        
                                if(!forceClose) {
                                    asteroideComparado = Asteroide.findAteroideByID(consulta, idAsteroide);
                                    if(asteroideComparado == null) {
                                        System.out.println("Asteroide não encontrado.");
                                        Utilidades.aguardarEnter(leia);
                                    }
                                }
                            } while (!forceClose && asteroideComparado == null);

                            if(!forceClose) {
                                Utilidades.limpaTela();
                                Asteroide.compararDimensoes(asteroideComparado);
                                Utilidades.aguardarEnter(leia);
                            }
                        }
                        break;
                    case 10:
                        Utilidades.limpaTela();
                        if (consulta == null) {
                            System.out.println("A consulta de asteroides está vazia. Faça uma primeira consulta através da opção 1!");
                            Utilidades.aguardarEnter(leia);
                        } else {
                            System.out.println("10 - Historico de aproximacoes");
                            Utilidades.aguardarEnter(leia);
                        }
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
                System.out.println(e);
                Utilidades.aguardarEnter(leia);
                Utilidades.limpaTela();
            }
        } while(option != 0);
        
        leia.close();
    }
}

