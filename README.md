# Cora Backend

Uma API REST simples para gerenciamento de contas bancárias construída com **Spring Boot 3.x** e **Kotlin**.

---

## Sumário

- [Tecnologias](#tecnologias)
- [Estrutura do Projeto](#estrutura-do-projeto)
- [Endpoints da API](#endpoints-da-api)
- [Tratamento de Erros](#tratamento-de-erros)
- [Executando a Aplicação](#executando-a-aplicação)
- [Executando os Testes](#executando-os-testes)
- [Console H2](#h2-console)
- [Configuração de CORS](#configuração-de-cors)
- [Visão Geral da Arquitetura](#visão-geral-da-arquitetura)

---

## Tecnologias

| Tecnologia       | Versão  | Finalidade                     |
|------------------|----------|--------------------------------|
| Kotlin           | 1.9.24   | Linguagem de programação       |
| Spring Boot      | 3.3.5    | Framework da aplicação         |
| Java             | 21       | Runtime                        |
| Spring Data JPA  | -        | Persistência de dados          |
| H2 Database      | -        | Banco de dados em memória      |
| Gradle (Kotlin)  | -        | Ferramenta de build            |
| JUnit 5          | -        | Framework de testes            |
| MockMvc          | -        | Testes de controller           |
| Mockito-Kotlin   | 5.2.1    | Biblioteca de mocks            |

---

## Estrutura do Projeto

```
src/main/kotlin/com/cora/challenge/
├── CoraBackendApplication.kt     # Main application class with CORS config
├── controller/
│   └── AccountController.kt      # REST API endpoints
├── service/
│   └── AccountService.kt         # Business logic
├── repository/
│   └── AccountRepository.kt      # JPA repository interface
├── model/
│   └── Account.kt                # JPA entity
├── dto/
│   ├── AccountRequest.kt         # Request payload DTO
│   └── AccountResponse.kt        # Response payload DTO
└── exception/
    ├── ErrorType.kt              # Error category enum
    ├── ApiException.kt           # Custom exception class
    ├── ApiErrorResponse.kt       # Error response structure
    └── GlobalExceptionHandler.kt # Centralized exception handling

src/test/kotlin/com/cora/challenge/
├── CoraBackendApplicationTests.kt    # Context load test
├── controller/
│   └── AccountControllerTest.kt      # Controller unit tests
├── service/
│   └── AccountServiceTest.kt         # Service unit tests
└── integration/
    └── AccountIntegrationTest.kt     # Full integration tests
```

---

## Endpoints da API

### Criar Conta

**POST** `/accounts`

Cria uma nova conta bancária.

**Request Body:**
```json
{
  "name": "Fulano da Silva",
  "cpf": "12345678901"
}
```

**Response:** `201 Created`
```json
{
  "id": 1,
  "name": "Fulano da Silva",
  "cpf": "12345678901"
}
```

---

### Listar Contas

**GET** `/accounts`

Retorna todas as contas cadastradas.

**Response:** `200 OK`
```json
[
  {
    "id": 1,
    "name": "Fulano da Silva",
    "cpf": "12345678901"
  },
  {
    "id": 2,
    "name": "Joao da Silva",
    "cpf": "98765432100"
  }
]
```

---

## Tratamento de Erros


```json
{
  "errorType": "INVALID_REQUEST",
  "message": "Name must not be blank",
  "timestamp": "2026-03-15T12:00:00Z"
}
```

### Tipos de erro

| ErrorType          | HTTP Status | Descrição                          |
|--------------------|-------------|--------------------------------------|
| INVALID_REQUEST    | 400         | Requisição inválida ou dados incorretos |
| RESOURCE_NOT_FOUND | 404         | Recurso solicitado não encontrado     |
| DUPLICATE_RESOURCE | 409         | CPF já cadastrado    |
| INTERNAL_ERROR     | 500         | Erro interno inesperado             |

## Executando a Aplicação

### Pré-requisitos

- Java 21 ou maior
- Gradle (ou usar o Gradle Wrapper incluso)

### Iniciar o servidor

**Usando Gradle Wrapper:**

```bash
# Windows
.\gradlew.bat bootRun

# Linux/macOS
./gradlew bootRun
```

**Gerar e executar o JAR:**

```bash
# Build
.\gradlew.bat build

# Run
java -jar build/libs/cora-backend-0.0.1-SNAPSHOT.jar
```

A aplicação vai rodar na porta: **http://localhost:8080**

---

## Executando os Testes

```bash
# Run all tests
.\gradlew.bat test

# Run with detailed output
.\gradlew.bat test --info
```

## H2 Console

O console do banco H2 está habilitado apenas para desenvolvimento.

**URL:** http://localhost:8080/h2-console

**Connection Settings:**
| Configuração      | Valor                                                    |
|--------------|----------------------------------------------------------|
| JDBC URL     | `jdbc:h2:mem:coradb;DB_CLOSE_DELAY=-1;DB_CLOSE_ON_EXIT=FALSE` |
| Username     | `sa`                                                     |
| Password     | *(empty)*                                                |

---

## Configuração de CORS

A API aceita requisições de ambientes de desenvolvimento frontend:

- `http://localhost:3000`
- `http://localhost:5173` 

**Headers permitidos:** GET, POST, PUT, DELETE, OPTIONS

**Headers permitidos::** All (`*`)

**Credenciais:** Enabled

---

## Visão Geral da Arquitetura

O projeto segue uma arquitetura em camadas simples:

```
┌─────────────────────────────────────────────────────────────┐
│                        CLIENT                               │
│                   (React Frontend)                          │
└─────────────────────────────────────────────────────────────┘
                            │
                            ▼
┌─────────────────────────────────────────────────────────────┐
│                    CONTROLLER LAYER                         │
│  AccountController - Handles HTTP requests/responses        │
│  Uses DTOs: AccountRequest, AccountResponse                 │
└─────────────────────────────────────────────────────────────┘
                            │
                            ▼
┌─────────────────────────────────────────────────────────────┐
│                     SERVICE LAYER                           │
│  AccountService - Contains business logic                   │
│  Validates duplicates, maps entities to DTOs                │
└─────────────────────────────────────────────────────────────┘
                            │
                            ▼
┌─────────────────────────────────────────────────────────────┐
│                   REPOSITORY LAYER                          │
│  AccountRepository - Spring Data JPA interface              │
│  Handles database operations                                │
└─────────────────────────────────────────────────────────────┘
                            │
                            ▼
┌─────────────────────────────────────────────────────────────┐
│                      DATABASE                               │
│               H2 In-Memory Database                         │
│                  Table: accounts                            │
└─────────────────────────────────────────────────────────────┘
```

### Fluxo de dados

1. Requisição chega ao Controller
2. Controller valida o DTO
3. Controller delega para o Service
4. Service aplica regras de negócio
5. Service usa Repository para persistência
6. Service converte Entity → DTO
7. Controller retorna resposta HTTP

## Teste rápido com cURL

```bash
curl -X POST http://localhost:8080/accounts \
  -H "Content-Type: application/json" \
  -d '{"name": "John Doe", "cpf": "12345678901"}'

curl http://localhost:8080/accounts

curl -X POST http://localhost:8080/accounts \
  -H "Content-Type: application/json" \
  -d '{"name": "", "cpf": "12345678901"}'
```
