# DIO Spring Boot — Projeto Final 05: Spring AI (`budgeting`)

API REST de controle de gastos financeiros construída com Spring Boot, Spring AI e arquitetura em camadas (DDD). Ela permite registrar e consultar transações financeiras manualmente via JSON ou enviando um **áudio** (ex.: *"Passei na farmácia e deixei 80 reais"*), que é transcrito, interpretado por IA com *Tool Calling* e persistido no MySQL.

---

## Tecnologias Utilizadas

- **Java 25** (Eclipse Temurin) & **Gradle**
- **Spring Boot 4.0.5** (Spring Web, Spring Data JPA, Docker Compose Support)
- **Spring AI 2.0.0-M4** (`spring-ai-starter-model-openai` apontado para a API da **Groq**)
  - **Transcrição de áudio (Speech-to-Text):** `whisper-large-v3-turbo`
  - **Chat & Tool Calling:** `openai/gpt-oss-120b`
- **MySQL 9.6** (via Docker Compose)
- **JUnit 5 & Mockito** (testes unitários)
- **Lombok**

---

## Melhorias Implementadas

Além do projeto base da trilha, foram feitas as seguintes evoluções:

1. **Integração com a Groq e resposta em JSON no endpoint de IA:**
   - Configuração da API compatível com OpenAI apontando para `https://api.groq.com/openai` via variável `GROQ_API_KEY` (com suporte nativo a `.env` ignorado no `.gitignore` e modelo `.env.example`).
   - Remoção do Text-to-Speech (`audio.mp3`) e retorno estruturado em **JSON** (`AiTransactionResponse` com `transcription` e `message`) no endpoint `POST /transactions/ai`.
2. **Testes unitários com JUnit 5 e Mockito:**
   - `PersistTransactionUseCaseTest`: valida o fluxo de criação/salvamento da transação usando `@Mock`, `@InjectMocks`, `thenAnswer` e `ArgumentCaptor<Transaction>`.
   - `ListTransactionsByCategoryUseCaseTest`: valida a listagem por categoria (cenário com registros e cenário de lista vazia) e verificação de chamadas com `verify`.

---

## Como Rodar o Projeto

### Pré-requisitos
- **Java JDK 25**
- **Docker Desktop** em execução
- Uma chave de API gratuita da **Groq** (`https://console.groq.com/keys`)

### 1. Configurar a variável de ambiente
Copie o arquivo `.env.example` para `.env` na pasta `05-spring-ai` e preencha sua chave:

```env
GROQ_API_KEY=gsk_sua_chave_aqui
```

*(O arquivo `.env` já está no `.gitignore` para não ser enviado ao GitHub.)*

### 2. Subir o banco de dados (MySQL)
Na pasta `05-spring-ai`:

```powershell
docker compose up -d
```

### 3. Subir a aplicação
```powershell
.\gradlew.bat bootRun
```

A API ficará disponível em `http://localhost:8080`.

---

## Como Testar

### 1. Rodar os testes unitários (não precisa de Docker nem chave da Groq)
```powershell
.\gradlew.bat test --tests "dio.budgeting.application.*"
```

### 2. Testar o fluxo de IA com áudio (`POST /transactions/ai`)
Você pode usar os áudios de exemplo em `src/test/resources/audio/`:

```powershell
curl.exe -X POST "http://localhost:8080/transactions/ai" -F "file=@src\test\resources\audio\recording-1.m4a"
```

Exemplo de resposta JSON:
```json
{
  "transcription": " Passei na farmácia rapidinho e deixei 80 reais em 3 itens.",
  "message": "Transação registrada com sucesso: ..."
}
```

### 3. Criar transação manualmente (`POST /transactions`)
Categorias válidas: `GROCERIES`, `PHARMA`, `AUTO` (valor `amount` em centavos).

```powershell
curl.exe -X POST "http://localhost:8080/transactions" ^
  -H "Content-Type: application/json" ^
  -d "{\"description\":\"Abastecimento\",\"category\":\"AUTO\",\"amount\":15000}"
```

### 4. Consultar transações por categoria (`GET /transactions/{category}`)
```powershell
curl.exe http://localhost:8080/transactions/PHARMA
```

---

## O Que Aprendi

- Como configurar o **Spring AI** para consumir outro provedor compatível com OpenAI (**Groq**) alterando `base-url`, chave via `.env` e modelos de transcrição/chat.
- Como o **Tool Calling** (`@Tool`) conecta modelos de linguagem diretamente aos *Use Cases* da aplicação mantendo as regras de negócio isoladas (DDD: `domain`, `application` e `infrastructure`).
- Como escrever **testes unitários** rápidos e isolados com **JUnit 5** e **Mockito** (`@ExtendWith(MockitoExtension.class)`, `@Mock`, `@InjectMocks`, `when`, `verify` e `ArgumentCaptor`) sem depender de banco de dados ou API externa.
