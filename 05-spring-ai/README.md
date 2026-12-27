# DIO Spring Boot - Projeto 05: Spring AI (Budgeting API)

API de controle financeiro pessoal construída com **Java 25**, **Spring Boot 4** e **Spring AI**, integrando comandos de voz, transcrição, **Tool Calling** e síntese de áudio mantendo a disciplina de **DDD + Clean Architecture**.

---

## O que o projeto faz

A aplicação permite registrar e consultar transações financeiras tanto por endpoints REST tradicionais quanto por comandos de voz enviados para a IA.

Fluxo principal de voz (`/transactions/ai`):
1. **Áudio -> Texto:** O cliente envia um arquivo de áudio e o `TranscriptionModel` (Whisper) transcreve a fala em português.
2. **IA com Tool Calling:** O `ChatClient` interpreta a intenção do usuário e decide qual ferramenta (`@Tool`) chamar.
3. **Execução real:** O caso de uso correspondente valida os dados e persiste ou consulta transações reais no banco MySQL via JPA.
4. **Resposta em áudio:** A resposta gerada em português natural é convertida em MP3 pelo `TextToSpeechModel` e devolvida ao cliente.

---

## Tecnologias utilizadas

- **Java 25** e **Gradle**
- **Spring Boot 4.0.5** (`spring-boot-starter-web`, `spring-boot-starter-data-jpa`, `spring-boot-docker-compose`)
- **Spring AI 2.0.0-M4** (`spring-ai-starter-model-openai`)
  - `TranscriptionModel` (`whisper-1`) para Speech-to-Text
  - `ChatClient` (`gpt-4o-mini`) com `@Tool` / Tool Calling
  - `TextToSpeechModel` (`gpt-4o-mini-tts`) para Text-to-Speech
- **MySQL** (via Docker Compose em desenvolvimento)
- **JUnit 5** e **Mockito** para testes unitários

---

## Melhorias implementadas para o portfólio

Sobre a base do desafio DIO, foram adicionadas três evoluções mantendo a separação entre Domínio, Aplicação e Infraestrutura:

1. **Validações de negócio antes de persistir transações**
   - Adição do enum `TransactionType` (`INCOME` para receitas e `EXPENSE` para despesas) e ampliação de `Category` (`GROCERIES`, `PHARMA`, `AUTO`, `SALARY`, `OTHER`).
   - O `PersistTransactionUseCase` agora valida descrição obrigatória, valor maior que zero, categoria e tipo válidos.
   - Na API REST, erros de validação retornam `400 Bad Request` com mensagem clara via `GlobalExceptionHandler`. No fluxo de IA, a ferramenta captura erros de validação e retorna uma explicação amigável para que o assistente oriente o usuário sem quebrar a requisição.

2. **Nova ferramenta de Tool Calling: Resumo Financeiro (`get-financial-summary`)**
   - Criação do `GetFinancialSummaryUseCase`, registrado no `ChatClient` e exposto também em `GET /transactions/summary`.
   - Permite que o usuário pergunte à IA coisas como *"qual meu saldo?"* ou *"quanto eu gastei?"* (com filtro opcional por categoria ou tipo), calculando receitas, despesas e saldo atual em centavos e em reais.

3. **Prompt de sistema refinado (`system-message.st`)**
   - Instruções ajustadas para respostas claras, objetivas e em português natural, sempre confirmando os dados registrados (descrição, valor em reais, tipo e categoria) ou explicando eventuais erros de validação.

---

## Como configurar e executar

### Pré-requisitos
- Java 25
- Docker (para subir o MySQL automaticamente via `compose.yml`)
- Chave de API da OpenAI (`OPENAI_API_KEY`)

### 1. Configurar a variável de ambiente

Linux/macOS:
```bash
export OPENAI_API_KEY="sua_chave_aqui"
```

Windows (PowerShell):
```powershell
$env:OPENAI_API_KEY="sua_chave_aqui"
```

### 2. Executar a aplicação e os testes

```bash
# Compilar e rodar os testes unitários
./gradlew test

# Iniciar a aplicação (subirá o container MySQL via Spring Boot Docker Compose)
./gradlew bootRun
```

---

## Exemplos de uso e testes (curl)

### Registrar uma receita ou despesa via REST
```bash
curl -X POST http://localhost:8080/transactions \
  -H "Content-Type: application/json" \
  -d '{
    "description": "Compra no supermercado",
    "category": "GROCERIES",
    "type": "EXPENSE",
    "amount": 12500
  }'
```

### Testar validação (valor inválido)
```bash
curl -i -X POST http://localhost:8080/transactions \
  -H "Content-Type: application/json" \
  -d '{
    "description": "Teste inválido",
    "category": "OTHER",
    "type": "EXPENSE",
    "amount": 0
  }'
# Retorna HTTP 400: {"error":"O valor da transação deve ser maior que zero."}
```

### Consultar resumo financeiro (receitas, despesas e saldo)
```bash
curl http://localhost:8080/transactions/summary
```

Com filtro opcional por categoria ou tipo:
```bash
curl "http://localhost:8080/transactions/summary?category=GROCERIES&type=EXPENSE"
```

### Enviar comando de voz para a IA (retorna `resposta.mp3`)
```bash
curl -X POST http://localhost:8080/transactions/ai \
  -F "file=@src/test/resources/audio/recording-1.m4a" \
  --output resposta.mp3
```

---

## O que aprendi

- **Spring AI & `ChatClient`:** Como orquestrar prompts de sistema (`system-message.st`), transcrição de áudio e síntese de fala de forma desacoplada da lógica de negócio.
- **Tool Calling (`@Tool` e `@ToolParam`):** Como expor casos de uso reais da camada de aplicação para que o modelo decida quando persistir dados ou consultar resumos financeiros.
- **Validações em fluxos híbridos (REST + IA):** Como garantir integridade de dados no caso de uso atendendo tanto respostas HTTP `400 Bad Request` quanto retornos amigáveis dentro de ferramentas chamadas pelo LLM.
- **Arquitetura em camadas:** Evoluir domínio, repositório, casos de uso e adaptadores HTTP/JPA sem acoplar regras de negócio ao framework de IA.
