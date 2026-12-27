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
        final int janelaBusca = 7;
        final String API_KEY = System.getenv("NASA_API_KEY");
        int option = -1;
        Scanner leia = new Scanner(System.in);
        List<RequestData> requests = new ArrayList<>();
        Consulta consultaFEED = null, consultaLOOKUP = new Consulta();
        consultaLOOKUP.setResponse(TestJson.RetornaJSONLOOKUPFicticio());
        do {
            try {
                Utilidades.limpaTela();
                Menu.exibirMenuPrincipal(consultaFEED);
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
                                    try {
                                        isInvalidPeriod = !Utilidades.validarPeriodo(START_DATE, END_DATE, janelaBusca);
                                        System.out.println("Realizando busca... Favor aguarde!");
                                        Consulta newconsultaFEED = NasaApi.consultarPeriodo(requests, API_KEY, START_DATE, END_DATE);
    
                                        if(newconsultaFEED != null) {
                                            consultaFEED = newconsultaFEED;
                                        }
                                    } catch (Exception e) {
                                        System.out.println(e.getLocalizedMessage());
                                        Utilidades.aguardarEnter(leia);
                                    }
                                }
                            }
                        } while (isInvalidPeriod && !forceClose);
                        if (consultaFEED != null) {
                            Utilidades.limpaTela();
                            System.out.println(consultaFEED.toString());;
                            Utilidades.aguardarEnter(leia);
                        }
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
                        Utilidades.aguardarEnter(leia);
                        break;
                    case 3:
                        Utilidades.limpaTela();
                        if (consultaFEED == null) {
                            System.out.println("A consulta de asteroides está vazia. Faça uma primeira consultaFEED através da opção 1!");
                            Utilidades.aguardarEnter(leia);
                        } else {
                            String idAsteroide = "";
                            AsteroideModel asteroideConsultado = null;
                            do {
                                idAsteroide = Utilidades.lerId("Informe o ID do asteroide a ser comparado: ", leia);
        
                                forceClose = (idAsteroide == null);
        
                                if(!forceClose) {
                                    asteroideConsultado = Asteroide.findAteroideByID(consultaFEED, idAsteroide);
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
                        if (consultaFEED == null) {
                            System.out.println("A consulta de asteroides está vazia. Faça uma primeira consultaFEED através da opção 1!");
                            Utilidades.aguardarEnter(leia);
                        } else {
                            List<AsteroideModel> asteroidesPerigosos = Asteroide.filtrarPerigosos(consultaFEED);
                            Asteroide.exibirAsteroids(asteroidesPerigosos);
                            Utilidades.aguardarEnter(leia);
                        }
                        break;
                    case 5:
                        Utilidades.limpaTela();
                        if (consultaFEED == null) {
                            System.out.println("A consulta de asteroides está vazia. Faça uma primeira consultaFEED através da opção 1!");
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
                                            Asteroide.ordenarPorDiametro(consultaFEED);
                                            Utilidades.aguardarEnter(leia);
                                            break;
                                        case 2:
                                            Utilidades.limpaTela();
                                            Asteroide.ordenarPorVelocidade(consultaFEED);
                                            Utilidades.aguardarEnter(leia);
                                            break;
                                        case 3:
                                            Utilidades.limpaTela();
                                            Asteroide.ordenarPorDistancia(consultaFEED);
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
                        if (consultaFEED == null) {
                            System.out.println("A consulta de asteroides está vazia. Faça uma primeira consultaFEED através da opção 1!");
                            Utilidades.aguardarEnter(leia);
                        } else {
                            String firstId = null, secondId = null;
                            AsteroideModel firstAsteroide = null, secondAsteroide = null;
                            do {
                                firstId = Utilidades.lerId("Informe o ID do 1º asteroide:", leia);
                                
                                forceClose = (firstId == null);
                                
                                if(!forceClose){
                                    firstAsteroide = Asteroide.findAteroideByID(consultaFEED, firstId);
                                    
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
                                    secondAsteroide = Asteroide.findAteroideByID(consultaFEED, secondId);
        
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
                        if (consultaFEED == null) {
                            System.out.println("A consulta de asteroides está vazia. Faça uma primeira consultaFEED através da opção 1!");
                            Utilidades.aguardarEnter(leia);
                        } else {
                            Utilidades.limpaTela();
                            Estatistica.exibirRelatorio(consultaFEED);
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
                        if (consultaFEED == null) {
                            System.out.println("A consulta de asteroides está vazia. Faça uma primeira consultaFEED através da opção 1!");
                            Utilidades.aguardarEnter(leia);
                        } else {
                            String idAsteroide = "";
                            AsteroideModel asteroideComparado = null;
                            do {
                                idAsteroide = Utilidades.lerId("Informe o ID do asteroide a ser comparado: ", leia);
        
                                forceClose = (idAsteroide == null);
        
                                if(!forceClose) {
                                    asteroideComparado = Asteroide.findAteroideByID(consultaFEED, idAsteroide);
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
                        int subOption = -1;
                        do {
                            Utilidades.limpaTela();
                            Navigation navAproxList = null;
                            try {
                                subOption = -1;
                                Menu.exibirHistoricoAproximacoesSubMenu(consultaLOOKUP);

                                String subEntrada = leia.nextLine().trim();
                                subOption = Integer.parseInt(subEntrada);
                                switch (subOption) {
                                    case 1:
                                        Utilidades.limpaTela();
                                        String idAsteroide = null;
                                        do {
                                            idAsteroide = Utilidades.lerId("Informe o ID do asteroide a ser buscado: ", leia);
                        
                                            forceClose = (idAsteroide == null);
                                            
                                            if(!forceClose) {
                                                System.out.println("Realizando busca... Favor aguarde!");
                                                Consulta newconsultaLOOKUP = NasaApi.consultarDetalhes(requests, API_KEY, idAsteroide);

                                                if(newconsultaLOOKUP != null) {
                                                    consultaLOOKUP = newconsultaLOOKUP;
                                                } else {
                                                    System.out.printf("Asteroide de ID %s não encontrado.%n", idAsteroide);
                                                    Utilidades.aguardarEnter(leia);
                                                }
                                            }
                                        } while (!forceClose && consultaLOOKUP == null);

                                        if (consultaLOOKUP != null) {
                                            Utilidades.limpaTela();
                                            System.out.println(consultaLOOKUP.toString());;
                                            Utilidades.aguardarEnter(leia);
                                        }
                                        break;
                                    case 2:
                                        Utilidades.limpaTela();
                                        if (consultaLOOKUP == null) {
                                            System.out.println("A consulta de asteroides está vazia. Faça uma primeira consulta através da opção 1!");
                                            Utilidades.aguardarEnter(leia);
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

                                                    String subEntradaNivel3 = leia.nextLine().trim();
                                                    subOptionNivel3 = Integer.parseInt(subEntradaNivel3);
                                                
                                                    switch (subOptionNivel3) {
                                                        case 1:
                                                            if(navAproxList.canNextPage())
                                                                navAproxList.goToNextPage();
                                                            else {
                                                                System.out.println("Opção indisponível.");
                                                                Utilidades.aguardarEnter(leia);
                                                            }
                                                            break;
                                                        case 2:
                                                            if(navAproxList.canPreviousPage())
                                                                navAproxList.goToPreviousPage();
                                                            else {
                                                                System.out.println("Opção indisponível.");
                                                                Utilidades.aguardarEnter(leia);
                                                            }
                                                            break;
                                                        case 0:
                                                            break;
                                                        default:
                                                            System.out.println("Opção inválida!");
                                                            Utilidades.aguardarEnter(leia);
                                                            break;
                                                    }
                                                } catch (Exception e) {
                                                    System.out.println("Opção inválida! Digite apenas números.");
                                                }
                                            } while (subOptionNivel3 != 0);
                                        }
                                        break;
                                    case 3:
                                        Utilidades.limpaTela();
                                        if (consultaLOOKUP == null) {
                                            System.out.println("A consulta de asteroides está vazia. Faça uma primeira consulta através da opção 1!");
                                            Utilidades.aguardarEnter(leia);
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

                                                    String subEntradaNivel3 = leia.nextLine().trim();
                                                    subOptionNivel3 = Integer.parseInt(subEntradaNivel3);
                                                
                                                    switch (subOptionNivel3) {
                                                        case 1:
                                                            if(navAproxList.canNextPage())
                                                                navAproxList.goToNextPage();
                                                            else {
                                                                System.out.println("Opção indisponível.");
                                                                Utilidades.aguardarEnter(leia);
                                                            }
                                                            break;
                                                        case 2:
                                                            if(navAproxList.canPreviousPage())
                                                                navAproxList.goToPreviousPage();
                                                            else {
                                                                System.out.println("Opção indisponível.");
                                                                Utilidades.aguardarEnter(leia);
                                                            }
                                                            break;
                                                        case 0:
                                                            break;
                                                        default:
                                                            System.out.println("Opção inválida!");
                                                            Utilidades.aguardarEnter(leia);
                                                            break;
                                                    }
                                                } catch (Exception e) {
                                                    System.out.println("Opção inválida! Digite apenas números.");
                                                }
                                            } while (subOptionNivel3 != 0);
                                        }
                                        break;
                                    case 4:
                                        Utilidades.limpaTela();
                                        if (consultaLOOKUP == null) {
                                            System.out.println("A consulta de asteroides está vazia. Faça uma primeira consulta através da opção 1!");
                                            Utilidades.aguardarEnter(leia);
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

                                                    String subEntradaNivel3 = leia.nextLine().trim();
                                                    subOptionNivel3 = Integer.parseInt(subEntradaNivel3);
                                                
                                                    switch (subOptionNivel3) {
                                                        case 1:
                                                            if(navAproxList.canNextPage())
                                                                navAproxList.goToNextPage();
                                                            else {
                                                                System.out.println("Opção indisponível.");
                                                                Utilidades.aguardarEnter(leia);
                                                            }
                                                            break;
                                                        case 2:
                                                            if(navAproxList.canPreviousPage())
                                                                navAproxList.goToPreviousPage();
                                                            else {
                                                                System.out.println("Opção indisponível.");
                                                                Utilidades.aguardarEnter(leia);
                                                            }
                                                            break;
                                                        case 0:
                                                            break;
                                                        default:
                                                            System.out.println("Opção inválida!");
                                                            Utilidades.aguardarEnter(leia);
                                                            break;
                                                    }
                                                } catch (Exception e) {
                                                    System.out.println("Opção inválida! Digite apenas números.");
                                                }
                                            } while (subOptionNivel3 != 0);
                                        }
                                        break;
                                    case 5:
                                        Utilidades.limpaTela();
                                        if (consultaLOOKUP == null) {
                                            System.out.println("A consulta de asteroides está vazia. Faça uma primeira consulta através da opção 1!");
                                            Utilidades.aguardarEnter(leia);
                                        } else {
                                            Utilidades.limpaTela();
                                            boolean isInvalidPeriodNivel3 = true;
                                            LocalDate haSTART_DATE, haEND_DATE;
                                            do {
                                                haSTART_DATE = null;
                                                haEND_DATE = null;
                                                haSTART_DATE = Utilidades.lerData("Informe a data inicial de busca no formato DD/MM/YYYY:", leia);
                            
                                                forceClose = (haSTART_DATE == null);
                                                
                                                if(!forceClose) {
                                                    haEND_DATE = Utilidades.lerData("Informe a data final de busca no formato DD/MM/YYYY:", leia);
                                                    
                                                    forceClose = (haEND_DATE == null);
                            
                                                    if(!forceClose) {
                                                        try {
                                                            isInvalidPeriodNivel3 = !Utilidades.validarPeriodo(haSTART_DATE, haEND_DATE);
                                                        } catch (Exception e) {
                                                            System.out.println(e.getMessage());
                                                            Utilidades.aguardarEnter(leia);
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
                                                            String subEntradaNivel3 = leia.nextLine().trim();
                                                            subOptionNivel3 = Integer.parseInt(subEntradaNivel3);
                                                        
                                                            switch (subOptionNivel3) {
                                                                case 1:
                                                                    if(navAproxList.canNextPage())
                                                                        navAproxList.goToNextPage();
                                                                    else {
                                                                        System.out.println("Opção indisponível.");
                                                                        Utilidades.aguardarEnter(leia);
                                                                    }
                                                                    break;
                                                                case 2:
                                                                    if(navAproxList.canPreviousPage())
                                                                        navAproxList.goToPreviousPage();
                                                                    else {
                                                                        System.out.println("Opção indisponível.");
                                                                        Utilidades.aguardarEnter(leia);
                                                                    }
                                                                    break;
                                                                case 0:
                                                                    break;
                                                                default:
                                                                    System.out.println("Opção inválida!");
                                                                    Utilidades.aguardarEnter(leia);
                                                                    break;
                                                            }
                                                        } else {
                                                            Utilidades.aguardarEnter(leia);
                                                        }
                                                    } catch (Exception e) {
                                                        System.out.println(e.getMessage());
                                                        System.out.println("Opção inválida! Digite apenas números.");
                                                        Utilidades.aguardarEnter(leia);
                                                    }
                                                } while (subOptionNivel3 != 0);
                                            }
                                        }
                                        break;
                                    case 6:
                                        Utilidades.limpaTela();
                                        NeoLookupResponse response = NeoLookupResponse.neoLookupStringParse(consultaLOOKUP.getResponse());
                                        Estatistica.hAExibirEstatisticasHistoricas(response);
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

