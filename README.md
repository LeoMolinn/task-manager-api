# Task Manager API

[![Java](https://img.shields.io/badge/Java-21-ED8B00?logo=openjdk&logoColor=white)](https://openjdk.org/projects/jdk/21/)
[![Spring Boot](https://img.shields.io/badge/Spring%20Boot-3.3.5-6DB33F?logo=springboot&logoColor=white)](https://spring.io/projects/spring-boot)
[![Spring Security](https://img.shields.io/badge/Spring%20Security-JWT-6DB33F?logo=springsecurity&logoColor=white)](https://spring.io/projects/spring-security)
[![Maven](https://img.shields.io/badge/Maven-3.9-C71A36?logo=apachemaven&logoColor=white)](https://maven.apache.org/)
[![PostgreSQL](https://img.shields.io/badge/PostgreSQL-16-4169E1?logo=postgresql&logoColor=white)](https://www.postgresql.org/)
[![Swagger](https://img.shields.io/badge/OpenAPI-Swagger-85EA2D?logo=swagger&logoColor=black)](https://springdoc.org/)
[![Docker](https://img.shields.io/badge/Docker-ready-2496ED?logo=docker&logoColor=white)](https://www.docker.com/)
[![Tests](https://img.shields.io/badge/tests-20%20passing-brightgreen)](#-testing--testes)
[![License](https://img.shields.io/badge/License-MIT-blue.svg)](LICENSE)

> **🇧🇷 Português** | [🇺🇸 English](#-english)
>
> REST API para gerenciamento de tarefas (Task Manager) com autenticação JWT, construída com Java 21 e Spring Boot. / A task management REST API with JWT authentication, built with Java 21 and Spring Boot.

---

## 🇧🇷 Português

### Descrição

API REST para gerenciamento de tarefas pessoais. Cada usuário se cadastra, autentica-se via **JWT** e gerencia apenas as **suas próprias tarefas** — um usuário nunca enxerga ou altera as tarefas de outro. O projeto foi desenvolvido com foco em **boas práticas**, **arquitetura em camadas** e **cobertura de testes**, servindo como demonstração de competências de back-end.

### Funcionalidades

- **Autenticação JWT** — cadastro e login com senha criptografada em **BCrypt**
- **CRUD completo de tarefas** — título, descrição, status, prioridade, data de criação e vencimento
- **Isolamento por usuário** — cada tarefa é vinculada ao seu dono
- **Endpoints protegidos** — acesso somente com token válido
- **Validação de entrada** (Bean Validation) com mensagens claras
- **Tratamento global de exceções** com respostas de erro padronizadas
- **Documentação interativa** com Swagger / OpenAPI
- **Testes unitários e de integração** (JUnit 5, Mockito, MockMvc)
- **Docker + docker-compose** (aplicação + PostgreSQL)
- **H2 em memória** para desenvolvimento e **PostgreSQL** pronto para produção

###  Stack

| Categoria | Tecnologia |
|-----------|------------|
| Linguagem | Java 21 |
| Framework | Spring Boot 3.3.5 (Web, Data JPA, Security, Validation) |
| Segurança | Spring Security + JWT (jjwt 0.12) + BCrypt |
| Persistência | Spring Data JPA / Hibernate |
| Banco de dados | H2 (dev) · PostgreSQL (prod) |
| Documentação | springdoc-openapi (Swagger UI) |
| Testes | JUnit 5, Mockito, Spring MockMvc, AssertJ |
| Build | Maven |
| Container | Docker, Docker Compose |

### Arquitetura

O projeto segue uma **arquitetura em camadas** com separação clara de responsabilidades. As entidades JPA **nunca são expostas** diretamente — toda entrada e saída da API passa por **DTOs**.

```
Cliente HTTP
     │
     ▼
┌─────────────┐   valida DTOs, converte respostas
│ Controller  │   (@RestController, Bean Validation)
└─────────────┘
     │
     ▼
┌─────────────┐   regras de negócio, escopo do usuário dono
│  Service    │   (@Service, @Transactional)
└─────────────┘
     │
     ▼
┌─────────────┐   acesso a dados (Spring Data JPA)
│ Repository  │
└─────────────┘
     │
     ▼
┌─────────────┐   entidades JPA (User, Task)
│   Model     │
└─────────────┘

Camadas transversais:
• security/   → filtro JWT, JwtService, UserDetailsService, entry point 401
• config/     → SecurityConfig, OpenApiConfig
• dto/        → objetos de request/response (nunca expõem entidades)
• mapper/     → conversão entidade ⇄ DTO
• exception/  → @RestControllerAdvice + exceções de domínio
```

**Fluxo de autenticação:** o cliente se cadastra ou faz login → recebe um **JWT** → envia o token no header `Authorization: Bearer <token>` → o `JwtAuthenticationFilter` valida o token a cada requisição e popula o contexto de segurança.

### Como rodar localmente

#### Pré-requisitos

- **Java 21** (para rodar sem Docker — não precisa ter Maven instalado, o projeto inclui o **Maven Wrapper**)
- **Docker** e **Docker Compose** (para rodar com containers)

#### Opção 1 — Sem Docker (H2 em memória)

```bash
# Clonar o repositório
git clone https://github.com/LeoMolinn/task-manager-api.git
cd task-manager-api

# Rodar a aplicação (perfil dev + H2, padrão)
./mvnw spring-boot:run
```

> No Windows, use `mvnw.cmd` no lugar de `./mvnw`.

A API sobe em **http://localhost:8080**. O console do H2 fica em `http://localhost:8080/h2-console` (JDBC URL: `jdbc:h2:mem:taskmanager`, usuário `sa`, sem senha).

#### Opção 2 — Com Docker (aplicação + PostgreSQL)

```bash
# Sobe a API já conectada a um PostgreSQL
docker compose up --build
```

Isso inicia dois containers: `task-manager-db` (PostgreSQL 16) e `task-manager-api` (a aplicação, no perfil `postgres`).

### Documentação da API (Swagger)

Com a aplicação rodando, acesse:

- **Swagger UI:** http://localhost:8080/swagger-ui.html
- **OpenAPI JSON:** http://localhost:8080/v3/api-docs

Na Swagger UI, use o botão **Authorize** e informe o token (`Bearer` é adicionado automaticamente) para testar os endpoints protegidos.

### 🔗 Tabela de endpoints

| Método | Endpoint | Autenticação | Descrição |
|--------|----------|:------------:|-----------|
| `POST` | `/api/auth/register` | ❌ | Cadastra um novo usuário e retorna um JWT |
| `POST` | `/api/auth/login` | ❌ | Autentica e retorna um JWT |
| `GET` | `/api/tasks` | ✅ | Lista as tarefas do usuário autenticado |
| `POST` | `/api/tasks` | ✅ | Cria uma nova tarefa |
| `GET` | `/api/tasks/{id}` | ✅ | Busca uma tarefa por id |
| `PUT` | `/api/tasks/{id}` | ✅ | Atualiza uma tarefa existente |
| `DELETE` | `/api/tasks/{id}` | ✅ | Remove uma tarefa |

### 📡 Exemplos de requisições (curl)

**1. Cadastrar um usuário** (retorna o token)

```bash
curl -X POST http://localhost:8080/api/auth/register \
  -H "Content-Type: application/json" \
  -d '{
    "name": "Leonardo Molin de Andrade",
    "email": "leonardo@example.com",
    "password": "s3cur3-p4ss"
  }'
```

**2. Fazer login** (também retorna o token)

```bash
curl -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{
    "email": "leonardo@example.com",
    "password": "s3cur3-p4ss"
  }'
```

Resposta:

```json
{
  "token": "eyJhbGciOiJIUzI1NiJ9...",
  "tokenType": "Bearer",
  "expiresInSeconds": 86400,
  "email": "leonardo@example.com",
  "name": "Leonardo Molin de Andrade"
}
```

**3. Guardar o token em uma variável e criar uma tarefa**

```bash
TOKEN="eyJhbGciOiJIUzI1NiJ9..."   # cole o token retornado acima

curl -X POST http://localhost:8080/api/tasks \
  -H "Authorization: Bearer $TOKEN" \
  -H "Content-Type: application/json" \
  -d '{
    "title": "Estudar Spring Security",
    "description": "Revisar filtros e JWT",
    "status": "IN_PROGRESS",
    "priority": "HIGH",
    "dueDate": "2026-12-31"
  }'
```

**4. Listar as tarefas**

```bash
curl http://localhost:8080/api/tasks \
  -H "Authorization: Bearer $TOKEN"
```

**5. Atualizar uma tarefa**

```bash
curl -X PUT http://localhost:8080/api/tasks/1 \
  -H "Authorization: Bearer $TOKEN" \
  -H "Content-Type: application/json" \
  -d '{
    "title": "Estudar Spring Security",
    "description": "Concluído",
    "status": "DONE",
    "priority": "MEDIUM"
  }'
```

**6. Remover uma tarefa**

```bash
curl -X DELETE http://localhost:8080/api/tasks/1 \
  -H "Authorization: Bearer $TOKEN"
```

### Testes

```bash
# Testes unitários (Surefire)
./mvnw test

# Testes unitários + integração (Failsafe)
./mvnw verify
```

O projeto separa **testes unitários** (`*Test`, com Mockito) de **testes de integração** (`*IT`, com MockMvc e contexto Spring completo), seguindo a convenção Maven Surefire/Failsafe.

### Estrutura do projeto

```
task-manager-api/
├── src/main/java/com/leomolin/taskmanager/
│   ├── config/          # SecurityConfig, OpenApiConfig
│   ├── controller/      # AuthController, TaskController
│   ├── dto/             # DTOs de auth, task e erro
│   ├── exception/       # GlobalExceptionHandler + exceções de domínio
│   ├── mapper/          # Conversão entidade ⇄ DTO
│   ├── model/           # Entidades User, Task + enums
│   ├── repository/      # Repositórios Spring Data JPA
│   ├── security/        # Filtro JWT, JwtService, UserDetailsService
│   └── service/         # AuthService, TaskService
├── src/main/resources/  # application*.yml (dev / postgres)
├── src/test/            # Testes unitários e de integração
├── Dockerfile           # Build multi-stage
├── docker-compose.yml   # App + PostgreSQL
├── mvnw / mvnw.cmd      # Maven Wrapper (Linux/Mac · Windows)
└── pom.xml
```

---

## 🇺🇸 English

### Overview

A REST API for personal task management. Each user registers, authenticates via **JWT**, and manages **only their own tasks** — a user can never see or modify another user's tasks. The project was built with a focus on **best practices**, **layered architecture**, and **test coverage**, serving as a back-end skills showcase.

### Features

- **JWT authentication** — registration and login with **BCrypt**-hashed passwords
- **Full task CRUD** — title, description, status, priority, creation and due dates
- **Per-user isolation** — every task is bound to its owner
- **Protected endpoints** — access only with a valid token
- **Input validation** (Bean Validation) with clear messages
- **Global exception handling** with standardized error responses
- **Interactive documentation** with Swagger / OpenAPI
- **Unit and integration tests** (JUnit 5, Mockito, MockMvc)
- **Docker + docker-compose** (application + PostgreSQL)
- **In-memory H2** for development and **PostgreSQL** ready for production

### Tech stack

| Category | Technology |
|----------|------------|
| Language | Java 21 |
| Framework | Spring Boot 3.3.5 (Web, Data JPA, Security, Validation) |
| Security | Spring Security + JWT (jjwt 0.12) + BCrypt |
| Persistence | Spring Data JPA / Hibernate |
| Database | H2 (dev) · PostgreSQL (prod) |
| Documentation | springdoc-openapi (Swagger UI) |
| Testing | JUnit 5, Mockito, Spring MockMvc, AssertJ |
| Build | Maven |
| Container | Docker, Docker Compose |

### Architecture

The project follows a **layered architecture** with clear separation of concerns. JPA entities are **never exposed** directly — all API input and output goes through **DTOs**.

```
HTTP Client
     │
     ▼
┌─────────────┐   validates DTOs, converts responses
│ Controller  │   (@RestController, Bean Validation)
└─────────────┘
     │
     ▼
┌─────────────┐   business rules, owner scoping
│  Service    │   (@Service, @Transactional)
└─────────────┘
     │
     ▼
┌─────────────┐   data access (Spring Data JPA)
│ Repository  │
└─────────────┘
     │
     ▼
┌─────────────┐   JPA entities (User, Task)
│   Model     │
└─────────────┘

Cross-cutting layers:
• security/   → JWT filter, JwtService, UserDetailsService, 401 entry point
• config/     → SecurityConfig, OpenApiConfig
• dto/        → request/response objects (never expose entities)
• mapper/     → entity ⇄ DTO conversion
• exception/  → @RestControllerAdvice + domain exceptions
```

**Authentication flow:** the client registers or logs in → receives a **JWT** → sends it in the `Authorization: Bearer <token>` header → the `JwtAuthenticationFilter` validates the token on every request and populates the security context.

### Running locally

#### Prerequisites

- **Java 21** (to run without Docker — no Maven installation needed, the project ships the **Maven Wrapper**)
- **Docker** and **Docker Compose** (to run with containers)

#### Option 1 — Without Docker (in-memory H2)

```bash
git clone https://github.com/LeoMolinn/task-manager-api.git
cd task-manager-api
./mvnw spring-boot:run
```

> On Windows, use `mvnw.cmd` instead of `./mvnw`.

The API starts at **http://localhost:8080**. The H2 console is at `http://localhost:8080/h2-console` (JDBC URL: `jdbc:h2:mem:taskmanager`, user `sa`, no password).

#### Option 2 — With Docker (application + PostgreSQL)

```bash
docker compose up --build
```

This starts two containers: `task-manager-db` (PostgreSQL 16) and `task-manager-api` (the application, running the `postgres` profile).

### API documentation (Swagger)

With the application running:

- **Swagger UI:** http://localhost:8080/swagger-ui.html
- **OpenAPI JSON:** http://localhost:8080/v3/api-docs

In Swagger UI, click **Authorize** and paste your token to try the protected endpoints.

### Endpoints

| Method | Endpoint | Auth | Description |
|--------|----------|:----:|-------------|
| `POST` | `/api/auth/register` | ❌ | Register a new user and return a JWT |
| `POST` | `/api/auth/login` | ❌ | Authenticate and return a JWT |
| `GET` | `/api/tasks` | ✅ | List the authenticated user's tasks |
| `POST` | `/api/tasks` | ✅ | Create a new task |
| `GET` | `/api/tasks/{id}` | ✅ | Get a task by id |
| `PUT` | `/api/tasks/{id}` | ✅ | Update an existing task |
| `DELETE` | `/api/tasks/{id}` | ✅ | Delete a task |

### Request examples (curl)

**1. Register a user** (returns the token)

```bash
curl -X POST http://localhost:8080/api/auth/register \
  -H "Content-Type: application/json" \
  -d '{
    "name": "Leonardo Molin de Andrade",
    "email": "leonardo@example.com",
    "password": "s3cur3-p4ss"
  }'
```

**2. Log in** (also returns the token)

```bash
curl -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{ "email": "leonardo@example.com", "password": "s3cur3-p4ss" }'
```

**3. Store the token and create a task**

```bash
TOKEN="eyJhbGciOiJIUzI1NiJ9..."   # paste the token returned above

curl -X POST http://localhost:8080/api/tasks \
  -H "Authorization: Bearer $TOKEN" \
  -H "Content-Type: application/json" \
  -d '{
    "title": "Learn Spring Security",
    "description": "Review filters and JWT",
    "status": "IN_PROGRESS",
    "priority": "HIGH",
    "dueDate": "2026-12-31"
  }'
```

**4. List tasks**

```bash
curl http://localhost:8080/api/tasks -H "Authorization: Bearer $TOKEN"
```

**5. Update / 6. Delete** — same pattern with `PUT /api/tasks/{id}` and `DELETE /api/tasks/{id}`.

### Testing

```bash
./mvnw test      # unit tests (Surefire)
./mvnw verify    # unit + integration tests (Failsafe)
```

Unit tests (`*Test`, Mockito) are separated from integration tests (`*IT`, MockMvc with a full Spring context), following the Maven Surefire/Failsafe convention.

---

## Sobre o autor / About the author

**Leonardo Molin de Andrade**
Desenvolvedor Back-end Júnior · Bacharelado em Ciências da Computação

- LinkedIn: [Leonardo Molin de Andrade](https://www.linkedin.com/in/leonardo-molin-de-andrade/) 
- GitHub: [@LeoMolinn](https://github.com/LeoMolinn)
- Email: lmolindeandrade@gmail.com

> 🇧🇷 Projeto desenvolvido como parte do meu portfólio profissional. Feedbacks são muito bem-vindos!
> 🇺🇸 Built as part of my professional portfolio. Feedback is very welcome!

## Licença / License

Distribuído sob a licença MIT. Veja [`LICENSE`](LICENSE) para mais detalhes. / Distributed under the MIT License. See [`LICENSE`](LICENSE) for details.
