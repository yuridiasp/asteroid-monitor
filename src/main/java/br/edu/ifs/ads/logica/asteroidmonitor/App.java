package br.edu.ifs.ads.logica.asteroidmonitor;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

import br.edu.ifs.ads.logica.asteroidmonitor.model.AsteroideModel;
import br.edu.ifs.ads.logica.asteroidmonitor.model.Consulta;
import br.edu.ifs.ads.logica.asteroidmonitor.model.Navigation;
import br.edu.ifs.ads.logica.asteroidmonitor.model.NeoFeedResponse;
import br.edu.ifs.ads.logica.asteroidmonitor.model.NeoLookupResponse;
import br.edu.ifs.ads.logica.asteroidmonitor.model.RequestData;

public class App {
    public static void main(String[] args) {
        Utilidades.limpaTela();
        final int janelaBusca = 7;
        final String API_KEY = System.getenv("NASA_API_KEY");
        int option = -1;
        Scanner sc = new Scanner(System.in);
        List<RequestData> requests = new ArrayList<>();
        Consulta consultaFEED = null, consultaLOOKUP = null, consultaHealthCheck = null;
        consultaHealthCheck = NasaApi.healthCheck(requests, API_KEY);
        do {
            try {
                Utilidades.limpaTela();
                Menu.exibirMenuPrincipal(consultaFEED, consultaHealthCheck);
                String entrada = sc.nextLine().trim();
                option = Integer.parseInt(entrada);
                boolean forceClose = false;

                switch (option) {
                    case 1:
                        Utilidades.limpaTela();
                        boolean isInvalidPeriod = true;
                        do {
                            LocalDate START_DATE = null, END_DATE = null;
                            START_DATE = Utilidades.lerData("Informe a data inicial de busca no formato DD/MM/YYYY:", sc);
        
                            forceClose = (START_DATE == null);
                            
                            if(!forceClose) {
                                END_DATE = Utilidades.lerData("Informe a data final de busca no formato DD/MM/YYYY:", sc);
                                
                                forceClose = (END_DATE == null);
        
                                if(!forceClose) {
                                    try {
                                        isInvalidPeriod = !Utilidades.validarPeriodo(START_DATE, END_DATE, janelaBusca);
                                        
                                        if(!isInvalidPeriod) {
                                            System.out.println("Realizando busca... Favor aguarde!");
        
                                            Consulta newconsultaFEED = NasaApi.consultarPeriodo(requests, API_KEY, START_DATE, END_DATE, sc);
        
                                            if(newconsultaFEED != null) {
                                                consultaFEED = newconsultaFEED;
                                            }
                                        } else {
                                            Utilidades.limpaTela();
                                            System.out.println("Período informado superior à janela de " + janelaBusca + " dias.");
                                            Utilidades.aguardarEnter(sc);
                                        }
                                    } catch(IllegalArgumentException e) {
                                        Utilidades.limpaTela();
                                        System.out.println(e.getMessage());
                                        Utilidades.aguardarEnter(sc);
                                    } catch (Exception e) {
                                        Utilidades.limpaTela();
                                        System.out.println("Erro durante a execução da operação.");
                                        e.printStackTrace();
                                        Utilidades.aguardarEnter(sc);
                                    }
                                }
                            }
                        } while (isInvalidPeriod && !forceClose);
                        break;
                    case 2:
                        Utilidades.limpaTela();
                        if(consultaFEED == null) {
                            System.out.println("A consulta de asteroides está vazia. Faça uma primeira consultaFEED através da opção 1!");
                        } else {
                            NeoFeedResponse response = NeoFeedResponse.neoFeedStringParse(consultaFEED.getResponse());
                            List<AsteroideModel> todosAsteroides = response.asteroidesPorData()
                                .values()
                                .stream()
                                .flatMap(List::stream)
                                .toList();
                            Asteroide.exibirAsteroids(todosAsteroides);
                        }
                        Utilidades.aguardarEnter(sc);
                        break;
                    case 3:
                        Utilidades.limpaTela();
                        if (consultaFEED == null) {
                            System.out.println("A consulta de asteroides está vazia. Faça uma primeira consultaFEED através da opção 1!");
                            Utilidades.aguardarEnter(sc);
                        } else {
                            String idAsteroide = "";
                            AsteroideModel asteroideConsultado = null;
                            do {
                                idAsteroide = Utilidades.lerId("Informe o ID do asteroide a ser comparado: ", sc);
        
                                forceClose = (idAsteroide == null);
        
                                if(!forceClose) {
                                    Utilidades.limpaTela();
                                    asteroideConsultado =Asteroide.consultarDetalhes(consultaFEED, idAsteroide);
                                    Utilidades.aguardarEnter(sc);
                                }
                            } while (!forceClose && asteroideConsultado == null);
                        }
                        break;
                    case 4:
                        Utilidades.limpaTela();
                        if (consultaFEED == null) {
                            System.out.println("A consulta de asteroides está vazia. Faça uma primeira consultaFEED através da opção 1!");
                            Utilidades.aguardarEnter(sc);
                        } else {
                            List<AsteroideModel> asteroidesPerigosos = Asteroide.filtrarPerigosos(consultaFEED);
                            Asteroide.exibirAsteroids(asteroidesPerigosos);
                            Utilidades.aguardarEnter(sc);
                        }
                        break;
                    case 5:
                        Utilidades.limpaTela();
                        if (consultaFEED == null) {
                            System.out.println("A consulta de asteroides está vazia. Faça uma primeira consultaFEED através da opção 1!");
                            Utilidades.aguardarEnter(sc);
                        } else {
                            int subOption = -1;
                            do {
                                Utilidades.limpaTela();
                                try {
                                    subOption = -1;
                                    Menu.exibirRankingSubMenu();

                                    String subEntrada = sc.nextLine().trim();
                                    subOption = Integer.parseInt(subEntrada);
                                    switch (subOption) {
                                        case 1:
                                            Utilidades.limpaTela();
                                            Asteroide.ordenarPorDiametro(consultaFEED);
                                            Utilidades.aguardarEnter(sc);
                                            break;
                                        case 2:
                                            Utilidades.limpaTela();
                                            Asteroide.ordenarPorVelocidade(consultaFEED);
                                            Utilidades.aguardarEnter(sc);
                                            break;
                                        case 3:
                                            Utilidades.limpaTela();
                                            Asteroide.ordenarPorDistancia(consultaFEED);
                                            Utilidades.aguardarEnter(sc);
                                            break;
                                        case 0:
                                            Utilidades.limpaTela();
                                            break;
                                        default:
                                            Utilidades.limpaTela();
                                            System.out.println("Opção inválida!");
                                            Utilidades.aguardarEnter(sc);
                                            break;
                                        }
                                } catch(NumberFormatException e) {
                                    Utilidades.limpaTela();
                                    System.out.println("Opção inválida! Digite apenas o número.");
                                    Utilidades.aguardarEnter(sc);
                                } catch (Exception e) {
                                    Utilidades.limpaTela();
                                    System.out.println("Erro durante a execução da operação.");
                                    e.printStackTrace();
                                    Utilidades.aguardarEnter(sc);
                                }
                            } while (subOption != 0);
                        }
                        break;
                    case 6:
                        Utilidades.limpaTela();
                        if (consultaFEED == null) {
                            System.out.println("A consulta de asteroides está vazia. Faça uma primeira consultaFEED através da opção 1!");
                            Utilidades.aguardarEnter(sc);
                        } else {
                            String firstId = null, secondId = null;
                            AsteroideModel firstAsteroide = null, secondAsteroide = null;
                            do {
                                firstId = Utilidades.lerId("Informe o ID do 1º asteroide:", sc);
                                
                                forceClose = (firstId == null);
                                
                                if(!forceClose){
                                    firstAsteroide = Asteroide.findAteroideByID(consultaFEED, firstId);
                                    
                                    if(firstAsteroide == null) {
                                        Utilidades.limpaTela();
                                        System.out.println("Asteroide não encontrado.");
                                        Utilidades.aguardarEnter(sc);
                                    }
                                }
                            } while (!forceClose && firstAsteroide == null);
                            
                            while (!forceClose && secondAsteroide == null) {
                                secondId = Utilidades.lerId("Informe o ID do 2º asteroide:", sc);
                                
                                forceClose = (secondId == null);

                                if(!forceClose) {
                                    secondAsteroide = Asteroide.findAteroideByID(consultaFEED, secondId);
        
                                    if(secondAsteroide == null) {
                                        Utilidades.limpaTela();
                                        System.out.println("Asteroide não encontrado.");
                                        Utilidades.aguardarEnter(sc);
                                    }
                                }
                            }
                            if(firstAsteroide != null && secondAsteroide != null) {
                                List<AsteroideModel> asteroidesComparados = new ArrayList<>();
                                asteroidesComparados.add(firstAsteroide);
                                asteroidesComparados.add(secondAsteroide);
                                Utilidades.limpaTela();
                                Estatistica.exibirComparacaoAsteroides(asteroidesComparados);
                                Utilidades.aguardarEnter(sc);
                            }
                        }
                        break;
                    case 7:
                        Utilidades.limpaTela();
                        if (consultaFEED == null) {
                            System.out.println("A consulta de asteroides está vazia. Faça uma primeira consultaFEED através da opção 1!");
                            Utilidades.aguardarEnter(sc);
                        } else {
                            Utilidades.limpaTela();
                            Estatistica.exibirRelatorio(consultaFEED);
                            Utilidades.aguardarEnter(sc);
                        }
                        break;
                    case 8:
                        Utilidades.limpaTela();
                        Desempenho.exibirMetricas(requests);
                        Utilidades.aguardarEnter(sc);
                        break;
                    case 9:
                        Utilidades.limpaTela();
                        if (consultaFEED == null) {
                            System.out.println("A consulta de asteroides está vazia. Faça uma primeira consultaFEED através da opção 1!");
                            Utilidades.aguardarEnter(sc);
                        } else {
                            String idAsteroide = "";
                            AsteroideModel asteroideComparado = null;
                            do {
                                idAsteroide = Utilidades.lerId("Informe o ID do asteroide a ser comparado: ", sc);
        
                                forceClose = (idAsteroide == null);
        
                                if(!forceClose) {
                                    asteroideComparado = Asteroide.findAteroideByID(consultaFEED, idAsteroide);
                                    if(asteroideComparado == null) {
                                        Utilidades.limpaTela();
                                        System.out.println("Asteroide não encontrado.");
                                        Utilidades.aguardarEnter(sc);
                                    }
                                }
                            } while (!forceClose && asteroideComparado == null);

                            if(!forceClose) {
                                Utilidades.limpaTela();
                                Asteroide.compararDimensoes(asteroideComparado);
                                Utilidades.aguardarEnter(sc);
                            }
                        }
                        break;
                    case 10:
                        int subOption = -1;
                        do {
                            Utilidades.limpaTela();
                            Navigation navAproxList = null;
                            try {
                                subOption = -1;
                                Menu.exibirHistoricoAproximacoesSubMenu(consultaLOOKUP);

                                String subEntrada = sc.nextLine().trim();
                                subOption = Integer.parseInt(subEntrada);
                                switch (subOption) {
                                    case 1:
                                        Utilidades.limpaTela();
                                        String idAsteroide = null;
                                        do {
                                            idAsteroide = Utilidades.lerId("Informe o ID do asteroide a ser buscado: ", sc);
                        
                                            forceClose = (idAsteroide == null);
                                            
                                            if(!forceClose) {
                                                Utilidades.limpaTela();
                                                System.out.println("Realizando busca... Favor aguarde!");
                                                Consulta newconsultaLOOKUP = NasaApi.consultarDetalhes(requests, API_KEY, idAsteroide, sc);

                                                if(newconsultaLOOKUP != null) {
                                                    consultaLOOKUP = newconsultaLOOKUP;
                                                } else {
                                                    Utilidades.limpaTela();
                                                    System.out.printf("Asteroide de ID %s não encontrado.%n", idAsteroide);
                                                    Utilidades.aguardarEnter(sc);
                                                }
                                            }
                                        } while (!forceClose && consultaLOOKUP == null);
                                        break;
                                    case 2:
                                        Utilidades.limpaTela();
                                        if (consultaLOOKUP == null) {
                                            System.out.println("A consulta de asteroides está vazia. Faça uma primeira consulta através da opção 1!");
                                            Utilidades.aguardarEnter(sc);
                                        } else {
                                            NeoLookupResponse response = NeoLookupResponse.neoLookupStringParse(consultaLOOKUP.getResponse());
                                            int subOptionNivel3 = -1;

                                            if(navAproxList == null)
                                                navAproxList = new Navigation(response.aproximacoes().size());
                                            
                                            do {
                                                Utilidades.limpaTela();
                                                try {
                                                    subOptionNivel3 = -1;

                                                    navAproxList = Asteroide.hAListarTodasAproximacoes(response, navAproxList);

                                                    String subEntradaNivel3 = sc.nextLine().trim();
                                                    subOptionNivel3 = Integer.parseInt(subEntradaNivel3);
                                                
                                                    switch (subOptionNivel3) {
                                                        case 1:
                                                            if(navAproxList.canNextPage())
                                                                navAproxList.goToNextPage();
                                                            else {
                                                                Utilidades.limpaTela();
                                                                System.out.println("Opção indisponível.");
                                                                Utilidades.aguardarEnter(sc);
                                                            }
                                                            break;
                                                        case 2:
                                                            if(navAproxList.canPreviousPage())
                                                                navAproxList.goToPreviousPage();
                                                            else {
                                                                Utilidades.limpaTela();
                                                                System.out.println("Opção indisponível.");
                                                                Utilidades.aguardarEnter(sc);
                                                            }
                                                            break;
                                                        case 0:
                                                            break;
                                                        default:
                                                            Utilidades.limpaTela();
                                                            System.out.println("Opção inválida!");
                                                            Utilidades.aguardarEnter(sc);
                                                            break;
                                                        }
                                                } catch(NumberFormatException e) {
                                                    Utilidades.limpaTela();
                                                    System.out.println("Opção inválida! Digite apenas números.");
                                                    Utilidades.aguardarEnter(sc);
                                                } catch (Exception e) {
                                                    Utilidades.limpaTela();
                                                    System.out.println("Erro durante a execução da operação.");
                                                    e.printStackTrace();
                                                    Utilidades.aguardarEnter(sc);
                                                }
                                            } while (subOptionNivel3 != 0);
                                        }
                                        break;
                                    case 3:
                                        Utilidades.limpaTela();
                                        if (consultaLOOKUP == null) {
                                            System.out.println("A consulta de asteroides está vazia. Faça uma primeira consulta através da opção 1!");
                                            Utilidades.aguardarEnter(sc);
                                        } else {
                                            NeoLookupResponse response = NeoLookupResponse.neoLookupStringParse(consultaLOOKUP.getResponse());
                                            int subOptionNivel3 = -1;

                                            if(navAproxList == null)
                                                navAproxList = new Navigation(response.aproximacoes().size());

                                            do {
                                                Utilidades.limpaTela();
                                                try {
                                                    subOptionNivel3 = -1;
                                                    
                                                    navAproxList = Asteroide.hAListarAproximacoesPassadas(response, navAproxList);

                                                    String subEntradaNivel3 = sc.nextLine().trim();
                                                    subOptionNivel3 = Integer.parseInt(subEntradaNivel3);
                                                
                                                    switch (subOptionNivel3) {
                                                        case 1:
                                                            if(navAproxList.canNextPage())
                                                                navAproxList.goToNextPage();
                                                            else {
                                                                Utilidades.limpaTela();
                                                                System.out.println("Opção indisponível.");
                                                                Utilidades.aguardarEnter(sc);
                                                            }
                                                            break;
                                                        case 2:
                                                            if(navAproxList.canPreviousPage())
                                                                navAproxList.goToPreviousPage();
                                                            else {
                                                                Utilidades.limpaTela();
                                                                System.out.println("Opção indisponível.");
                                                                Utilidades.aguardarEnter(sc);
                                                            }
                                                            break;
                                                        case 0:
                                                            break;
                                                        default:
                                                            Utilidades.limpaTela();
                                                            System.out.println("Opção inválida!");
                                                            Utilidades.aguardarEnter(sc);
                                                            break;
                                                        }
                                                        
                                                } catch(NumberFormatException e) {
                                                    Utilidades.limpaTela();
                                                    System.out.println("Opção inválida! Digite apenas números.");
                                                    Utilidades.aguardarEnter(sc);
                                                } catch (Exception e) {
                                                    Utilidades.limpaTela();
                                                    System.out.println("Erro durante a execução da operação.");
                                                    e.printStackTrace();
                                                    Utilidades.aguardarEnter(sc);
                                                }
                                            } while (subOptionNivel3 != 0);
                                        }
                                        break;
                                    case 4:
                                        Utilidades.limpaTela();
                                        if (consultaLOOKUP == null) {
                                            System.out.println("A consulta de asteroides está vazia. Faça uma primeira consulta através da opção 1!");
                                            Utilidades.aguardarEnter(sc);
                                        } else {
                                            NeoLookupResponse response = NeoLookupResponse.neoLookupStringParse(consultaLOOKUP.getResponse());
                                            int subOptionNivel3 = -1;

                                            if(navAproxList == null)
                                                navAproxList = new Navigation(response.aproximacoes().size());

                                            do {
                                                Utilidades.limpaTela();
                                                try {
                                                    subOptionNivel3 = -1;
                                                    
                                                    navAproxList = Asteroide.hAListarAproximacoesFuturas(response, navAproxList);

                                                    String subEntradaNivel3 = sc.nextLine().trim();
                                                    subOptionNivel3 = Integer.parseInt(subEntradaNivel3);
                                                
                                                    switch (subOptionNivel3) {
                                                        case 1:
                                                            if(navAproxList.canNextPage())
                                                                navAproxList.goToNextPage();
                                                            else {
                                                                Utilidades.limpaTela();
                                                                System.out.println("Opção indisponível.");
                                                                Utilidades.aguardarEnter(sc);
                                                            }
                                                            break;
                                                        case 2:
                                                            if(navAproxList.canPreviousPage())
                                                                navAproxList.goToPreviousPage();
                                                            else {
                                                                Utilidades.limpaTela();
                                                                System.out.println("Opção indisponível.");
                                                                Utilidades.aguardarEnter(sc);
                                                            }
                                                            break;
                                                        case 0:
                                                            break;
                                                        default:
                                                            Utilidades.limpaTela();
                                                            System.out.println("Opção inválida!");
                                                            Utilidades.aguardarEnter(sc);
                                                            break;
                                                    }
                                                } catch(NumberFormatException e) {
                                                    Utilidades.limpaTela();
                                                    System.out.println("Opção inválida! Digite apenas números.");
                                                    Utilidades.aguardarEnter(sc);
                                                } catch(Exception e) {
                                                    Utilidades.limpaTela();
                                                    System.out.println("Erro durante a execução da operação.");
                                                    e.printStackTrace();
                                                    Utilidades.aguardarEnter(sc);
                                                }
                                            } while (subOptionNivel3 != 0);
                                        }
                                        break;
                                    case 5:
                                        Utilidades.limpaTela();
                                        if (consultaLOOKUP == null) {
                                            System.out.println("A consulta de asteroides está vazia. Faça uma primeira consulta através da opção 1!");
                                            Utilidades.aguardarEnter(sc);
                                        } else {
                                            Utilidades.limpaTela();
                                            boolean isInvalidPeriodNivel3 = true;
                                            LocalDate haSTART_DATE, haEND_DATE;
                                            do {
                                                haSTART_DATE = null;
                                                haEND_DATE = null;
                                                haSTART_DATE = Utilidades.lerData("Informe a data inicial de busca no formato DD/MM/YYYY:", sc);
                            
                                                forceClose = (haSTART_DATE == null);
                                                
                                                if(!forceClose) {
                                                    haEND_DATE = Utilidades.lerData("Informe a data final de busca no formato DD/MM/YYYY:", sc);
                                                    
                                                    forceClose = (haEND_DATE == null);
                            
                                                    if(!forceClose) {
                                                        try {
                                                            isInvalidPeriodNivel3 = !Utilidades.validarPeriodo(haSTART_DATE, haEND_DATE);
                                                        } catch (Exception e) {
                                                            Utilidades.limpaTela();
                                                            System.out.println(e.getMessage());
                                                            Utilidades.aguardarEnter(sc);
                                                        }
                                                    }
                                                }
                                            } while (isInvalidPeriodNivel3 && !forceClose);
                                            if (!forceClose) {
                                                NeoLookupResponse response = NeoLookupResponse.neoLookupStringParse(consultaLOOKUP.getResponse());
                                                int subOptionNivel3 = 0;

                                                if(navAproxList == null)
                                                    navAproxList = new Navigation(response.aproximacoes().size());

                                                do {
                                                    Utilidades.limpaTela();
                                                    try {
                                                        navAproxList = Asteroide.hAConsultarProximacoesPorPeriodo(response, haSTART_DATE, haEND_DATE, navAproxList);
                                                        
                                                        if (navAproxList.getTotalRegistros() > 0) {
                                                            String subEntradaNivel3 = sc.nextLine().trim();
                                                            subOptionNivel3 = Integer.parseInt(subEntradaNivel3);
                                                        
                                                            switch (subOptionNivel3) {
                                                                case 1:
                                                                    if(navAproxList.canNextPage())
                                                                        navAproxList.goToNextPage();
                                                                    else {
                                                                        Utilidades.limpaTela();
                                                                        System.out.println("Opção indisponível.");
                                                                        Utilidades.aguardarEnter(sc);
                                                                    }
                                                                    break;
                                                                case 2:
                                                                    if(navAproxList.canPreviousPage())
                                                                        navAproxList.goToPreviousPage();
                                                                    else {
                                                                        Utilidades.limpaTela();
                                                                        System.out.println("Opção indisponível.");
                                                                        Utilidades.aguardarEnter(sc);
                                                                    }
                                                                    break;
                                                                case 0:
                                                                    break;
                                                                default:
                                                                    Utilidades.limpaTela();
                                                                    System.out.println("Opção inválida!");
                                                                    Utilidades.aguardarEnter(sc);
                                                                    break;
                                                            }
                                                        } else {
                                                            Utilidades.aguardarEnter(sc);
                                                        }
                                                    } catch(NumberFormatException e) {
                                                        Utilidades.limpaTela();
                                                        System.out.println("Opção inválida! Digite apenas números.");
                                                        Utilidades.aguardarEnter(sc);
                                                    } catch (Exception e) {
                                                        Utilidades.limpaTela();
                                                        System.out.println("Erro durante a execução da operação.");
                                                        e.printStackTrace();
                                                        Utilidades.aguardarEnter(sc);
                                                    }
                                                } while (subOptionNivel3 != 0);
                                            }
                                        }
                                        break;
                                    case 6:
                                        Utilidades.limpaTela();
                                        if (consultaLOOKUP == null) {
                                            System.out.println("A consulta de asteroides está vazia. Faça uma primeira consulta através da opção 1!");
                                            Utilidades.aguardarEnter(sc);
                                        } else {
                                            NeoLookupResponse response = NeoLookupResponse.neoLookupStringParse(consultaLOOKUP.getResponse());
                                            Estatistica.hAExibirEstatisticasHistoricas(response);
                                            Utilidades.aguardarEnter(sc);
                                        }
                                        break;
                                    case 0:
                                        Utilidades.limpaTela();
                                        break;
                                    default:
                                        Utilidades.limpaTela();
                                        System.out.println("Opção inválida!");
                                        Utilidades.aguardarEnter(sc);
                                        break;
                                    }
                            } catch (NumberFormatException e) {
                                Utilidades.limpaTela();
                                System.out.println("Opção inválida! Digite apenas o número.");
                                Utilidades.aguardarEnter(sc);
                            } catch (Exception e) {
                                Utilidades.limpaTela();
                                System.out.println("Erro durante a execução da operação.");
                                e.printStackTrace();
                            }
                        } while (subOption != 0);
                        break;
                    case 0:
                        Utilidades.limpaTela();
                        System.out.println("===================[ FIM ]==================");
                        break;
                    default:
                        Utilidades.limpaTela();
                        System.out.println("Opção inválida!");
                        Utilidades.aguardarEnter(sc);
                        break;
                }
            } catch(NumberFormatException e) {
                Utilidades.limpaTela();
                System.out.println("Opção inválida! Digite apenas o número.");
                Utilidades.aguardarEnter(sc);
            } catch (Exception e) {
                Utilidades.limpaTela();
                System.out.println("Erro durante a execução da operação.");
                System.out.println(e);
            }
        } while(option != 0);
        
        sc.close();
    }
}

