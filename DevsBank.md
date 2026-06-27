# 💰 DevBank — Documentação Técnica v1.0
**Sistema**: DevBank  
**Versão**: 1.0 (Refatoração — Spring Boot REST API)  
**Data**: Junho 2026  
**Autor**: Software Document Architect  
**Status**: Draft — Aguardando revisão do dev

---

## 1. Visão Geral

O **DevBank** é um banco digital simulado que evoluirá de uma aplicação de terminal para uma **REST API** construída com Spring Boot. A v2.0 introduz persistência real com PostgreSQL, arquitetura em camadas com padrão Strategy para conversão cambial, cobertura de testes com JUnit 5 + Mockito, e base preparada para proteção de concorrência.

### 1.1 Objetivos da 1.0

| Objetivo | Descrição |
|---|---|
| REST API | Endpoints HTTP bem definidos substituem a UI de terminal |
| Arquitetura em camadas | Controller → Service → Repository → DB, sem pular camadas |
| Padrão Strategy | Lógica de conversão cambial desacoplada e extensível |
| Persistência | PostgreSQL via Docker em dev; H2 em memória nos testes |
| Testabilidade | ≥ 80% de cobertura nas classes de negócio |
| Concorrência | Operações de saldo protegidas contra race conditions |

---

## 2. Stack Tecnológica

| Camada | Tecnologia | Justificativa |
|---|---|---|
| Linguagem | Java 21 | LTS atual; records, text blocks, switch expressions |
| Framework | Spring Boot 3.x | Ecossistema de mercado; auto-config, DI, MVC |
| API | Spring Web (REST) | Controllers + ResponseEntity; padrão REST |
| Persistência | Spring Data JPA + Hibernate | Repository pattern nativo; menos boilerplate |
| Banco (dev) | PostgreSQL via Docker | Mesmo ambiente de produção; sem surpresas |
| Banco (test) | H2 in-memory | Testes rápidos e isolados; sem dependência externa |
| Testes | JUnit 5 + Mockito | Padrão de mercado; mocking de dependências |
| Câmbio | ExchangeRate-API (HTTP) | Mantida da v1; fallback offline preservado |
| Config | Spring profiles + .env | `application-dev.yml` e `application-test.yml` separados |
| Build | Maven | Padrão do ecossistema Spring |

---

## 3. Entidades e Modelo de Dados

### 3.1 Conta

| Atributo | Tipo Java | Coluna DB | Regra |
|---|---|---|---|
| `id` | Long | `id BIGSERIAL PK` | Gerado automaticamente |
| `nome` | String | `nome VARCHAR(100)` | Não nulo, não vazio |
| `saldo` | BigDecimal | `saldo NUMERIC(15,2)` | ≥ 0 sempre; CHECK constraint no DB |
| `pais` | String | `pais VARCHAR(60)` | Não nulo |
| `criadoEm` | LocalDateTime | `criado_em TIMESTAMP` | Preenchido automaticamente |

### 3.2 Investimento

| Atributo | Tipo Java | Coluna DB | Regra |
|---|---|---|---|
| `id` | Long | `id BIGSERIAL PK` | Gerado automaticamente |
| `conta` | Conta (FK) | `conta_id BIGINT FK` | Referência à conta dona |
| `tipo` | Enum TipoOperacao | `tipo VARCHAR(20)` | `INVESTIMENTO` ou `RESGATE` |
| `moedaOrigem` | String | `moeda_origem CHAR(3)` | ISO 4217 (ex: BRL) |
| `moedaDestino` | String | `moeda_destino CHAR(3)` | ISO 4217 (ex: USD) |
| `valorOrigem` | BigDecimal | `valor_origem NUMERIC(15,4)` | > 0 |
| `valorDestino` | BigDecimal | `valor_destino NUMERIC(15,4)` | > 0; calculado pela taxa |
| `taxaAplicada` | BigDecimal | `taxa_aplicada NUMERIC(10,6)` | Taxa usada na conversão |
| `fonteDoRate` | Enum FonteRate | `fonte_do_rate VARCHAR(10)` | `API` ou `FALLBACK` |
| `realizadoEm` | LocalDateTime | `realizado_em TIMESTAMP` | Timestamp da operação |

### 3.3 Schema SQL

```sql
CREATE TABLE conta (
    id          BIGSERIAL PRIMARY KEY,
    nome        VARCHAR(100) NOT NULL,
    saldo       NUMERIC(15, 2) NOT NULL CHECK (saldo >= 0),
    pais        VARCHAR(60) NOT NULL,
    criado_em   TIMESTAMP NOT NULL DEFAULT NOW()
);

CREATE TABLE investimento (
    id              BIGSERIAL PRIMARY KEY,
    conta_id        BIGINT NOT NULL REFERENCES conta(id),
    tipo            VARCHAR(20) NOT NULL CHECK (tipo IN ('INVESTIMENTO', 'RESGATE')),
    moeda_origem    CHAR(3) NOT NULL,
    moeda_destino   CHAR(3) NOT NULL,
    valor_origem    NUMERIC(15, 4) NOT NULL CHECK (valor_origem > 0),
    valor_destino   NUMERIC(15, 4) NOT NULL CHECK (valor_destino > 0),
    taxa_aplicada   NUMERIC(10, 6) NOT NULL,
    fonte_do_rate   VARCHAR(10) NOT NULL CHECK (fonte_do_rate IN ('API', 'FALLBACK')),
    realizado_em    TIMESTAMP NOT NULL DEFAULT NOW()
);
```

---

## 4. Arquitetura em Camadas

```
Client (Postman / Frontend)
        │
        ▼ HTTP Request
┌───────────────────┐
│   Controller      │  ← Recebe request, valida entrada básica, delega ao Service
│  (Spring MVC)     │    Retorna ResponseEntity com status HTTP correto
└────────┬──────────┘
         │
         ▼
┌───────────────────┐
│    Service        │  ← Contém toda a lógica de negócio e regras
│                   │    Orquestra Repository + CambioService
└────────┬──────────┘
         │                    ┌─────────────────────────┐
         ├───────────────────►│    CambioService        │
         │                    │  (Strategy Pattern)     │
         │                    └────────────┬────────────┘
         │                                 │
         │                    ┌────────────┴────────────┐
         │                    │  ConversaoStrategy      │ ← interface
         │                    ├─────────────────────────┤
         │                    │  ApiConversaoStrategy   │ ← chama ExchangeRate-API
         │                    │  FallbackConversaoStrategy │ ← taxas simuladas
         │                    └─────────────────────────┘
         │
         ▼
┌───────────────────┐
│   Repository      │  ← Interface Spring Data JPA
│  (Spring Data)    │    ContaRepository, InvestimentoRepository
└────────┬──────────┘
         │
         ▼
┌───────────────────┐
│   Database        │  ← PostgreSQL (dev) / H2 (test)
└───────────────────┘
```

### Regra de ouro das camadas
Nenhuma camada pode acessar uma camada não-adjacente. Controller nunca acessa Repository diretamente. Service nunca renderiza resposta HTTP.

---

## 5. Padrão Strategy — Conversão Cambial

O Strategy resolve o problema de múltiplas estratégias de obtenção de taxa sem `if/else` espalhado pelo código.

```java
// Interface
public interface ConversaoStrategy {
    ResultadoConversao converter(String moedaOrigem, String moedaDestino, BigDecimal valor);
    boolean isDisponivel(); // usado pelo CambioService para decidir qual strategy usar
}

// Implementação 1 — API real
@Component
public class ApiConversaoStrategy implements ConversaoStrategy {
    // chama ExchangeRate-API via HttpClient
    // lança exceção se indisponível → CambioService captura e usa fallback
}

// Implementação 2 — Fallback offline
@Component
public class FallbackConversaoStrategy implements ConversaoStrategy {
    // taxas simuladas em Map<String, BigDecimal>
    // sempre disponível
}

// Orquestrador no Service
@Service
public class CambioService {
    private final ApiConversaoStrategy apiStrategy;
    private final FallbackConversaoStrategy fallbackStrategy;

    public ResultadoConversao obterConversao(String origem, String destino, BigDecimal valor) {
        if (apiStrategy.isDisponivel()) {
            return apiStrategy.converter(origem, destino, valor);
        }
        return fallbackStrategy.converter(origem, destino, valor); // fallback automático
    }
}
```

**Por que Strategy aqui?** Amanhã você pode adicionar uma terceira fonte de câmbio (ex: AwesomeAPI) criando apenas uma nova classe que implementa `ConversaoStrategy` — sem tocar em nada existente. Isso é o **Open/Closed Principle** do SOLID na prática.

---

## 6. Endpoints da API

### Conta

| Método | Endpoint | Descrição | Status de sucesso |
|---|---|---|---|
| POST | `/api/contas` | Cria uma nova conta | 201 Created |
| GET | `/api/contas/{id}` | Retorna dados da conta | 200 OK |
| GET | `/api/contas/{id}/saldo` | Retorna saldo atual | 200 OK |

### Investimento

| Método | Endpoint | Descrição | Status de sucesso |
|---|---|---|---|
| POST | `/api/contas/{id}/investimentos` | Executa um investimento ou resgate | 201 Created |
| GET | `/api/contas/{id}/investimentos` | Lista todos os investimentos da conta | 200 OK |
| GET | `/api/contas/{id}/investimentos/{invId}` | Detalha um investimento específico | 200 OK |

### Câmbio

| Método | Endpoint | Descrição | Status de sucesso |
|---|---|---|---|
| GET | `/api/cambio?origem=BRL&destino=USD` | Consulta taxa atual (sem executar operação) | 200 OK |

### Exemplo de payload — POST `/api/contas/{id}/investimentos`

```json
// Request
{
  "tipo": "INVESTIMENTO",
  "moedaOrigem": "BRL",
  "moedaDestino": "USD",
  "valorOrigem": 500.00
}

// Response 201
{
  "id": 1,
  "tipo": "INVESTIMENTO",
  "moedaOrigem": "BRL",
  "moedaDestino": "USD",
  "valorOrigem": 500.00,
  "valorDestino": 92.15,
  "taxaAplicada": 5.4254,
  "fonteDoRate": "API",
  "realizadoEm": "2026-06-23T14:30:00"
}
```

---

## 7. Regras de Negócio (RN)

### Domínio: Conta

| ID | Nome | Regra | Enforcement |
|---|---|---|---|
| RN-CONTA-001 | Saldo não-negativo | Saldo jamais pode ficar abaixo de R$ 0,00 | `ContaService.debitar()` + CHECK constraint no DB |
| RN-CONTA-002 | Valor positivo | Valor de qualquer operação deve ser > 0 | `InvestimentoService.validar()` |
| RN-CONTA-003 | Saldo suficiente | Valor a investir deve ser ≤ saldo disponível | `ContaService.validarSaldo()` antes do débito |

### Domínio: Investimento

| ID | Nome | Regra | Enforcement |
|---|---|---|---|
| RN-INV-001 | Atomicidade | Débito do saldo + registro do investimento ocorrem na mesma transação DB | `@Transactional` em `InvestimentoService.executar()` |
| RN-INV-002 | Moedas distintas | Moeda origem ≠ moeda destino | `InvestimentoService.validar()` |
| RN-INV-003 | Imutabilidade | Investimento registrado não pode ser alterado ou excluído | Nenhum método de update/delete no Repository |
| RN-INV-004 | Rastreabilidade | Taxa e fonte (API/FALLBACK) sempre persistidas | `InvestimentoService.executar()` — campos obrigatórios |

### Domínio: Câmbio

| ID | Nome | Regra | Enforcement |
|---|---|---|---|
| RN-CAMBIO-001 | Fallback automático | Falha na API → sistema usa fallback sem interromper o fluxo | `CambioService` — try/catch + Strategy |
| RN-CAMBIO-002 | Transparência | Resposta sempre indica se a taxa veio de API ou FALLBACK | Campo `fonteDoRate` no response |

---

## 8. Estrutura de Pacotes

```
br.com.devbank
├── DevBankApplication.java
│
├── controller
│   ├── ContaController.java
│   ├── InvestimentoController.java
│   └── CambioController.java
│
├── service
│   ├── ContaService.java
│   ├── InvestimentoService.java
│   └── CambioService.java            ← orquestra as strategies
│
├── strategy
│   ├── ConversaoStrategy.java        ← interface
│   ├── ApiConversaoStrategy.java     ← implementação API real
│   └── FallbackConversaoStrategy.java ← implementação offline
│
├── repository
│   ├── ContaRepository.java          ← extends JpaRepository<Conta, Long>
│   └── InvestimentoRepository.java   ← extends JpaRepository<Investimento, Long>
│
├── model
│   ├── Conta.java                    ← @Entity
│   ├── Investimento.java             ← @Entity
│   ├── TipoOperacao.java             ← enum: INVESTIMENTO, RESGATE
│   └── FonteRate.java                ← enum: API, FALLBACK
│
├── dto
│   ├── CriarContaRequest.java
│   ├── ContaResponse.java
│   ├── CriarInvestimentoRequest.java
│   ├── InvestimentoResponse.java
│   └── ResultadoConversao.java
│
├── exception
│   ├── SaldoInsuficienteException.java
│   ├── ContaNaoEncontradaException.java
│   └── GlobalExceptionHandler.java   ← @RestControllerAdvice
│
└── config
    └── AppConfig.java                ← beans, HttpClient, env vars
```

---

## 9. Configuração de Profiles

### `application-dev.yml` (PostgreSQL Docker)
```yaml
spring:
  datasource:
    url: jdbc:postgresql://localhost:5432/devbank
    username: ${DB_USER}
    password: ${DB_PASS}
  jpa:
    hibernate:
      ddl-auto: validate        # schema gerenciado manualmente
    show-sql: true
```

### `application-test.yml` (H2 in-memory)
```yaml
spring:
  datasource:
    url: jdbc:h2:mem:devbank-test;DB_CLOSE_DELAY=-1
    driver-class-name: org.h2.Driver
  jpa:
    hibernate:
      ddl-auto: create-drop     # cria e destrói a cada execução de teste
    database-platform: org.hibernate.dialect.H2Dialect
```

---

## 10. Plano de Testes

| Classe | Cenários prioritários | Mock |
|---|---|---|
| `ContaService` | Criar conta válida; débito ok; débito com saldo insuficiente; saldo negativo rejeitado | `ContaRepository` |
| `InvestimentoService` | Executar com taxa API; executar com fallback; valor zero rejeitado; moedas iguais rejeitadas; atomicidade (rollback em falha) | `ContaService`, `CambioService`, `InvestimentoRepository` |
| `CambioService` | API disponível → usa ApiStrategy; API lança exceção → usa FallbackStrategy | `ApiConversaoStrategy`, `FallbackConversaoStrategy` |
| `ApiConversaoStrategy` | Parse de JSON válido; resposta malformada lança exceção | HttpClient (mock ou WireMock) |
| `ContaController` | POST retorna 201; GET retorna 200; conta inexistente retorna 404 | `ContaService` |

---

## 11. Concorrência — Proteção de Saldo

| Cenário | Risco | Solução |
|---|---|---|
| Duas requisições simultâneas debitam o saldo da mesma conta | Race condition → saldo negativo | `@Transactional` + lock pessimista via `SELECT ... FOR UPDATE` no Repository |
| Leitura de saldo seguida de débito sem atomicidade | TOCTOU | Operação completa dentro de uma única transação com lock |
| Múltiplas consultas de taxa em paralelo | Sem risco (read-only) | Nenhum lock necessário |

```java
// No ContaRepository
@Lock(LockModeType.PESSIMISTIC_WRITE)
@Query("SELECT c FROM Conta c WHERE c.id = :id")
Optional<Conta> findByIdComLock(@Param("id") Long id);
```

---

## 12. Fora de Escopo (v2.0)

| Item | Motivo |
|---|---|
| Autenticação / JWT | Projeto educacional; pode ser adicionado em v3.0 |
| Frontend | API-first; frontend é responsabilidade separada |
| Deploy em cloud | Base preparada (profiles, Docker); execução local por ora |
| Múltiplas contas por usuário | Modelo simples intencional para o aprendizado |
