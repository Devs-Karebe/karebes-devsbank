# DevBank

![Java](https://img.shields.io/badge/Java-21-red?style=for-the-badge&logo=openjdk)
![Spring Boot](https://img.shields.io/badge/Spring%20Boot-3.x-6DB33F?style=for-the-badge&logo=springboot&logoColor=white)
![PostgreSQL](https://img.shields.io/badge/PostgreSQL-16-4169E1?style=for-the-badge&logo=postgresql&logoColor=white)
![Docker](https://img.shields.io/badge/Docker-Compose-2496ED?style=for-the-badge&logo=docker&logoColor=white)
![License](https://img.shields.io/badge/License-MIT-yellow?style=for-the-badge)

## 📌 Sobre o projeto

DevBank e uma REST API bancaria educacional desenvolvida com **Java 21** e **Spring Boot 3**. O projeto simula operacoes de um banco digital, incluindo criacao de contas, consulta de saldo e registro de investimentos ou resgates em moedas estrangeiras.

O modulo de cambio consulta taxas em tempo real pela **ExchangeRate-API** e possui fallback offline automatico. Caso a API externa esteja indisponivel, a aplicacao usa uma tabela local de taxas para manter o fluxo funcional.

O projeto foi estruturado com arquitetura modular por dominio, separando responsabilidades em modulos como `account`, `exchange` e `investment`. No cambio, o projeto utiliza **Strategy Pattern**, permitindo adicionar novas fontes de conversao sem alterar o fluxo principal.

## ✨ Funcionalidades

- Criacao de contas bancarias com saldo inicial.
- Consulta de conta por UUID.
- Consulta de saldo.
- Conversao cambial entre moedas.
- Integracao com ExchangeRate-API.
- Fallback offline automatico para cotacoes.
- Execucao de investimento em moeda estrangeira.
- Execucao de resgate.
- Registro imutavel do historico de investimentos.
- Persistencia da origem da taxa usada: `API` ou `FALLBACK`.
- Tratamento padronizado de respostas e erros.
- Versionamento de banco com Flyway.
- Testes unitarios com JUnit 5 e Mockito.

## 🧠 Decisoes arquiteturais e padroes utilizados

### Arquitetura modular por dominio

O projeto evita uma estrutura flat tradicional e organiza o codigo por dominio de negocio:

- `account`: gestao de contas.
- `exchange`: regras de conversao cambial.
- `investment`: operacoes de investimento e resgate.
- `core`: configuracoes globais, exceptions e handlers.
- `shareds`: enums e responses reutilizaveis.

Essa abordagem melhora a leitura do codigo, reduz acoplamento e facilita a evolucao independente de cada modulo.

### UUID como chave primaria

As entidades utilizam `UUID` como identificador em vez de `Long`. Isso reduz previsibilidade de IDs em APIs publicas e facilita cenarios distribuidos.

### Records para DTOs

Os DTOs de request e response foram implementados com `record`, garantindo imutabilidade, menor boilerplate e maior clareza na representacao dos contratos da API.

### Strategy Pattern no modulo exchange

O modulo de cambio usa uma interface comum para estrategias de conversao:

- `ApiConversionStrategy`: consulta taxas pela ExchangeRate-API.
- `FallbackConversionStrategy`: usa uma tabela local offline.

Essa decisao segue o **Open/Closed Principle**: novas fontes de cambio podem ser adicionadas criando novas estrategias, sem modificar diretamente o servico principal.

### Exchange sem entity nem repository

O modulo `exchange` nao possui entidade nem repository. A conversao em si nao e tratada como agregado persistente. Em vez disso, os dados relevantes da conversao sao persistidos como snapshot dentro do registro de investimento.

### Snapshot imutavel da conversao

Cada investimento salva:

- moeda de origem;
- moeda de destino;
- valor original;
- valor convertido;
- taxa aplicada;
- origem da taxa (`API` ou `FALLBACK`);
- data da operacao.

Isso garante rastreabilidade historica mesmo que a cotacao mude no futuro.

### Registro de investimento imutavel

Investimentos e resgates sao registros historicos. Por isso, o projeto nao expoe operacoes de update ou delete para investimentos.

### Profiles separados

- `dev`: PostgreSQL local via Docker.
- `test`: H2 in-memory.
- `prod`: PostgreSQL com variaveis de ambiente obrigatorias.

## 🛠 Stack tecnologica

- Java 21
- Spring Boot 3
- Spring Web
- Spring Data JPA
- Hibernate
- PostgreSQL
- H2 Database
- Flyway
- Lombok
- Bean Validation
- JUnit 5
- Mockito
- Docker
- Docker Compose
- Maven

## ✅ Pre-requisitos

Antes de rodar o projeto, tenha instalado:

- Java 21+
- Maven 3.9+ ou Maven Wrapper incluso no projeto
- Docker
- Docker Compose
- Conta e API key da ExchangeRate-API

## 🚀 Como rodar localmente com Docker

### 1. Clone o repositorio

```bash
git clone <url-do-repositorio>
cd devsbank
```

### 2. Crie o arquivo `.env`

Use o `.env.example` como base:

```bash
cp .env.example .env
```

Em seguida, ajuste as variaveis conforme seu ambiente.

### 3. Suba o PostgreSQL e o pgAdmin

```bash
docker compose up -d postgres pgadmin
```

Servicos disponiveis:

- PostgreSQL: `localhost:5432`
- pgAdmin: `http://localhost:5050`

Credenciais padrao do pgAdmin:

```text
Email: admin@devbank.com
Senha: root
```

### 4. Rode a aplicacao

No Windows:

```bash
mvnw.cmd spring-boot:run
```

No Linux/macOS:

```bash
./mvnw spring-boot:run
```

Por padrao, a API sobe em:

```text
http://localhost:8080/api
```

> Observacao: o prefixo real pode ser ajustado em `server.servlet.context-path` no `application.properties`.

## 🔐 Variaveis de ambiente

Exemplo de `.env`:

```env
SPRING_PROFILES_ACTIVE=dev
SERVER_PORT=8080

DB_USER=postgres
DB_PASS=postgres

EXCHANGE_API_KEY=your_api_key_here
EXCHANGE_API_URL=https://v6.exchangerate-api.com/v6/
EXCHANGE_API_TIMEOUT=5

POSTGRES_DB=karebs_devbank
POSTGRES_USER=postgres
POSTGRES_PASSWORD=postgres
```

Descricao das principais variaveis:

| Variavel | Descricao |
| --- | --- |
| `SPRING_PROFILES_ACTIVE` | Profile ativo: `dev`, `test` ou `prod`. |
| `SERVER_PORT` | Porta HTTP da aplicacao. |
| `DB_URL` | URL JDBC usada em producao. |
| `DB_USER` | Usuario do banco de dados. |
| `DB_PASS` | Senha do banco de dados. |
| `EXCHANGE_API_KEY` | Chave de acesso da ExchangeRate-API. |
| `EXCHANGE_API_URL` | URL base da API de cambio. |
| `EXCHANGE_API_TIMEOUT` | Timeout da chamada externa em segundos. |
| `POSTGRES_DB` | Nome do banco criado pelo Docker Compose. |
| `POSTGRES_USER` | Usuario do PostgreSQL no Docker. |
| `POSTGRES_PASSWORD` | Senha do PostgreSQL no Docker. |

## 📡 Endpoints

Os exemplos abaixo consideram a base URL:

```text
http://localhost:8080/api
```

### Criar conta

```http
POST /api/accounts
Content-Type: application/json
```

Payload:

```json
{
  "name": "Koryon Dev",
  "initialBalance": 1500.00,
  "country": "Brasil"
}
```

Response `201 Created`:

```json
{
  "timestamp": "2026-06-27 13:20:10",
  "status": 201,
  "message": "Resource created successfully",
  "data": {
    "id": "7b02c9fd-7b6a-4f12-a9fd-4db46c27c020",
    "name": "Koryon Dev",
    "accountBalance": 1500.00,
    "country": "Brasil",
    "createdAt": "2026-06-27T13:20:10.123"
  }
}
```

### Buscar conta

```http
GET /api/accounts/{id}
```

Response `200 OK`:

```json
{
  "timestamp": "2026-06-27 13:21:00",
  "status": 200,
  "message": "Success",
  "data": {
    "id": "7b02c9fd-7b6a-4f12-a9fd-4db46c27c020",
    "name": "Koryon Dev",
    "accountBalance": 1500.00,
    "country": "Brasil",
    "createdAt": "2026-06-27T13:20:10.123"
  }
}
```

### Consultar saldo

```http
GET /api/accounts/{id}/balance
```

Response `200 OK`:

```json
{
  "timestamp": "2026-06-27 13:21:30",
  "status": 200,
  "message": "Success",
  "data": 1500.00
}
```

### Consultar conversao cambial

```http
GET /api/exchange?sourceCurrency=BRL&targetCurrency=USD&amount=500
```

Response `200 OK`:

```json
{
  "timestamp": "2026-06-27 13:22:00",
  "status": 200,
  "message": "Success",
  "data": {
    "convertedAmount": 96.6000,
    "appliedRate": 0.1932,
    "rateSource": "API"
  }
}
```

Caso a API externa esteja indisponivel, a resposta continua funcional usando fallback:

```json
{
  "timestamp": "2026-06-27 13:22:15",
  "status": 200,
  "message": "Success",
  "data": {
    "convertedAmount": 92.1000,
    "appliedRate": 0.1842,
    "rateSource": "FALLBACK"
  }
}
```

### Executar investimento

```http
POST /api/accounts/{accountId}/investments
Content-Type: application/json
```

Payload:

```json
{
  "operationType": "INVESTMENT",
  "sourceCurrency": "BRL",
  "targetCurrency": "USD",
  "amount": 500.00
}
```

Response `201 Created`:

```json
{
  "timestamp": "2026-06-27 13:23:00",
  "status": 201,
  "message": "Resource created successfully",
  "data": {
    "id": "f1d9f13a-0a8b-4d61-95a3-8e80f3d934e9",
    "accountId": "7b02c9fd-7b6a-4f12-a9fd-4db46c27c020",
    "operationType": "INVESTMENT",
    "sourceCurrency": "BRL",
    "targetCurrency": "USD",
    "sourceValue": 500.00,
    "targetValue": 96.6000,
    "appliedRate": 0.1932,
    "rateSource": "API",
    "heldOn": "2026-06-27T13:23:00.456"
  }
}
```

### Executar resgate

```http
POST /api/accounts/{accountId}/investments
Content-Type: application/json
```

Payload:

```json
{
  "operationType": "REDEMPTION",
  "sourceCurrency": "USD",
  "targetCurrency": "BRL",
  "amount": 92.00
}
```

Response `201 Created`:

```json
{
  "timestamp": "2026-06-27 13:24:00",
  "status": 201,
  "message": "Resource created successfully",
  "data": {
    "id": "967852f2-c828-4628-a18f-4dddf662a7d5",
    "accountId": "7b02c9fd-7b6a-4f12-a9fd-4db46c27c020",
    "operationType": "REDEMPTION",
    "sourceCurrency": "USD",
    "targetCurrency": "BRL",
    "sourceValue": 92.00,
    "targetValue": 499.5600,
    "appliedRate": 5.4300,
    "rateSource": "FALLBACK",
    "heldOn": "2026-06-27T13:24:00.789"
  }
}
```

### Listar investimentos da conta

```http
GET /api/accounts/{accountId}/investments
```

Response `200 OK`:

```json
{
  "timestamp": "2026-06-27 13:25:00",
  "status": 200,
  "message": "Success",
  "data": [
    {
      "id": "f1d9f13a-0a8b-4d61-95a3-8e80f3d934e9",
      "accountId": "7b02c9fd-7b6a-4f12-a9fd-4db46c27c020",
      "operationType": "INVESTMENT",
      "sourceCurrency": "BRL",
      "targetCurrency": "USD",
      "sourceValue": 500.00,
      "targetValue": 96.6000,
      "appliedRate": 0.1932,
      "rateSource": "API",
      "heldOn": "2026-06-27T13:23:00.456"
    }
  ]
}
```

### Detalhar investimento

```http
GET /api/accounts/{accountId}/investments/{investmentId}
```

Response `200 OK`:

```json
{
  "timestamp": "2026-06-27 13:26:00",
  "status": 200,
  "message": "Success",
  "data": {
    "id": "f1d9f13a-0a8b-4d61-95a3-8e80f3d934e9",
    "accountId": "7b02c9fd-7b6a-4f12-a9fd-4db46c27c020",
    "operationType": "INVESTMENT",
    "sourceCurrency": "BRL",
    "targetCurrency": "USD",
    "sourceValue": 500.00,
    "targetValue": 96.6000,
    "appliedRate": 0.1932,
    "rateSource": "API",
    "heldOn": "2026-06-27T13:23:00.456"
  }
}
```

### Exemplo de erro de validacao

Response `400 Bad Request`:

```json
{
  "timestamp": "2026-06-27 13:27:00",
  "status": 400,
  "error": "Validation Failed",
  "message": "Invalid request parameters",
  "path": "/api/accounts",
  "errors": {
    "name": "Name is required",
    "initialBalance": "Initial balance is required"
  }
}
```

## 🧪 Como rodar os testes

No Windows:

```bash
mvnw.cmd test
```

No Linux/macOS:

```bash
./mvnw test
```

Durante os testes, o projeto usa o profile `test` com banco **H2 in-memory**. As migrations do Flyway sao aplicadas em memoria, garantindo isolamento e repetibilidade.

## 📁 Estrutura de pacotes


```
├── 📁 src
│   ├── 📁 main
│   │   ├── 📁 java
│   │   │   └── 📁 karebs
│   │   │       └── 📁 backend
│   │   │           └── 📁 devsbank
│   │   │               ├── 📁 core
│   │   │               │   ├── 📁 configs
│   │   │               │   ├── 📁 exceptions
│   │   │               │   ├── 📁 handlers
│   │   │               │   └── 📁 security
│   │   │               ├── 📁 modules
│   │   │               │   ├── 📁 account
│   │   │               │   │   ├── 📁 controller
│   │   │               │   │   ├── 📁 dto
│   │   │               │   │   ├── 📁 entity
│   │   │               │   │   ├── 📁 repository
│   │   │               │   │   └── 📁 service
│   │   │               │   ├── 📁 exchange
│   │   │               │   │   ├── 📁 controller
│   │   │               │   │   │   └── ☕ ExchangeController.java
│   │   │               │   │   ├── 📁 dto
│   │   │               │   │   │   └── ☕ ExchangeResultResponse.java
│   │   │               │   │   ├── 📁 service
│   │   │               │   │   │   └── ☕ ExchangeService.java
│   │   │               │   │   └── 📁 strategy
│   │   │               │   │       ├── ☕ ApiConversionStrategy.java
│   │   │               │   │       ├── ☕ ConversionStrategy.java
│   │   │               │   │       └── ☕ FallbackConversionStrategy.java
│   │   │               │   ├── 📁 health
│   │   │               │   │   └── ☕ HealthController.java
│   │   │               │   └── 📁 investment
│   │   │               │       ├── 📁 controller
│   │   │               │       ├── 📁 dto
│   │   │               │       ├── 📁 entity
│   │   │               │       ├── 📁 repository
│   │   │               │       └── 📁 service
│   │   │               ├── 📁 shareds
│   │   │               │   ├── 📁 enums
│   │   │               │   └── 📁 response
│   │   │               └── ☕ DevsbankApplication.java
│   │   └── 📁 resources
│   │       ├── 📁 db
│   │       │   └── 📁 migration
│   │       │       ├── 📄 V1__create-table-account.sql
│   │       │       └── 📄 V2__create-table-investment.sql
│   │       ├── 📁 static
│   │       ├── 📁 templates
│   │       ├── 📄 application-dev.properties
│   │       ├── 📄 application-prod.properties
│   │       ├── 📄 application-test.properties
│   │       └── 📄 application.properties
│   └── 📁 test
│       └── 📁 java
│           └── 📁 karebs
│               └── 📁 backend
│                   └── 📁 devsbank
│                       ├── 📁 account
│                       │   └── 📁 service
│                       │       └── ☕ AccountServiceTest.java
│                       ├── 📁 exchange
│                       │   └── 📁 service
│                       │       └── ☕ ExchangeServiceTest.java
│                       ├── 📁 investment
│                       │   └── 📁 service
│                       │       └── ☕ InvestmentServiceTest.java
│                       └── ☕ DevsbankApplicationTests.java
```

## 🗄 Migrations

O schema do banco e versionado com Flyway:

```text
src/main/resources/db/migration
├── V1__create-table-account.sql
└── V2__create-table-investment.sql
```

Tabelas principais:

- `account`: contas bancarias.
- `investment`: historico imutavel de investimentos e resgates.

## 🔎 Health check

```http
GET /api/health
```

Response:

```json
{
  "status": "UP",
  "message": "API is operational and all core endpoints are responding successfully",
  "timestamp": "2026-06-27T13:30:00.000"
}
```

## 🧭 Proximos passos

- Adicionar autenticacao e autorizacao com JWT.
- Implementar usuarios e vinculo entre usuario e conta.
- Adicionar soft delete para entidades que possam ser desativadas.
- Tratar concorrencia em operacoes de saldo com locking otimista ou pessimista.
- Criar testes de integracao com Testcontainers.
- Adicionar documentacao OpenAPI/Swagger.
- Melhorar observabilidade com logs estruturados e metricas.
- Evoluir validacoes de moeda e padronizar codigos ISO 4217.

## 📄 Licenca

Este projeto usa a licenca MIT como referencia para distribuicao. Caso o projeto seja publicado, recomenda-se adicionar um arquivo `LICENSE` na raiz do repositorio com o texto oficial da licenca.
