# Task API

API REST para gerenciamento de tarefas com autenticação JWT, controle de acesso por roles e documentação Swagger.

## 🌐 Demo

Acesse:
**[https://task-api-frontend-vercel.vercel.app](https://task-api-frontend-vercel.vercel.app)**


> [!WARNING]
> **Tempo de inicialização — leia antes de testar**
>
> A API está hospedada no plano gratuito do [Render](https://render.com), que hiberna o servidor após **1 hora de inatividade**.
>
> Na primeira requisição após esse período, a aplicação pode levar **até 1 minuto para responder** enquanto o servidor é reiniciado. Isso é esperado e não indica erro.
>
> **Após a inicialização, a aplicação responde normalmente.** Basta aguardar o carregamento inicial e seguir usando sem interrupções.

---

---

## Sumário

- [Tecnologias](#tecnologias)
- [Requisitos](#requisitos)
- [Configuração e execução](#configuração-e-execução)
- [Variáveis de ambiente](#variáveis-de-ambiente)
- [Autenticação](#autenticação)
- [Endpoints](#endpoints)
  - [Auth](#auth)
  - [Usuários](#usuários)
  - [Tarefas](#tarefas)
- [Modelos de dados](#modelos-de-dados)
- [Tratamento de erros](#tratamento-de-erros)
- [Testes](#testes)

---

## 🛠️ Tecnologias

### Backend
![Java](https://img.shields.io/badge/Java_25-ED8B00?style=flat&logo=openjdk&logoColor=white)
![Spring Boot](https://img.shields.io/badge/Spring_Boot_4-6DB33F?style=flat&logo=springboot&logoColor=white)
![Spring Security](https://img.shields.io/badge/Spring_Security_7-6DB33F?style=flat&logo=springsecurity&logoColor=white)
![PostgreSQL](https://img.shields.io/badge/PostgreSQL_16-4169E1?style=flat&logo=postgresql&logoColor=white)
![Docker](https://img.shields.io/badge/Docker-2496ED?style=flat&logo=docker&logoColor=white)

### Frontend
![React](https://img.shields.io/badge/React_19-61DAFB?style=flat&logo=react&logoColor=black)
![TypeScript](https://img.shields.io/badge/TypeScript-3178C6?style=flat&logo=typescript&logoColor=white)
![Vite](https://img.shields.io/badge/Vite-646CFF?style=flat&logo=vite&logoColor=white)
![TailwindCSS](https://img.shields.io/badge/TailwindCSS-06B6D4?style=flat&logo=tailwindcss&logoColor=white)

### Deploy
![Render](https://img.shields.io/badge/Render-46E3B7?style=flat&logo=render&logoColor=black)
![Vercel](https://img.shields.io/badge/Vercel-000000?style=flat&logo=vercel&logoColor=white)

---

## 📁 Repositórios

| Projeto | Repositório |
|---|---|
| Backend (Java + Spring Boot) | [task-api-render](https://github.com/johnpligeiro/task-api-java) |
| Frontend (React + TypeScript) | [task-api-frontend-vercel](https://github.com/johnpligeiro/task-api-frontend) |


## Requisitos

- Java 25
- Docker Desktop
- Maven (ou use o `mvnw` incluído no projeto)

---

## Configuração e execução

**1. Clone o repositório**
```bash
git clone <url-do-repositorio>
cd task-api
```

**2. Crie o arquivo `.env`** na raiz do projeto a partir do exemplo:
```bash
cp .env.example .env
```
Preencha os valores conforme a seção [Variáveis de ambiente](#variáveis-de-ambiente).

**3. Suba o banco de dados**
```bash
docker compose up -d
```

**4. Execute a aplicação**
```bash
./mvnw spring-boot:run "-Dspring-boot.run.profiles=dev"
```

**5. Acesse a documentação interativa**
```
http://localhost:8080/swagger-ui.html
```

---

## Variáveis de ambiente

| Variável | Descrição | Exemplo |
|---|---|---|
| `DB_URL` | URL de conexão com o PostgreSQL | `jdbc:postgresql://localhost:5432/task_db` |
| `DB_USERNAME` | Usuário do banco | `postgres` |
| `DB_PASSWORD` | Senha do banco | `postgres` |
| `JWT_SECRET` | Chave secreta para assinar o token (mín. 256 bits) | `minha-chave-com-mais-de-256-bits-12345` |
| `JWT_EXPIRATION` | Expiração do token em milissegundos | `86400000` (24h) |
| `SERVER_PORT` | Porta da aplicação | `8080` |

---

## Autenticação

A API utiliza **JWT Bearer Token**.

**Fluxo:**
1. Registre um usuário em `POST /api/v1/auth/register`
2. Faça login em `POST /api/v1/auth/login` e copie o `accessToken`
3. Inclua o token no header de todas as requisições autenticadas:

```
Authorization: Bearer <seu_token_aqui>
```

**No Swagger UI:** clique em **Authorize** (ícone de cadeado), cole o token no campo `bearerAuth` e clique em **Authorize**.

---

## Endpoints

### Auth

Rotas públicas — não requerem autenticação.

---

#### `POST /api/v1/auth/register`

Registra um novo usuário com role `USER` por padrão.

**Request body:**
```json
{
  "name": "João Silva",
  "email": "joao@email.com",
  "password": "senha123"
}
```

**Validações:**
- `name`: obrigatório
- `email`: obrigatório, formato válido, único no sistema
- `password`: obrigatório, mínimo 8 caracteres

**Response `201 Created`:**
```json
{
  "accessToken": "eyJhbGciOiJIUzI1NiJ9...",
  "tokenType": "Bearer",
  "expiresIn": 86400000,
  "user": {
    "id": "550e8400-e29b-41d4-a716-446655440000",
    "name": "João Silva",
    "email": "joao@email.com",
    "role": "USER",
    "active": true,
    "createdAt": "2026-05-01T19:00:00",
    "updatedAt": "2026-05-01T19:00:00"
  }
}
```

**Responses de erro:**

| Código | Descrição |
|---|---|
| `400` | Dados inválidos (campo faltando ou formato incorreto) |
| `409` | Email já cadastrado |

---

#### `POST /api/v1/auth/login`

Autentica o usuário e retorna o token JWT.

**Request body:**
```json
{
  "email": "joao@email.com",
  "password": "senha123"
}
```

**Response `200 OK`:**
```json
{
  "accessToken": "eyJhbGciOiJIUzI1NiJ9...",
  "tokenType": "Bearer",
  "expiresIn": 86400000,
  "user": {
    "id": "550e8400-e29b-41d4-a716-446655440000",
    "name": "João Silva",
    "email": "joao@email.com",
    "role": "USER",
    "active": true,
    "createdAt": "2026-05-01T19:00:00",
    "updatedAt": "2026-05-01T19:00:00"
  }
}
```

**Responses de erro:**

| Código | Descrição |
|---|---|
| `400` | Dados inválidos |
| `401` | Credenciais incorretas |

---

### Usuários

Todas as rotas requerem autenticação.

---

#### `GET /api/v1/users`

Lista todos os usuários ativos.

> 🔒 Requer role **ADMIN**

**Response `200 OK`:**
```json
[
  {
    "id": "550e8400-e29b-41d4-a716-446655440000",
    "name": "João Silva",
    "email": "joao@email.com",
    "role": "USER",
    "active": true,
    "createdAt": "2026-05-01T19:00:00",
    "updatedAt": "2026-05-01T19:00:00"
  }
]
```

**Responses de erro:**

| Código | Descrição |
|---|---|
| `401` | Token inválido ou expirado |
| `403` | Acesso negado (não é ADMIN) |

---

#### `GET /api/v1/users/{id}`

Busca um usuário pelo ID.

> 🔒 Requer role **ADMIN** ou ser o **próprio usuário**

**Path param:** `id` — UUID do usuário

**Response `200 OK`:**
```json
{
  "id": "550e8400-e29b-41d4-a716-446655440000",
  "name": "João Silva",
  "email": "joao@email.com",
  "role": "USER",
  "active": true,
  "createdAt": "2026-05-01T19:00:00",
  "updatedAt": "2026-05-01T19:00:00"
}
```

**Responses de erro:**

| Código | Descrição |
|---|---|
| `401` | Token inválido ou expirado |
| `403` | Acesso negado |
| `404` | Usuário não encontrado |

---

#### `PUT /api/v1/users/{id}`

Atualiza nome e/ou senha do usuário.

> 🔒 Requer role **ADMIN** ou ser o **próprio usuário**

**Path param:** `id` — UUID do usuário

**Request body:**
```json
{
  "name": "João Silva Atualizado",
  "password": "novaSenha123"
}
```

**Validações:**
- `name`: obrigatório
- `password`: opcional, mínimo 8 caracteres se informado

**Response `200 OK`:** objeto `UserResponse` atualizado

**Responses de erro:**

| Código | Descrição |
|---|---|
| `400` | Dados inválidos |
| `401` | Token inválido ou expirado |
| `403` | Acesso negado |
| `404` | Usuário não encontrado |

---

#### `DELETE /api/v1/users/{id}`

Desativa o usuário (soft delete — o registro permanece no banco com `active: false`).

> 🔒 Requer role **ADMIN**

**Path param:** `id` — UUID do usuário

**Response `204 No Content`**

**Responses de erro:**

| Código | Descrição |
|---|---|
| `401` | Token inválido ou expirado |
| `403` | Acesso negado |
| `404` | Usuário não encontrado |

---

#### `PATCH /api/v1/users/{id}/role`

Altera a role de um usuário.

> 🔒 Requer role **ADMIN**

**Path param:** `id` — UUID do usuário

**Request body:**
```json
{
  "role": "ADMIN"
}
```

**Valores válidos para `role`:** `USER`, `ADMIN`

**Response `200 OK`:** objeto `UserResponse` com a role atualizada

**Responses de erro:**

| Código | Descrição |
|---|---|
| `400` | Role inválida |
| `401` | Token inválido ou expirado |
| `403` | Acesso negado |
| `404` | Usuário não encontrado |

---

### Tarefas

Todas as rotas requerem autenticação.

> **Regra de visibilidade:** usuário com role `USER` vê e manipula apenas suas próprias tarefas. Usuário com role `ADMIN` acessa todas as tarefas.

---

#### `GET /api/v1/tasks`

Lista tarefas. `USER` retorna apenas as suas; `ADMIN` retorna todas.

**Response `200 OK`:**
```json
[
  {
    "id": "660e8400-e29b-41d4-a716-446655440001",
    "title": "Implementar testes",
    "description": "Cobertura mínima de 80%",
    "status": "PENDING",
    "priority": "HIGH",
    "dueDate": "2026-05-31",
    "ownerId": "550e8400-e29b-41d4-a716-446655440000",
    "ownerName": "João Silva",
    "createdAt": "2026-05-01T19:00:00",
    "updatedAt": "2026-05-01T19:00:00"
  }
]
```

---

#### `GET /api/v1/tasks/{id}`

Busca uma tarefa pelo ID.

**Path param:** `id` — UUID da tarefa

**Response `200 OK`:** objeto `TaskResponse`

**Responses de erro:**

| Código | Descrição |
|---|---|
| `401` | Token inválido ou expirado |
| `403` | Acesso negado (tarefa de outro usuário) |
| `404` | Tarefa não encontrada |

---

#### `POST /api/v1/tasks`

Cria uma nova tarefa associada ao usuário autenticado.

**Request body:**
```json
{
  "title": "Implementar testes",
  "description": "Cobertura mínima de 80%",
  "status": "PENDING",
  "priority": "HIGH",
  "dueDate": "2026-05-31"
}
```

**Validações:**
- `title`: obrigatório, mínimo 3 caracteres
- `status`: obrigatório — valores: `PENDING`, `IN_PROGRESS`, `DONE`
- `priority`: obrigatório — valores: `LOW`, `MEDIUM`, `HIGH`
- `dueDate`: opcional, não pode ser data no passado
- `description`: opcional

**Response `201 Created`:** objeto `TaskResponse`

**Responses de erro:**

| Código | Descrição |
|---|---|
| `400` | Dados inválidos |
| `401` | Token inválido ou expirado |

---

#### `PUT /api/v1/tasks/{id}`

Atualiza todos os campos de uma tarefa.

> 🔒 Requer ser **dono da tarefa** ou **ADMIN**

**Path param:** `id` — UUID da tarefa

**Request body:** mesmo formato do `POST /tasks`

**Response `200 OK`:** objeto `TaskResponse` atualizado

**Responses de erro:**

| Código | Descrição |
|---|---|
| `400` | Dados inválidos |
| `401` | Token inválido ou expirado |
| `403` | Acesso negado |
| `404` | Tarefa não encontrada |

---

#### `PATCH /api/v1/tasks/{id}/status`

Atualiza apenas o status de uma tarefa.

> 🔒 Requer ser **dono da tarefa** ou **ADMIN**

**Path param:** `id` — UUID da tarefa

**Request body:**
```json
{
  "status": "IN_PROGRESS"
}
```

**Valores válidos para `status`:** `PENDING`, `IN_PROGRESS`, `DONE`

**Response `200 OK`:** objeto `TaskResponse` com status atualizado

**Responses de erro:**

| Código | Descrição |
|---|---|
| `400` | Status inválido |
| `401` | Token inválido ou expirado |
| `403` | Acesso negado |
| `404` | Tarefa não encontrada |

---

#### `DELETE /api/v1/tasks/{id}`

Remove uma tarefa permanentemente.

> 🔒 Requer ser **dono da tarefa** ou **ADMIN**

**Path param:** `id` — UUID da tarefa

**Response `204 No Content`**

**Responses de erro:**

| Código | Descrição |
|---|---|
| `401` | Token inválido ou expirado |
| `403` | Acesso negado |
| `404` | Tarefa não encontrada |

---

## Modelos de dados

### User

| Campo | Tipo | Descrição |
|---|---|---|
| `id` | UUID | Identificador único |
| `name` | String | Nome completo |
| `email` | String | Email único |
| `password` | String | Senha (BCrypt — nunca retornada) |
| `role` | Enum | `USER` \| `ADMIN` |
| `active` | Boolean | `false` indica soft delete |
| `createdAt` | LocalDateTime | Data de criação (automático) |
| `updatedAt` | LocalDateTime | Data de atualização (automático) |

### Task

| Campo | Tipo | Descrição |
|---|---|---|
| `id` | UUID | Identificador único |
| `title` | String | Título da tarefa |
| `description` | String | Descrição detalhada (opcional) |
| `status` | Enum | `PENDING` \| `IN_PROGRESS` \| `DONE` |
| `priority` | Enum | `LOW` \| `MEDIUM` \| `HIGH` |
| `dueDate` | LocalDate | Data de vencimento (opcional) |
| `owner` | User | Usuário dono da tarefa |
| `createdAt` | LocalDateTime | Data de criação (automático) |
| `updatedAt` | LocalDateTime | Data de atualização (automático) |

---

## Tratamento de erros

Todos os erros retornam o seguinte formato padrão:

```json
{
  "timestamp": "2026-05-01T19:00:00",
  "status": 400,
  "error": "Bad Request",
  "message": "Erro de validação nos campos enviados",
  "path": "/api/v1/tasks",
  "details": [
    "Título é obrigatório",
    "Status é obrigatório"
  ]
}
```

O campo `details` aparece apenas em erros de validação (`400`).

### Tabela de erros

| Código | Situação |
|---|---|
| `400 Bad Request` | Dados inválidos ou campos obrigatórios ausentes |
| `401 Unauthorized` | Token ausente, inválido ou expirado |
| `403 Forbidden` | Usuário autenticado mas sem permissão para o recurso |
| `404 Not Found` | Recurso não encontrado |
| `409 Conflict` | Email já cadastrado ou violação de unicidade |
| `500 Internal Server Error` | Erro inesperado no servidor |

---

## Testes

Execute todos os testes:
```bash
./mvnw test
```

Execute apenas os testes de uma camada:
```bash
# Testes de repositório
./mvnw test -Dtest="*RepositoryTest"

# Testes de service
./mvnw test -Dtest="*ServiceTest"
```

### Cobertura

| Camada | Tipo | Ferramenta |
|---|---|---|
| Repository | Integração com H2 | `@SpringBootTest` + `@ActiveProfiles("test")` |
| Service | Unitário | JUnit 5 + Mockito |
| Controller | — | A implementar |

---

## Estrutura do projeto

```
src/
├── main/java/com/taskapi/task_api/
│   ├── config/          # JpaConfig, SecurityConfig, SwaggerConfig
│   ├── controller/      # AuthController, UserController, TaskController
│   ├── domain/
│   │   ├── entity/      # User, Task
│   │   └── enums/       # Role, TaskStatus, TaskPriority
│   ├── dto/
│   │   ├── request/     # DTOs de entrada
│   │   └── response/    # DTOs de saída
│   ├── exception/       # GlobalExceptionHandler, exceções customizadas
│   ├── mapper/          # UserMapper, TaskMapper
│   ├── repository/      # UserRepository, TaskRepository
│   ├── security/        # JwtService, JwtAuthFilter, UserDetailsServiceImpl
│   └── service/         # AuthService, UserService, TaskService
└── test/java/com/taskapi/task_api/
    ├── repository/      # UserRepositoryTest, TaskRepositoryTest
    └── service/         # AuthServiceTest, UserServiceTest, TaskServiceTest
```
