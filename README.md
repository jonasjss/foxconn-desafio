# 🎓 Foxconn Desafio - API de Gerenciamento de Alunos

API REST desenvolvida com **Spring Boot 3** para gerenciamento de alunos, matérias e notas, utilizando banco de dados H2 em memória.

---

## 📋 Funcionalidades

- ✅ **Cadastrar aluno** com matrícula, nome, sexo, data de nascimento e matérias/notas
- ✅ **Atualizar dados do aluno** (nome, sexo, data de nascimento) e suas matérias (inserir/excluir)
- ✅ **Listar todos os alunos** com paginação e filtro por matéria
- ✅ **Listar alunos com notas superiores a 8.0**
- ✅ **Buscar aluno por matrícula**
- ✅ **Excluir aluno** por matrícula
- ✅ **Autenticação JWT** para proteger endpoints de escrita
- ✅ **Validação de dados de entrada** com mensagens descritivas
- ✅ **Tratamento global de exceções** com respostas padronizadas
- ✅ **Documentação interativa** via Swagger UI (com botão Authorize)
- ✅ **Testes unitários e de integração** (20 testes)
- ✅ **Dados iniciais** populados automaticamente ao iniciar
- ✅ **CORS configurado** para requisições de qualquer origem
- ✅ **Logging automático** de todas as requisições HTTP
- ✅ **Health Check** via Spring Actuator
- ✅ **Perfis** de desenvolvimento, produção e teste
- ✅ **Paginação** na listagem de alunos
- ✅ **Filtro por matéria** na listagem

---

## 🛠️ Tecnologias

| Tecnologia | Versão |
|------------|--------|
| Java | 21 |
| Spring Boot | 3.5.4 |
| Spring Data JPA | - |
| Spring Security | - |
| Spring Validation | - |
| H2 Database | - |
| JJWT | 0.12.6 |
| Lombok | - |
| SpringDoc OpenAPI | 2.8.6 |
| Spring Actuator | - |
| Maven | - |

---

## 🚀 Como Executar

### Pré-requisitos

- **JDK 21 ou superior**
- **Git**
- Não é necessário instalar Maven manualmente, pois o projeto já possui **Maven Wrapper** (`mvnw` / `mvnw.cmd`)

Verifique a versão do Java instalada:

```bash
java -version
```

> ⚠️ O projeto está configurado para compilar com **Java 21**. Caso esteja usando uma versão inferior, a aplicação pode falhar com o erro `release version 21 not supported`.

### Passos

#### Linux/macOS

```bash
# 1. Clone o repositório
git clone https://github.com/jonasjss/foxconn-desafio.git

# 2. Acesse o diretório
cd foxconn-desafio

# 3. Execute a aplicação
./mvnw spring-boot:run

# Ou com perfil específico:
./mvnw spring-boot:run -Dspring-boot.run.profiles=dev
```

#### Windows CMD

```bat
REM 1. Clone o repositório
git clone https://github.com/jonasjss/foxconn-desafio.git

REM 2. Acesse o diretório
cd foxconn-desafio

REM 3. Execute a aplicação
mvnw.cmd spring-boot:run

REM Ou com perfil específico:
mvnw.cmd spring-boot:run -Dspring-boot.run.profiles=dev
```

#### Windows PowerShell

```powershell
# 1. Clone o repositório
git clone https://github.com/jonasjss/foxconn-desafio.git

# 2. Acesse o diretório
cd foxconn-desafio

# 3. Execute a aplicação
.\mvnw.cmd spring-boot:run

# Ou com perfil específico:
.\mvnw.cmd spring-boot:run -Dspring-boot.run.profiles=dev
```

A aplicação iniciará em **http://localhost:8080**.

> ⚠️ **Importante:** Ao acessar `http://localhost:8080` você será redirecionado automaticamente para o **Swagger UI** (`/swagger-ui.html`), onde poderá visualizar e testar todos os endpoints da API.
>
> Se preferir usar diretamente os endpoints via `curl` ou outra ferramenta, consulte a seção [📚 Endpoints](#-endpoints) abaixo.

### Avaliação rápida

Após iniciar a aplicação, acesse:

| Recurso | URL |
|---------|-----|
| Swagger UI | http://localhost:8080/swagger-ui.html |
| Health Check | http://localhost:8080/actuator/health |
| API de alunos | http://localhost:8080/api/alunos |

Credenciais padrão para autenticação JWT:

```json
{
  "username": "admin",
  "password": "admin123"
}
```

---

## 🔐 Autenticação JWT

A API utiliza **JWT (JSON Web Token)** como diferencial de segurança. A regra é simples:

| Tipo de endpoint | Autenticação |
|------------------|--------------|
| `GET /api/alunos/**` | Público, não precisa de token |
| `POST /api/alunos` | Protegido, precisa de token |
| `PUT /api/alunos/{matricula}` | Protegido, precisa de token |
| `DELETE /api/alunos/{matricula}` | Protegido, precisa de token |
| `/auth/login`, Swagger, H2 Console e Actuator | Públicos |

Isso permite que o avaliador consulte os dados livremente e use autenticação apenas para operações que alteram informações.

### Obter Token

```bash
curl -X POST http://localhost:8080/auth/login \
  -H "Content-Type: application/json" \
  -d '{
    "username": "admin",
    "password": "admin123"
  }'
```

**Resposta:**
```json
{
  "token": "eyJhbGciOiJIUzI1NiJ9...",
  "mensagem": "Login realizado com sucesso"
}
```

### Usar Token nas Requisições

Em clientes como Postman, Insomnia ou `curl`, envie o token no header `Authorization` no formato `Bearer <token>`:

```bash
curl -X POST http://localhost:8080/api/alunos \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer eyJhbGciOiJIUzI1NiJ9..." \
  -d '{...}'
```

> No header HTTP, o prefixo `Bearer` é obrigatório. Exemplo: `Authorization: Bearer eyJhbGciOiJIUzI1NiJ9...`

### Testar Autenticação pelo Swagger UI

1. Acesse `http://localhost:8080/swagger-ui.html`.
2. Execute o endpoint `POST /auth/login` usando as credenciais padrão.
3. Copie o valor retornado no campo `token`.
4. Clique no botão **Authorize** no topo do Swagger.
5. Cole **somente o token** no campo de autorização.
6. Confirme em **Authorize** e depois em **Close**.
7. Execute os endpoints protegidos (`POST`, `PUT` ou `DELETE`) normalmente.

> No Swagger, não é necessário digitar `Bearer` antes do token, pois a configuração OpenAPI já informa que o esquema é do tipo Bearer JWT.

### Exemplo de Erro sem Token

Se um endpoint protegido for chamado sem token ou com token inválido, a API retorna `401 Unauthorized`.

### Credenciais Padrão

| Campo | Valor |
|-------|-------|
| Username | `admin` |
| Password | `admin123` |

> Essas credenciais são valores padrão apenas para facilitar a avaliação local do desafio. Em outro ambiente, podem ser sobrescritas por variáveis de ambiente: `AUTH_USERNAME`, `AUTH_PASSWORD` e `JWT_SECRET`.

---

## 📚 Endpoints

### 1. Cadastrar Aluno

**`POST /api/alunos`** 🔒 (requer token)

**Request body:**
```json
{
  "matricula": 1004,
  "nome": "Ana Costa",
  "sexo": "F",
  "dataNascimento": "2002-03-10",
  "materias": [
    {
      "materia": "Matemática",
      "notaFinal": 9.0
    },
    {
      "materia": "Português",
      "notaFinal": 8.5
    }
  ]
}
```

**Response:** `201 Created`
```json
{
  "matricula": 1004,
  "nome": "Ana Costa",
  "sexo": "F",
  "dataNascimento": "2002-03-10",
  "materias": [
    { "id": 4, "materia": "Matemática", "notaFinal": 9.0 },
    { "id": 5, "materia": "Português", "notaFinal": 8.5 }
  ]
}
```

### 2. Atualizar Aluno

**`PUT /api/alunos/{matricula}`** 🔒 (requer token)

**Request body:** (sem o campo `matricula`)
```json
{
  "nome": "Ana Costa Atualizada",
  "sexo": "F",
  "dataNascimento": "2002-03-10",
  "materias": [
    {
      "materia": "Matemática",
      "notaFinal": 10.0
    }
  ]
}
```

**Response:** `200 OK`
```json
{
  "matricula": 1004,
  "nome": "Ana Costa Atualizada",
  "sexo": "F",
  "dataNascimento": "2002-03-10",
  "materias": [
    { "id": 6, "materia": "Matemática", "notaFinal": 10.0 }
  ]
}
```

### 3. Listar Todos os Alunos

**`GET /api/alunos`** ✅ (público)

**Parâmetros de consulta (opcionais):**

| Parâmetro | Tipo | Padrão | Descrição |
|-----------|------|--------|-----------|
| `pagina` | int | 0 | Número da página (0-based) |
| `tamanho` | int | 10 | Quantidade por página |
| `materia` | string | - | Filtro por nome da matéria |

**Exemplos:**

```bash
# Listar todos (página 1, 10 itens)
curl http://localhost:8080/api/alunos

# Listar com paginação
curl "http://localhost:8080/api/alunos?pagina=0&tamanho=5"

# Filtrar por matéria
curl "http://localhost:8080/api/alunos?materia=Matemática"

# Combinar paginação + filtro
curl "http://localhost:8080/api/alunos?pagina=0&tamanho=10&materia=Português"
```

**Response:** `200 OK`
```json
{
  "content": [
    {
      "matricula": 1,
      "nome": "Erik Oliver",
      "sexo": "M",
      "dataNascimento": "1987-10-10",
      "materias": [
        { "id": 1, "materia": "Matemática", "notaFinal": 10 },
        { "id": 2, "materia": "Física", "notaFinal": 9 }
      ]
    }
  ],
  "page": 0,
  "size": 10,
  "totalElements": 6,
  "totalPages": 1
}
```

### 4. Listar Alunos com Notas > 8.0

**`GET /api/alunos/notas-maiores-que-oito`** ✅ (público)

```bash
curl http://localhost:8080/api/alunos/notas-maiores-que-oito
```

**Response:** `200 OK` - Retorna apenas alunos que possuem notas superiores a 8.0 e, em cada aluno, exibe somente as matérias cuja nota final é maior que 8.0.

### 5. Buscar Aluno por Matrícula

**`GET /api/alunos/{matricula}`** ✅ (público)

```bash
curl http://localhost:8080/api/alunos/1
```

**Response:** `200 OK` ou `404 Not Found`

### 6. Excluir Aluno

**`DELETE /api/alunos/{matricula}`** 🔒 (requer token)

```bash
curl -X DELETE http://localhost:8080/api/alunos/1004 \
  -H "Authorization: Bearer eyJhbGciOiJIUzI1NiJ9..."
```

**Response:** `204 No Content` ou `404 Not Found`

---

## 📖 Documentação Interativa (Swagger)

Com a aplicação rodando, acesse:

- **Swagger UI:** http://localhost:8080/swagger-ui.html
- **OpenAPI JSON:** http://localhost:8080/v3/api-docs

### Como testar no Swagger com autenticação:

1. Acesse http://localhost:8080/swagger-ui.html
2. Clique no botão **"Authorize"** (🔒) no topo da página
3. Cole o token JWT obtido no `/auth/login`
4. Clique em **"Authorize"** e depois **"Close"**
5. Agora você pode testar todos os endpoints protegidos diretamente pelo Swagger

---

## 🗄️ Banco de Dados H2

Console web disponível em: **http://localhost:8080/h2-console/**

> O console é registrado explicitamente pela aplicação em `/h2-console/*` para facilitar a validação do banco em memória durante a avaliação.
>
> ⚠️ Na tela de login do H2 Console, confira se o campo **JDBC URL** está exatamente como `jdbc:h2:mem:foxconndb`. Não use o valor padrão `jdbc:h2:~/test`, pois ele tenta abrir/criar um banco local em arquivo e pode gerar o erro `Database ".../test" not found`.

| Propriedade | Valor |
|-------------|-------|
| JDBC URL | `jdbc:h2:mem:foxconndb` |
| Usuário | `sa` |
| Senha | *(vazio)* |

As tabelas são criadas pelo arquivo `src/main/resources/schema.sql`, garantindo a mesma ordem visual das colunas do enunciado:

```sql
REGISTRO_ALUNO(MATRICULA, NOME, SEXO, DATA_NASCIMENTO)
ALUNO_MATERIA(ID, MATRICULA, MATERIA, NOTA_FINAL)
```

Para visualizar os alunos ordenados por matrícula no H2 Console, execute:

```sql
SELECT * FROM REGISTRO_ALUNO ORDER BY MATRICULA;
```

---

## 🔧 Dados Iniciais

Ao iniciar a aplicação, os seguintes alunos são automaticamente criados:

| Matrícula | Nome | Sexo | Matérias (notas) |
|-----------|------|------|-------------------|
| 1 | Erik Oliver | M | Matemática (10), Física (9) |
| 2 | Rafael Dinarzio | M | Geografia (8), Inglês (10) |
| 3 | Daniel Limis | M | Matemática (5), Geografia (6), Inglês (7) |
| 4 | Gustavo Zangotto | M | Sem matérias cadastradas |
| 5 | Gabriel Milhote | M | Sem matérias cadastradas |
| 6 | Bia Santos | F | Matemática (10) |

---

## 🧪 Testes

O projeto possui **20 testes** no total:
- **9 testes unitários** para `AlunoService` (Mockito)
- **9 testes de controller** para `AlunoController` (MockMvc)
- **2 testes de integração** com banco H2 real (`@SpringBootTest`)

```bash
# Linux/macOS - executar todos os testes
./mvnw test
```

```bat
REM Windows CMD - executar todos os testes
mvnw.cmd test
```

```powershell
# Windows PowerShell - executar todos os testes
.\mvnw.cmd test
```

---

## 📁 Estrutura do Projeto

```
src/
├── main/
│   ├── java/br/com/foxconn/desafio/
│   │   ├── config/
│   │   │   ├── CorsConfig.java           # Configuração CORS
│   │   │   ├── DataInitializer.java       # Dados iniciais
│   │   │   ├── H2ConsoleConfig.java       # Registro explícito do console H2
│   │   │   ├── JwtAuthenticationFilter.java # Filtro JWT
│   │   │   ├── JwtTokenProvider.java      # Geração/validação de tokens
│   │   │   ├── LoggingConfig.java         # Log de requisições
│   │   │   ├── OpenApiConfig.java         # Swagger com Authorize
│   │   │   └── SecurityConfig.java        # Configuração de segurança
│   │   ├── controller/
│   │   │   ├── AlunoController.java       # Endpoints de alunos
│   │   │   └── AuthController.java        # Endpoint de login
│   │   ├── dto/
│   │   │   ├── request/
│   │   │   │   ├── AlunoRequest.java      # DTO de cadastro
│   │   │   │   ├── AlunoUpdateRequest.java # DTO de atualização
│   │   │   │   ├── LoginRequest.java      # DTO de login
│   │   │   │   └── MateriaRequest.java    # DTO de matéria
│   │   │   └── response/
│   │   │       ├── AlunoResponse.java     # DTO de resposta
│   │   │       ├── ErroResponse.java      # DTO de erro
│   │   │       ├── MateriaResponse.java   # DTO de matéria
│   │   │       └── TokenResponse.java     # DTO de token
│   │   ├── entity/
│   │   │   ├── Aluno.java                 # Entidade REGISTRO_ALUNO
│   │   │   └── AlunoMateria.java          # Entidade ALUNO_MATERIA
│   │   ├── exception/
│   │   │   ├── AlunoNaoEncontradoException.java
│   │   │   ├── GlobalExceptionHandler.java # Handler global
│   │   │   └── MatriculaJaCadastradaException.java
│   │   ├── repository/
│   │   │   ├── AlunoMateriaRepository.java
│   │   │   └── AlunoRepository.java
│   │   └── service/
│   │       └── AlunoService.java          # Lógica de negócio
│   └── resources/
│       ├── application.properties         # Configuração principal
│       ├── application-dev.properties     # Perfil de desenvolvimento
│       ├── application-prod.properties    # Perfil de produção
│       ├── application-test.properties    # Perfil de teste
│       └── schema.sql                     # Criação explícita das tabelas
└── test/
    └── java/br/com/foxconn/desafio/
        ├── FoxconnDesafioIntegrationTest.java # Teste de integração
        ├── controller/
        │   └── AlunoControllerTest.java    # Teste do controller
        └── service/
            └── AlunoServiceTest.java       # Teste do service
```

---

## 🌐 Perfis de Execução

| Perfil | Comando | Descrição |
|--------|---------|-----------|
| `dev` | Linux/macOS: `./mvnw spring-boot:run -Dspring-boot.run.profiles=dev`<br>Windows CMD: `mvnw.cmd spring-boot:run -Dspring-boot.run.profiles=dev`<br>Windows PowerShell: `.\mvnw.cmd spring-boot:run -Dspring-boot.run.profiles=dev` | SQL detalhado, logs DEBUG |
| `prod` | Linux/macOS: `./mvnw spring-boot:run -Dspring-boot.run.profiles=prod`<br>Windows CMD: `mvnw.cmd spring-boot:run -Dspring-boot.run.profiles=prod`<br>Windows PowerShell: `.\mvnw.cmd spring-boot:run -Dspring-boot.run.profiles=prod` | SQL oculto, logs WARN |
| `test` | *(usado automaticamente nos testes)* | SQL oculto, logs WARN |

---

## ♻️ Health Check

```bash
curl http://localhost:8080/actuator/health
```

**Response:**
```json
{
  "status": "UP"
}
```

---

## 🐛 Códigos de Erro

| Código | Significado |
|--------|-------------|
| `400 Bad Request` | Dados inválidos na requisição |
| `401 Unauthorized` | Token JWT ausente ou inválido |
| `404 Not Found` | Aluno não encontrado |
| `409 Conflict` | Matrícula já cadastrada |
| `500 Internal Server Error` | Erro interno inesperado |

---

## 📄 Licença

Este projeto foi desenvolvido como parte de um desafio técnico."# foxconn-desafio"  
