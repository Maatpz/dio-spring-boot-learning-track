# DIO Spring Boot - Desafio Final: API Inteligente de Orçamento com Spring AI

## O que o projeto faz

Esta aplicação é uma API REST de orçamento financeiro que integra **Spring Boot** e **Spring AI** para processar comandos de voz e gerenciar transações financeiras por categoria (`GROCERIES`, `PHARMA`, `AUTO`), mantendo a separação em camadas (Domain, Application e Infrastructure).

O fluxo principal de inteligência artificial funciona assim:

1. O cliente envia um arquivo de áudio para o endpoint `POST /transactions/ai`.
2. A aplicação transcreve o áudio para texto usando `TranscriptionModel` (Whisper).
3. O texto é enviado ao `ChatClient`, que interpreta a intenção do usuário com base no prompt do sistema (`src/main/resources/prompts/system-message.st`) e decide qual ferramenta (`@Tool`) executar: registrar uma transação, listar transações por categoria ou calcular o resumo de gastos da categoria.
4. O caso de uso executa a regra de negócio e persiste/consulta os dados no MySQL.
5. A resposta final da IA é convertida em áudio MP3 usando `TextToSpeechModel` e retornada ao cliente.

---

## Qual melhoria você implementou

Evoluí o projeto base com quatro melhorias integradas, preservando a arquitetura em camadas:

1. **Validações de domínio antes de salvar (`Transaction`)**:
   - Em `src/main/java/dio/budgeting/domain/Transaction.java`, o construtor passou a validar que o `id` não é nulo, a `description` não é nula ou vazia (aplicando `trim()`), o `amount` é maior que zero e a `category` é obrigatória, lançando `IllegalArgumentException` com mensagens claras.
2. **Tratamento global de erros HTTP (`GlobalExceptionHandler`)**:
   - Em `src/main/java/dio/budgeting/infrastructure/http/GlobalExceptionHandler.java`, adicionei um `@RestControllerAdvice` que converte `IllegalArgumentException` em resposta `400 Bad Request` com JSON padronizado (`{ "message": "..." }`).
3. **Nova ferramenta de consulta financeira (`CalculateCategorySummaryUseCase`)**:
   - Em `src/main/java/dio/budgeting/application/CalculateCategorySummaryUseCase.java`, criei o caso de uso anotado com `@Tool(name = "calculate-category-summary")`, registrado no `ChatClient` do `TransactionController` e também exposto via REST em `GET /transactions/{category}/summary`, retornando a quantidade de transações e o total em centavos (`CategorySummaryOutput`).
4. **Testes unitários independentes de credenciais externas**:
   - Criei `PersistTransactionUseCaseTest` e `CalculateCategorySummaryUseCaseTest` usando JUnit 5 e Mockito para validar regras de negócio, cálculos e cenários de erro sem depender de banco MySQL ou chave ativa da OpenAI.
   - Também ajustei o toolchain Java no `build.gradle` para **Java 21 LTS** para compatibilidade local.

---

## Quais tecnologias foram usadas

- **Java 21** e **Spring Boot 4.0.5**
- **Spring AI 2.0.0-M4** (`spring-ai-starter-model-openai`):
  - `ChatClient` e **Tool Calling** (`@Tool`, `@ToolParam`)
  - `TranscriptionModel` (`whisper-1` em português)
  - `TextToSpeechModel` (`gpt-4o-mini-tts`)
- **Spring Web** (REST Controllers e `@RestControllerAdvice`)
- **Spring Data JPA** + **MySQL 9.6** (com **Docker Compose** via `compose.yml`)
- **Lombok**, **Gradle 9.4.1**, **JUnit 5** e **Mockito**

---

## Como executar a aplicação

### Pré-requisitos

- **Java 21+** instalado
- **Docker** (para subir o MySQL automaticamente via `compose.yml`, ou um MySQL local configurado)
- Uma chave de API da OpenAI (`OPENAI_API_KEY`) para os recursos de IA

### Passo a passo

1. Defina a variável de ambiente com sua chave da OpenAI:

   **Windows (PowerShell):**
   ```powershell
   $env:OPENAI_API_KEY="sua_chave_aqui"
   ```

   **Linux/macOS (Bash):**
   ```bash
   export OPENAI_API_KEY="sua_chave_aqui"
   ```

2. Suba a aplicação com o Gradle Wrapper (o `spring-boot-docker-compose` iniciará o container do MySQL automaticamente se o Docker estiver ativo):

   **Windows:**
   ```powershell
   .\gradlew.bat bootRun
   ```

   **Linux/macOS:**
   ```bash
   ./gradlew bootRun
   ```

---

## Como testar o fluxo principal

### 1. Testes unitários (sem precisar de `OPENAI_API_KEY` ou MySQL)

```powershell
.\gradlew.bat test --tests "dio.budgeting.application.*"
```

### 2. Testando os endpoints REST manualmente

- **Criar transação (`POST /transactions`):**
  ```bash
  curl -X POST http://localhost:8080/transactions \
    -H "Content-Type: application/json" \
    -d '{"description": "Supermercado", "category": "GROCERIES", "amount": 4590}'
  ```

- **Testar validação (`400 Bad Request` com valor inválido):**
  ```bash
  curl -X POST http://localhost:8080/transactions \
    -H "Content-Type: application/json" \
    -d '{"description": "Teste", "category": "GROCERIES", "amount": 0}'
  ```

- **Listar transações por categoria (`GET /transactions/{category}`):**
  ```bash
  curl http://localhost:8080/transactions/GROCERIES
  ```

- **Consultar resumo da categoria (`GET /transactions/{category}/summary`):**
  ```bash
  curl http://localhost:8080/transactions/GROCERIES/summary
  ```

- **Testar o fluxo completo de voz (`POST /transactions/ai`):**
  Você pode usar os áudios de exemplo em `src/test/resources/audio/recording-1.m4a`:
  ```bash
  curl -X POST http://localhost:8080/transactions/ai \
    -F "file=@src/test/resources/audio/recording-1.m4a" \
    --output resposta.mp3
  ```

---

## O que você aprendeu durante o desafio

- Como integrar **Spring AI** a uma aplicação Spring Boot mantendo a separação de responsabilidades entre domínio, casos de uso e adaptadores de infraestrutura.
- Como funciona o pipeline multimodal completo: **Speech-to-Text** (`TranscriptionModel`) -> **LLM + Tool Calling** (`ChatClient` com `@Tool`) -> **Text-to-Speech** (`TextToSpeechModel`).
- A importância de manter validações e regras de negócio dentro do domínio (`Transaction`) e dos casos de uso, garantindo integridade tanto nas chamadas REST tradicionais quanto nas chamadas disparadas pela IA.
- Como criar testes unitários rápidos com JUnit 5 e Mockito para validar casos de uso e ferramentas de IA sem depender de chamadas externas pagas.
