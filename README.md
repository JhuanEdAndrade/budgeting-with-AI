# Budgeting API - Assistente Financeiro Inteligente 🎙️💰

## O que o projeto faz
Este projeto é uma API REST de gestão financeira (budgeting) potencializada por Inteligência Artificial. Ele atua como um assistente financeiro de voz: o usuário envia um arquivo de áudio relatando um gasto cotidiano (ex: *"Gastei 80 reais no mercado"*), e a aplicação utiliza a API do Google Gemini para transcrever o áudio, interpretar o contexto da frase, extrair o valor e a categoria, e salvar a transação automaticamente no banco de dados. O sistema também é capaz de devolver uma resposta em áudio utilizando modelos avançados de conversão de texto em fala (TTS) do Google Cloud.

## Como executar a aplicação

1. **Pré-requisitos:** Certifique-se de ter o Java (JDK) e o Docker instalados na sua máquina.
2. **Variáveis de Ambiente:** Configure as credenciais necessárias no seu sistema ou na sua IDE:
   * `GEMINI_API_KEY`: Sua chave de acesso do Google AI Studio.
   * `GOOGLE_APPLICATION_CREDENTIALS`: O caminho absoluto para o arquivo `.json` da conta de serviço do Google Cloud (necessário para o TTS).
3. **Infraestrutura:** O projeto utiliza o `spring-boot-docker-compose` para gerenciar a infraestrutura. Ao iniciar a aplicação, o Spring Boot tentará subir o banco de dados (ex: PostgreSQL) automaticamente via Docker. Certifique-se de que o *Docker Desktop* esteja rodando.
4. **Inicialização:** Execute a classe principal da aplicação (`BudgetingApplication`) via IDE ou utilize o comando Gradle: `./gradlew bootRun`. A API estará disponível em `http://localhost:8080`.

## Qual melhoria foi implementada
A principal evolução do projeto foi a transição de um simples "transcritor de texto" para um **Agente Autônomo com Tool Calling (Function Calling)**. 
* Implementei a capacidade do LLM acionar ferramentas nativas do Java (`@Tool`), permitindo que a IA salve dados diretamente no banco.
* Adicionei uma camada robusta de proteção de dados utilizando o **Jakarta Bean Validation** (`@Valid`, `@NotNull`, `@Positive`) nas portas de entrada.
* Integrei a geração de respostas em voz utilizando os modelos hiper-realistas `Neural2` e `Chirp 3 HD` do Google Cloud TTS.

## Tecnologias utilizadas
* **Linguagem & Framework:** Java 17+ com Spring Boot
* **Inteligência Artificial:** Spring AI, Google GenAI (Gemini)
* **Voz & Mídia:** Google Cloud Text-to-Speech API
* **Persistência de Dados:** Spring Data JPA, Hibernate, PostgreSQL
* **Serialização & Mapeamento:** Jackson (Anotações avançadas)
* **Validação:** Jakarta Bean Validation
* **Infraestrutura:** Docker e Docker Compose

## Como testar o fluxo principal
O fluxo de inteligência artificial (`/transactions/ai`) pode ser testado utilizando o **Postman** ou o **Insomnia**:

1. Crie uma nova requisição do tipo **POST** para a URL `http://localhost:8080/transactions/ai`.
2. Na aba **Body**, selecione a opção **form-data**.
3. Crie uma chave chamada `file`.
4. Mude o tipo dessa chave de *Text* para **File**.
5. No campo de valor (Value), anexe um arquivo de áudio curto (ex: `.m4a` ou `.mp3`) relatando um gasto financeiro.
6. Clique em **Send**. 
7. Verifique o console da aplicação e o banco de dados para confirmar que a transação foi mapeada e salva na categoria correta!

## O que aprendi durante o desafio
Durante o desenvolvimento desta funcionalidade, enfrentei e resolvi desafios complexos de integração entre Modelos de Linguagem (LLMs) e Banco de Dados Relacionais:

* **Injeção de Arquivos de Prompt:** Aprendi a injetar arquivos físicos estáticos (`.st` ou `.txt`) diretamente nos construtores do Spring utilizando a anotação `@Value("classpath:...")`, separando o código Java da lógica de Engenharia de Prompt.
* **Mapeamento Estrito de Enums para IA:** Descobri como lidar com alucinações e erros de formatação da IA ao enviar dados para colunas do tipo `ENUM` no banco de dados. Utilizei as anotações `@JsonProperty` e `@JsonPropertyDescription` do Jackson para injetar descrições no JSON Schema e "ensinar" o modelo sobre quais categorias exatas ele tem permissão para usar.
* **Sincronização JPA x SQL:** Resolvi erros de truncamento de dados (`Data truncated for column`) ajustando o tipo de dados no banco e garantindo o uso de `@Enumerated(EnumType.STRING)` nas entidades do Hibernate para evitar o salvamento por números ordinais indesejados.

---
**Desenvolvido por:** Jhuan Eduardo de Andrade
