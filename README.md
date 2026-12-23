# Asteroid Monitor

Sistema de monitoramento e análise de asteroides próximos à Terra, desenvolvido em Java, com interface de console e integração com a API pública NASA NeoWs (Near Earth Object Web Service).

> **Status:** especificação para desenvolvimento. As funcionalidades descritas são planejadas, não implementadas nem validadas nesta versão do README.

## 1. Contexto acadêmico

| Informação | Descrição |
|---|---|
| Instituição | Instituto Federal de Sergipe (IFS) — Campus Aracaju |
| Curso | Tecnologia em Análise e Desenvolvimento de Sistemas |
| Disciplina | Lógica de Programação — Turma 02-Prática — 2026.2 |
| Professor | Paulo do Amaral Costa |
| Atividade | Atividade Pedagógica Orientada (APO) |
| Modalidade | Trabalho em grupo |
| Entrega | 04/01/2027, via Classroom |
| Integrantes | Yuri Dias Pereira Gomes |

A atividade exige a implementação e o teste de um cliente Java de console, com lógica estruturada, que consuma API pública por meio de HttpClient e Jackson ou Gson. Também prevê organização dos resultados dos testes, análise qualitativa e quantitativa, incluindo latência média, e entrega de código-fonte e vídeo demonstrativo.

## 2. Objetivo

Consultar aproximações de asteroides à Terra, interpretar os dados retornados pela NASA e transformá-los em informações úteis mediante algoritmos de filtragem, ordenação, comparação e estatística.

O programa tem finalidade educacional e informativa. Não realiza cálculos orbitais, não prevê colisões e não constitui um sistema oficial de alerta. A classificação de potencial perigo é reproduzida da NASA e não representa, por si só, previsão de impacto.

## 3. Tecnologias e pré-requisitos

| Tecnologia | Finalidade |
|---|---|
| JDK 21 | Compilação e execução do programa |
| Maven 3.9+ | Gerenciamento de dependências e build |
| `java.net.http.HttpClient` | Requisições HTTP GET |
| Gson 2.13.2 | Leitura e processamento do JSON |
| `Scanner` | Entrada de dados no terminal |
| `LocalDate` e `ChronoUnit` | Validação de datas e intervalos |
| `ArrayList`, arrays e métodos estáticos | Organização e processamento dos dados |
| `System.nanoTime()` | Medição de latência |
| VS Code ou outra IDE | Desenvolvimento |
| Git | Versionamento (opcional) |

Java 21, Maven e Gson são escolhas técnicas do projeto, não exigências específicas de versão do professor. O HttpClient já integra o JDK; não é necessário adicionar uma dependência para ele.

## 4. Escopo e requisitos funcionais

Prioridades: **MVP** = necessário para a primeira versão planejada; **Complementar** = implementar após estabilizar o MVP; **Diferencial** = opcional. Essa classificação é interna ao projeto.

| ID | Requisito | Prioridade | Critério de aceite |
|---|---|---|---|
| RF01 | Consultar asteroides por período | MVP | Datas válidas geram consulta e carregam os registros retornados. |
| RF02 | Listar asteroides encontrados | MVP | Exibe ID, nome, data, diâmetro, velocidade, distância e classificação. |
| RF03 | Consultar detalhes por ID | MVP | Exibe os dados disponíveis do objeto selecionado; informa ID não encontrado. |
| RF04 | Filtrar potencialmente perigosos | MVP | Exibe apenas registros classificados como perigosos pela NASA. |
| RF05 | Identificar maior diâmetro estimado | MVP | Identifica o objeto com maior diâmetro médio estimado entre os registros válidos. |
| RF06 | Identificar maior velocidade relativa | MVP | Identifica a aproximação de maior velocidade, em km/h. |
| RF07 | Identificar aproximação mais próxima | MVP | Identifica a menor distância de aproximação, em km. |
| RF08 | Ranking por diâmetro | Complementar | Ordena asteroides únicos por diâmetro médio decrescente. |
| RF09 | Ranking por velocidade | Complementar | Ordena aproximações por velocidade decrescente. |
| RF10 | Ranking por distância | Complementar | Ordena aproximações pela menor distância primeiro. |
| RF11 | Comparar dois asteroides | Complementar | Exibe lado a lado os dados e diferenças dos registros escolhidos. |
| RF12 | Gerar relatório estatístico | MVP | Apresenta totais, médias, percentuais e extremos com unidades e denominadores claros. |
| RF13 | Comparar dimensões | Diferencial | Calcula proporções em relação a objetos de tamanho conhecido. |
| RF14 | Consultar histórico de aproximações | Diferencial | Consulta o endpoint de detalhes por ID e mostra aproximações disponíveis. |
| RF15 | Analisar desempenho da API | MVP | Exibe tentativas, sucessos, falhas e latências média, mínima e máxima. |

## 5. Requisitos não funcionais

| ID | Requisito |
|---|---|
| RNF01 | Interface exclusivamente de console, com textos legíveis em português. |
| RNF02 | Priorizar programação estruturada: sequência, seleção, repetição e decomposição em métodos. |
| RNF03 | Separar interação, requisições, interpretação de JSON, processamento e métricas. |
| RNF04 | Validar entradas sem encerrar inesperadamente a aplicação. |
| RNF05 | Configurar timeout de conexão e requisição (sugestão: 10 e 20 segundos). |
| RNF06 | Não expor a chave da API no código, logs, vídeo ou repositório. |
| RNF07 | Utilizar HTTPS e registrar falhas de comunicação de forma compreensível. |
| RNF08 | Manter as dependências e instruções de execução documentadas. |
| RNF09 | Não inventar valores ausentes nem inferir perigo ou risco de colisão. |
| RNF10 | Permitir testes determinísticos com JSON fictício/local, além de testes reais de integração. |

### Fora do escopo

Interface gráfica, servidor próprio, banco de dados, autenticação de usuários, Spring Boot, processamento em tempo real contínuo, previsão de impacto e notificações automáticas. A consulta é feita sob demanda; dados e métricas são mantidos em memória durante a sessão.

## 6. Integração com NASA NeoWs

Documentação: <https://api.nasa.gov/>.

Base URL: `https://api.nasa.gov/neo/rest/v1`

| Método | Endpoint | Uso |
|---|---|---|
| GET | `/feed?start_date=YYYY-MM-DD&end_date=YYYY-MM-DD&api_key=CHAVE` | Consulta por período (principal) |
| GET | `/neo/{id}?api_key=CHAVE` | Detalhes e histórico (opcional para o MVP) |
| GET | `/neo/browse?api_key=CHAVE` | Catálogo paginado (fora do MVP) |

Exemplo para teste manual:

```text
https://api.nasa.gov/neo/rest/v1/feed?start_date=2026-12-12&end_date=2026-12-17&api_key=DEMO_KEY
```

`DEMO_KEY` tem limites de uso; recomenda-se obter chave própria gratuitamente no portal da NASA e verificar as condições vigentes. Não incluir chaves privadas em URLs compartilhadas.

### 6.1. Estrutura do retorno

O endpoint `feed` retorna um objeto com `element_count` e `near_earth_objects`, que agrupa os objetos por data. A aplicação deve percorrer as chaves de data, os arrays de asteroides e seus registros de aproximação.

| Campo JSON | Tipo esperado | Utilização |
|---|---|---|
| `id` | string | Identificador do asteroide |
| `name` | string | Nome/designação |
| `absolute_magnitude_h` | número | Magnitude absoluta (detalhes) |
| `estimated_diameter.meters.estimated_diameter_min` | número | Diâmetro mínimo em metros |
| `estimated_diameter.meters.estimated_diameter_max` | número | Diâmetro máximo em metros |
| `is_potentially_hazardous_asteroid` | booleano | Classificação oficial |
| `close_approach_data[].close_approach_date` | string | Data da aproximação |
| `close_approach_data[].relative_velocity.kilometers_per_hour` | string numérica | Velocidade em km/h |
| `close_approach_data[].miss_distance.kilometers` | string numérica | Distância em km |
| `close_approach_data[].orbiting_body` | string | Corpo de referência |
| `nasa_jpl_url` | string | Link para informações do objeto |

Exemplo reduzido, com valores **fictícios**, para desenvolvimento e testes (não representa dados reais da NASA):

```json
{
  "element_count": 1,
  "near_earth_objects": {
    "2026-12-12": [
      {
        "id": "123456",
        "name": "Objeto de teste",
        "absolute_magnitude_h": 22.0,
        "estimated_diameter": {
          "kilometers": {
            "estimated_diameter_min": 0.1,
            "estimated_diameter_max": 0.2
          },
          "meters": {
            "estimated_diameter_min": 100.0,
            "estimated_diameter_max": 200.0
          },
          "miles": {
            "estimated_diameter_min": 0.0621371,
            "estimated_diameter_max": 0.1242742
          },
          "feet": {
            "estimated_diameter_min": 328.084,
            "estimated_diameter_max": 656.168
          }
        },
        "is_potentially_hazardous_asteroid": false,
        "close_approach_data": [
          {
            "close_approach_date": "2026-12-12",
            "relative_velocity": {
              "kilometers_per_second": "11.6666667",
              "kilometers_per_hour": "42000.0",
              "miles_per_hour": "26097.59"
            },
            "miss_distance": {
              "astronomical": "0.023396",
              "lunar": "9.10104",
              "kilometers": "3500000.0",
              "miles": "2174799.1"
            },
            "orbiting_body": "Earth"
          }
        ]
      }
    ]
  }
}

```

### 6.2. Tratamento HTTP

| Situação | Comportamento esperado |
|---|---|
| HTTP 200 e JSON válido | Interpretar e atualizar a consulta em memória. |
| HTTP 400 | Informar parâmetros inválidos. |
| HTTP 401 ou 403 | Orientar verificação da chave e da autorização. |
| HTTP 404 | Informar recurso não localizado. |
| HTTP 429 | Informar limite de requisições atingido; não repetir automaticamente em loop. |
| HTTP 5xx | Informar indisponibilidade do serviço. |
| Timeout ou falha de rede | Informar falha de conexão e retornar ao menu. |
| JSON inválido ou incompatível | Registrar falha de interpretação e preservar os dados anteriores. |

Registrar cada tentativa real de requisição, inclusive quando falhar. Entradas rejeitadas localmente não contam como chamadas à API.

## 7. Regras de negócio

- **RN01 — Datas:** receber datas no formato `dd/MM/yyyy`, validá-las estritamente e converter para ISO `yyyy-MM-dd` na URL.
- **RN02 — Intervalo:** data final não pode anteceder a inicial. Adotar, no MVP, o limite conservador de sete datas consecutivas inclusivas (diferença máxima de seis dias), evitando exceder a janela de consulta. Consultas maiores poderão ser divididas futuramente.
- **RN03 — Unidade de análise:** uma aproximação corresponde a um objeto, uma data/instante de passagem e um corpo de referência. Considerar somente aproximações à Terra dentro do período solicitado. Não assumir que `close_approach_data[0]` seja o registro correto.
- **RN04 — Duplicidade:** contar asteroides únicos pelo ID; para aproximações, deduplicar pelo ID e instante de aproximação quando disponível, com data, corpo e distância como alternativa. Não confundir o total de objetos com o de eventos.
- **RN05 — Classificação:** utilizar exclusivamente `is_potentially_hazardous_asteroid`. Se ausente, marcar como desconhecida; não assumir `false`.
- **RN06 — Diâmetro:** calcular a média aritmética dos limites mínimo e máximo em metros. Trata-se de uma estimativa simplificada, não de medida exata.
- **RN07 — Grandezas:** manter metros, km/h e quilômetros internamente; formatar em português apenas na saída. Não arredondar antes dos cálculos.
- **RN08 — Dados ausentes:** não substituir por zero; apresentar `N/D` e excluir apenas dos cálculos que dependem do campo indisponível. Validar valores finitos, não negativos e limites de diâmetro coerentes.
- **RN09 — Consulta ativa:** uma consulta bem-sucedida substitui os dados anteriores, inclusive quando não houver resultados. Uma consulta com falha preserva o conjunto anterior, identificando o período ainda ativo.
- **RN10 — Pré-condição:** opções de processamento devem solicitar uma consulta inicial quando não houver dados carregados. Distinguir consulta inexistente de consulta válida sem resultados.
- **RN11 — Ordenação:** diâmetro e velocidade em ordem decrescente; distância em ordem crescente. Desempatar por ID e data/instante para resultados consistentes.
- **RN12 — Comparação:** selecionar os registros explicitamente quando um ID possuir mais de uma aproximação. Comparar grandezas equivalentes e indicar campos ausentes.
- **RN13 — Estatísticas:** evitar divisão por zero. Se não houver valores válidos, exibir `N/D` e informar a quantidade de registros considerados.
- **RN14 — Métricas:** manter histórico de desempenho de toda a sessão, mesmo quando os dados ativos forem substituídos.
- **RN15 — Segurança:** nunca imprimir a chave da API nem indicar que classificação de perigo significa colisão iminente.

## 8. Interface de console

```text
============================================
              ASTEROID MONITOR
     Monitoramento de asteroides - NASA
============================================
01 - Consultar asteroides por periodo
02 - Listar asteroides encontrados
03 - Consultar detalhes de um asteroide
04 - Listar potencialmente perigosos
05 - Rankings de asteroides
06 - Comparar asteroides
07 - Relatorio estatistico
08 - Desempenho da API
09 - Comparar dimensoes (opcional)
10 - Historico de aproximacoes (opcional)
00 - Encerrar aplicacao
============================================
Selecione uma opcao:
```

Implementar inicialmente apenas as opções disponíveis no MVP; não apresentar opções sem funcionamento como se estivessem prontas. O menu deve permanecer ativo até a opção `00`, com retorno ao menu após cada operação.

### Fluxo principal

```mermaid
flowchart TD
    A[Iniciar e carregar configuracao] --> B[Exibir menu]
    B --> C{Opcao selecionada}
    C -->|Consultar| D[Validar datas]
    D --> E{Datas validas?}
    E -->|Nao| B
    E -->|Sim| F[Executar HTTP GET e medir tempo]
    F --> G{Resposta utilizavel?}
    G -->|Nao| H[Registrar falha e informar usuario]
    G -->|Sim| I[Interpretar JSON e atualizar dados]
    H --> B
    I --> B
    C -->|Processar dados| J{Consulta ativa?}
    J -->|Nao| K[Solicitar consulta inicial]
    J -->|Sim| L[Filtrar, ordenar ou calcular]
    K --> B
    L --> B
    C -->|Desempenho| M[Exibir metricas da sessao]
    M --> B
    C -->|Sair| N[Encerrar]
    C -->|Invalida| B
```

## 9. Arquitetura e estrutura de arquivos

```text
asteroid-monitor/
├── src/
│   ├── main/java/br/edu/ifs/asteroidmonitor/
│   │   ├── Main.java
│   │   ├── Menu.java
│   │   ├── NasaApi.java
│   │   ├── Asteroides.java
│   │   ├── Estatisticas.java
│   │   ├── Desempenho.java
│   │   ├── Utilidades.java
│   │   └── Dados.java
│   └── test/resources/
│       └── feed-exemplo.json
├── docs/
│   ├── testes.md
│   └── roteiro-video.md
├── pom.xml
├── .gitignore
└── README.md
```

| Arquivo | Responsabilidade |
|---|---|
| `Main.java` | Inicializar configuração, estado da sessão e menu principal. |
| `Menu.java` | Ler entradas, controlar navegação e formatar saídas. |
| `NasaApi.java` | Construir requisições, executar HttpClient, interpretar status e registrar métricas. |
| `Asteroides.java` | Extrair JSON, filtrar, deduplicar, buscar e ordenar registros. |
| `Estatisticas.java` | Calcular médias, percentuais, extremos e comparações. |
| `Desempenho.java` | Armazenar resultados e calcular métricas das chamadas. |
| `Utilidades.java` | Validar datas, opções, números e formatar valores. |
| `Dados.java` | Agrupar estruturas simples de dados (objeto, aproximação, consulta e tentativa HTTP). |

Preferir métodos estáticos, condicionais, laços, arrays/listas e algoritmos explícitos. Classes ou `record` simples podem ser usados como estruturas de dados, sem hierarquias, injeção de dependências ou arquitetura orientada a objetos complexa. Se o professor restringir o uso de records, utilizar estruturas simples compatíveis com o conteúdo ministrado.

### 9.1. Contratos sugeridos dos métodos

```java
// NasaApi.java
static Consulta consultarPeriodo(LocalDate inicio, LocalDate fim);
static JsonObject consultarDetalhes(String id);

// Asteroides.java
static List<Aproximacao> interpretarFeed(JsonObject json, LocalDate inicio, LocalDate fim);
static List<Aproximacao> filtrarPerigosos(List<Aproximacao> dados);
static List<Aproximacao> ordenarPorVelocidade(List<Aproximacao> dados);
static List<Aproximacao> ordenarPorDistancia(List<Aproximacao> dados);
static List<Asteroide> ordenarPorDiametro(List<Asteroide> dados);

// Estatisticas.java
static void exibirRelatorio(Consulta consulta);
static void comparar(Aproximacao a, Aproximacao b);

// Desempenho.java
static void registrar(TentativaHttp tentativa);
static void exibirMetricas();

// Utilidades.java
static boolean validarPeriodo(LocalDate inicio, LocalDate fim);
```

São contratos de referência, não código pronto para compilação. Definir as estruturas `Consulta`, `Asteroide`, `Aproximacao` e `TentativaHttp` no pacote indicado. A consulta deve distinguir sucesso, falha e resultado vazio; não usar lista vazia como único indicador de erro.

### 9.2. Algoritmos a demonstrar

- `while` ou `do-while` para manter o menu ativo.
- `switch` e `if/else` para selecionar operações e validar condições.
- `for` para percorrer datas, asteroides e aproximações no JSON.
- Busca linear por ID e filtragem por classificação.
- Percurso linear para cálculo de máximos, mínimos, somatórios e contagens.
- Ordenação por seleção ou inserção para demonstrar a lógica estudada; preservar a lista original.
- Métodos com responsabilidades delimitadas e nomes descritivos.

## 10. Relatórios e fórmulas

| Indicador | Cálculo |
|---|---|
| Total de asteroides | Quantidade de IDs distintos |
| Total de aproximações | Quantidade de eventos válidos e deduplicados |
| Total potencialmente perigoso | Quantidade de IDs únicos com classificação `true` |
| Percentual potencialmente perigoso | Perigosos / objetos com classificação conhecida × 100 |
| Diâmetro médio individual | (Diâmetro mínimo + máximo) / 2 |
| Diâmetro médio do conjunto | Soma dos diâmetros médios dos objetos únicos válidos / quantidade de objetos com diâmetro válido |
| Velocidade média | Soma das velocidades válidas / quantidade de aproximações com velocidade válida |
| Distância média | Soma das distâncias válidas / quantidade de aproximações com distância válida |
| Maior objeto | Maior diâmetro médio individual |
| Maior velocidade | Maior velocidade relativa registrada |
| Aproximação mais próxima | Menor distância registrada |
| Aproximações por dia | Contagem de eventos agrupados por data |

### Exemplo de saída (dados fictícios)

```text
RELATORIO ESTATISTICO
Periodo: 12/12/2026 a 17/12/2026
Asteroides unicos: 48
Aproximacoes: 50
Classificacao conhecida: 48
Potencialmente perigosos: 6 (12,50%)
Velocidade media: 42.350,00 km/h
Diametro medio estimado: 185,00 m
Distancia minima: 800.000,00 km
```

### Comparação de dimensões (opcional)

Calcular `diâmetro médio estimado / comprimento de referência`. Exemplos de referências aproximadas: Torre Eiffel (330 m), Cristo Redentor com pedestal (38 m), campo de futebol de referência (105 m). Explicar que são comparações lineares, não de volume ou massa.

## 11. Desempenho e latência

Medir o tempo decorrido entre o início da chamada HTTP e o recebimento da resposta completa (ou falha), incluindo o transporte do corpo, mas excluindo entrada do usuário e processamento posterior de JSON.

```java
long inicio = System.nanoTime();
try {
    // Executar HttpClient.send com BodyHandlers.ofString().
    // Registrar status HTTP e resultado da operacao.
} finally {
    double latenciaMs = (System.nanoTime() - inicio) / 1_000_000.0;
    // Armazenar a latencia junto com a tentativa correspondente.
}
```

Na implementação, capturar a duração imediatamente após `send` retornar ou lançar exceção; não incluir análise de JSON. Atualizar o resultado da tentativa após a validação do corpo. O trecho acima é ilustrativo.

| Métrica | Regra |
|---|---|
| Total de tentativas | Todas as chamadas HTTP iniciadas |
| Sucesso | HTTP 200 com resposta utilizável pelo programa |
| Falhas | Erro HTTP, transporte ou interpretação |
| Taxa de sucesso | Sucessos / tentativas × 100 |
| Latência média | Soma das durações / quantidade de tentativas medidas |
| Latência mínima e máxima | Menor e maior duração observada |

Apresentar adicionalmente a latência média das chamadas bem-sucedidas, separando-a da média geral para evitar interpretações enganosas. Não concluir que a latência representa exclusivamente o processamento do servidor NASA: conexão, rede e ambiente local também influenciam.

## 12. Configuração e execução

As instruções a seguir descrevem o projeto após sua implementação. Este README sozinho não contém os arquivos Java ou o `pom.xml` executável.

### 12.1. Verificar ferramentas

```bash
java -version
mvn -version
```

### 12.2. Configurar Maven

Criar `pom.xml` na raiz com Java 21, Gson e o plugin de execução. Versões fixadas como referência reproduzível:

```xml
<project xmlns="http://maven.apache.org/POM/4.0.0"
         xmlns:xsi="http://www.w3.org/2001/XMLSchema-instance"
         xsi:schemaLocation="http://maven.apache.org/POM/4.0.0 https://maven.apache.org/xsd/maven-4.0.0.xsd">
    <modelVersion>4.0.0</modelVersion>
    <groupId>ifs.edu.br</groupId>
    <artifactId>asteroid-monitor</artifactId>
    <version>1.0.0-SNAPSHOT</version>
    <properties>
        <maven.compiler.release>21</maven.compiler.release>
        <project.build.sourceEncoding>UTF-8</project.build.sourceEncoding>
    </properties>
    <dependencies>
        <dependency>
            <groupId>com.google.code.gson</groupId>
            <artifactId>gson</artifactId>
            <version>2.13.2</version>
        </dependency>
    </dependencies>
    <build>
        <plugins>
            <plugin>
                <groupId>org.apache.maven.plugins</groupId>
                <artifactId>maven-compiler-plugin</artifactId>
                <version>3.13.0</version>
            </plugin>
            <plugin>
                <groupId>org.codehaus.mojo</groupId>
                <artifactId>exec-maven-plugin</artifactId>
                <version>3.5.0</version>
                <configuration>
                    <mainClass>br.edu.ifs.asteroidmonitor.Main</mainClass>
                </configuration>
            </plugin>
        </plugins>
    </build>
</project>
```

### 12.3. Configurar chave da NASA

Obter chave em <https://api.nasa.gov/> e configurar a variável de ambiente `NASA_API_KEY`.

**Windows PowerShell:**

```powershell
$env:NASA_API_KEY = "SUA_CHAVE"
```

**Linux/macOS:**

```bash
export NASA_API_KEY="SUA_CHAVE"
```

Ler com `System.getenv("NASA_API_KEY")`. Na ausência de chave, informar ao usuário e utilizar `DEMO_KEY` apenas como alternativa explícita de demonstração, sujeita a limites.

### 12.4. Compilar e executar

Na raiz do projeto:

```bash
mvn clean compile
mvn exec:java
```

### 12.5. Controle de versões

Sugestão para `.gitignore`:

```gitignore
/target/
*.class
.env
.env.*
!.env.example
```

Não colocar chaves reais em arquivos versionados. O Java não carrega arquivos `.env` automaticamente; a configuração adotada é por variável de ambiente.

## 13. Plano de testes

Executar testes locais com dados controlados e testes de integração reais. Para simular erros HTTP, utilizar um servidor local de teste ou separar a lógica de tratamento de respostas, sem provocar intencionalmente bloqueios na API pública.

| ID | Cenário | Resultado esperado |
|---|---|---|
| CT01 | Período válido de um dia | Consulta processada corretamente. |
| CT02 | Período válido de sete dias inclusivos | Consulta aceita. |
| CT03 | Período de oito dias | Validação local rejeita a entrada. |
| CT04 | Data final anterior à inicial | Mensagem de erro sem chamada HTTP. |
| CT05 | Data inexistente ou formato inválido | Solicita nova entrada. |
| CT06 | HTTP 200 com registros | Exibe dados e atualiza período ativo. |
| CT07 | HTTP 200 sem registros | Exibe zero resultados; sem divisão por zero. |
| CT08 | Chave inválida / HTTP 403 simulado | Informa erro e preserva consulta anterior. |
| CT09 | HTTP 429 simulado | Informa limite e retorna ao menu. |
| CT10 | Timeout, rede indisponível ou HTTP 5xx simulado | Registra falha e retorna ao menu. |
| CT11 | JSON inválido | Registra erro sem corromper dados anteriores. |
| CT12 | Campos opcionais ausentes | Exibe N/D e mantém estatísticas válidas. |
| CT13 | Mistura de classificações true, false e ausente | Filtra corretamente e separa desconhecidos. |
| CT14 | Mesmo ID em datas diferentes | Conta um asteroide e dois eventos distintos. |
| CT15 | Várias aproximações e corpo diferente de Earth | Considera somente eventos terrestres do período. |
| CT16 | Ranking e extremos com valores conhecidos | Resultado coincide com cálculo manual. |
| CT17 | Detalhes de ID inexistente | Mensagem clara, sem encerramento. |
| CT18 | Opção inválida ou processamento antes da consulta | Orienta o usuário e mantém menu ativo. |
| CT19 | Tentativas bem-sucedidas e malsucedidas | Contagens, percentuais e latências corretos. |
| CT20 | Nova consulta válida seguida de consulta com falha | Preserva a última consulta válida e identifica seu período. |

### 13.1. Registro dos testes

Preencher `docs/testes.md` com resultados efetivamente observados:

| Caso | Entrada/condição | Esperado | Obtido | Latência (ms) | Status |
|---|---|---|---|---|---|
| CT01 | A preencher | A preencher | A preencher | A preencher | Pendente |

Para análise de desempenho, realizar uma amostra sugerida de 5 a 10 requisições reais, respeitando a cota da chave e evitando chamadas desnecessárias. Anotar datas, ambiente, período consultado, status e duração. Calcular médias com os valores coletados, sem substituir falhas ou resultados por números inventados.

### 13.2. Análise qualitativa e quantitativa

Documentar materiais e métodos (JDK, IDE, bibliotecas, máquina e conexão), algoritmos implementados, vantagens, limitações, dificuldades, soluções adotadas, facilidade de uso, utilidade e eficiência. Incluir métricas reais de latência e sucesso, bem como as limitações da amostra. Separar resultados de integração real dos testes simulados.

## 14. Roteiro de desenvolvimento

### Fase 1 — Ambiente e prova de conceito

- [x] Criar estrutura Maven e `Main.java`.
- [x] Configurar Gson e chave da NASA.
- [x] Executar primeira requisição real com HttpClient.
- [x] Inspecionar estrutura do JSON e confirmar campos e disponibilidade.

### Fase 2 — Integração e processamento

- [x] Implementar validação de datas e consulta por período.
- [ ] Implementar tratamento de erros e registro de latência.
- [x] Interpretar JSON e montar estruturas de dados.
- [ ] Filtrar aproximações relevantes e tratar duplicidades e campos ausentes.
- [ ] Implementar listagem, detalhes, filtro e extremos.

### Fase 3 — Interface e análise

- [ ] Implementar menu principal e navegação.
- [ ] Implementar relatório estatístico e desempenho.
- [ ] Implementar rankings, comparação e diferenciais conforme disponibilidade.
- [ ] Revisar mensagens de erro e unidades.

### Fase 4 — Validação e entrega

- [ ] Executar casos de teste aplicáveis.
- [ ] Registrar resultados reais e analisar latência.
- [ ] Documentar materiais, métodos, vantagens e limitações.
- [ ] Revisar código e verificar ausência de chaves privadas.
- [ ] Testar execução em outra máquina ou ambiente limpo, se possível.
- [ ] Gravar vídeo e enviar código-fonte e vídeo pelo Classroom até 17/12/2026.

## 15. Apresentação acadêmica

A proposta prevê vídeo curto com exposição do código-fonte, bibliotecas testadas, execução e resultados. Adotar roteiro de aproximadamente oito minutos, respeitando a orientação de duração de 5 a 10 minutos.

| Tempo sugerido | Conteúdo |
|---|---|
| 00:00–00:45 | Identificação do grupo, problema e objetivo |
| 00:45–01:30 | API REST, arquitetura cliente-servidor, HTTP e JSON |
| 01:30–03:00 | Código Java, HttpClient, Gson e métodos estruturados |
| 03:00–05:30 | Demonstração da consulta, filtros, extremos e relatório |
| 05:30–06:30 | Teste de entrada inválida e tratamento de erros |
| 06:30–07:30 | Resultados de testes, latência e análise qualitativa |
| 07:30–08:00 | Conclusão e contribuição da lógica estruturada |

### Critérios de conclusão do MVP

- [ ] Compila e executa conforme instruções.
- [ ] Consome a API pública real com HttpClient e interpreta JSON com Gson.
- [ ] Permite consulta, listagem, detalhes, filtro, extremos e relatório.
- [ ] Mede latência e registra falhas.
- [ ] Trata entradas inválidas e dados ausentes.
- [ ] Demonstra estruturas de controle e algoritmos próprios.
- [ ] Possui evidências de testes e análise dos resultados.
- [ ] Código-fonte e vídeo estão preparados para entrega.

O README e os arquivos de documentação são sugestões organizacionais; a proposta pedagógica não exige expressamente um relatório escrito separado nem um formato específico de registro de testes.

## 16. Referências

- Proposta de Plano para Atividades Pedagógicas Orientadas — Lógica de Programação, IFS, turma 02-Prática, 2026.2, Prof. Paulo do Amaral Costa, documento fornecido pelo grupo.
- [NASA Open APIs — NeoWs](https://api.nasa.gov/)
- [NASA JPL — Center for Near-Earth Object Studies](https://cneos.jpl.nasa.gov/)
- [Java 21 — HttpClient](https://docs.oracle.com/en/java/javase/21/docs/api/java.net.http/java/net/http/HttpClient.html)
- [Gson — documentação](https://google.github.io/gson/)
- [Gson 2.13.2 — Maven Central](https://central.sonatype.com/artifact/com.google.code.gson/gson/2.13.2)
- [Apache Maven](https://maven.apache.org/)

---

Projeto acadêmico independente. Dados fornecidos pela NASA/JPL; não afiliado à NASA. As funcionalidades, limites internos, arquitetura e testes aqui descritos são propostas de implementação, sujeitos a validação durante o desenvolvimento.
