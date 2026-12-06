# Payment Platform
## Plataforma de Pagamentos e Transferências com Microsserviços

![Java](https://img.shields.io/badge/Java-25-orange)
![Spring Boot](https://img.shields.io/badge/Spring%20Boot-4.x-brightgreen)
![Architecture](https://img.shields.io/badge/Architecture-Microservices-blue)
![Messaging](https://img.shields.io/badge/Messaging-Kafka-black)
![Database](https://img.shields.io/badge/Database-PostgreSQL-blue)

## 1. Visão geral

O **Payment Platform** é uma plataforma financeira desenvolvida utilizando arquitetura de microsserviços, com foco em pagamentos, transferências entre contas, gerenciamento de clientes e movimentações financeiras.

O projeto tem como objetivo implementar conceitos avançados de engenharia de software e sistemas distribuídos, simulando os desafios arquiteturais encontrados em plataformas bancárias e fintechs.

### Objetivos técnicos

- Implementar arquitetura baseada em microsserviços.
- Aplicar Domain-Driven Design (DDD).
- Utilizar Arquitetura Hexagonal.
- Implementar comunicação síncrona e assíncrona.
- Utilizar Apache Kafka para processamento de eventos.
- Garantir consistência das operações financeiras.
- Implementar padrões de resiliência.
- Implementar observabilidade distribuída.
- Aplicar segurança utilizando OAuth2 e JWT.
- Desenvolver testes unitários, integração e testes de carga.

---

## 2. Arquitetura do sistema

A solução será dividida em microsserviços independentes, cada um responsável por um domínio específico do negócio.

### 2.1 Diagrama de contexto — C4

```mermaid
flowchart TB
    CUSTOMER[Cliente]
    ADMIN[Administrador]

    SYSTEM[Payment Platform]

    CUSTOMER -->|Realiza operações| SYSTEM
    ADMIN -->|Gerencia plataforma| SYSTEM

    SYSTEM -->|Notificações| CUSTOMER
```

### 2.2 Diagrama de arquitetura

```mermaid
flowchart TB
    FRONT[Angular Frontend]

    GATEWAY[API Gateway]
    KEYCLOAK[Keycloak IAM]

    CUSTOMER[Customer Service]
    ACCOUNT[Account Service]
    TRANSFER[Transfer Service]
    LEDGER[Ledger Service]
    PAYMENT[Payment Service]
    FRAUD[Fraud Service]
    NOTIFICATION[Notification Service]

    KAFKA[(Apache Kafka)]

    DB1[(Customer DB)]
    DB2[(Account DB)]
    DB3[(Transfer DB)]
    DB4[(Ledger DB)]
    DB5[(Payment DB)]
    DB6[(Fraud DB)]
    DB7[(Notification DB)]

    FRONT --> GATEWAY
    GATEWAY --> KEYCLOAK

    GATEWAY --> CUSTOMER
    GATEWAY --> ACCOUNT
    GATEWAY --> TRANSFER
    GATEWAY --> PAYMENT

    TRANSFER --> CUSTOMER
    TRANSFER --> ACCOUNT
    TRANSFER --> LEDGER
    TRANSFER --> FRAUD

    CUSTOMER --> DB1
    ACCOUNT --> DB2
    TRANSFER --> DB3
    LEDGER --> DB4
    PAYMENT --> DB5
    FRAUD --> DB6
    NOTIFICATION --> DB7

    CUSTOMER --> KAFKA
    ACCOUNT --> KAFKA
    TRANSFER --> KAFKA
    LEDGER --> KAFKA
    PAYMENT --> KAFKA
    FRAUD --> KAFKA
    KAFKA --> NOTIFICATION
```

### 2.3 Princípios arquiteturais

1. Cada microsserviço deve possuir responsabilidade de negócio bem definida.
2. Cada microsserviço deve ser proprietário exclusivo do seu banco de dados.
3. Não é permitido acessar diretamente o banco de outro microsserviço.
4. A comunicação síncrona será realizada através de APIs REST.
5. A comunicação assíncrona será realizada através do Apache Kafka.
6. As regras de negócio devem permanecer independentes da infraestrutura.
7. Cada microsserviço deve poder ser implantado e escalado independentemente.
8. Os contratos de comunicação devem ser versionados.
9. Não utilizar transações distribuídas envolvendo bancos de diferentes microsserviços.
10. Falhas externas não devem comprometer a integridade financeira.

---

## 3. Microsserviços e responsabilidades

| Microsserviço | Responsabilidade | Banco |
|---|---|---|
| Customer Service | Cadastro de clientes | PostgreSQL |
| Account Service | Gerenciamento de contas | PostgreSQL |
| Transfer Service | Orquestração de transferências | PostgreSQL |
| Ledger Service | Registro financeiro | PostgreSQL |
| Payment Service | Processamento de pagamentos | PostgreSQL |
| Fraud Service | Análise antifraude | PostgreSQL |
| Notification Service | Notificações | PostgreSQL |

### 3.1 Customer Service

Responsável pelo gerenciamento dos clientes.

Documentação detalhada:

- [README do Customer Service](src/backend/microservices/customer-service/README.md)
- [Coleção Bruno](src/backend/microservices/customer-service/bruno/README.md)
- [Observabilidade](src/backend/microservices/customer-service/OBSERVABILITY.md)

**Funcionalidades:**
- Cadastro de clientes.
- Atualização cadastral.
- Consulta de clientes.
- Controle da situação cadastral.
- Consulta das contas associadas.

**Entidades principais:**
- Customer
- CustomerAddress
- CustomerDocument

**Eventos publicados:**
- CustomerCreated
- CustomerUpdated
- CustomerBlocked

### 3.2 Account Service

Responsável pelo gerenciamento operacional das contas.

**Funcionalidades:**
- Abertura de contas.
- Consulta de contas.
- Bloqueio e desbloqueio.
- Controle de situação.
- Associação de contas aos clientes.

**Entidades principais:**
- Account
- AccountType
- AccountStatus

**Eventos publicados:**
- AccountCreated
- AccountBlocked
- AccountUnblocked

**Regra importante:** o Account Service não será responsável pela contabilização financeira ou pela manutenção do saldo contábil.

### 3.3 Transfer Service

Responsável pela orquestração das transferências entre contas.

**Funcionalidades:**
- Solicitação de transferência.
- Validação das regras de negócio.
- Orquestração do fluxo.
- Controle de status.
- Tratamento de falhas.
- Consulta de transferências.

**Entidades principais:**
- Transfer
- TransferStatus
- TransferAttempt

**Eventos publicados:**
- TransferRequested
- TransferProcessing
- TransferCompleted
- TransferFailed
- TransferRejected

### 3.4 Ledger Service

Responsável pelo registro das movimentações financeiras.

É o serviço responsável por manter a integridade contábil das operações.

**Funcionalidades:**
- Registro de débitos.
- Registro de créditos.
- Consulta de lançamentos.
- Consulta de saldo.
- Registro de estornos.
- Controle de idempotência financeira.

**Entidades principais:**
- LedgerTransaction
- LedgerEntry
- AccountBalance

**Regra fundamental:**

Toda operação financeira deve respeitar o princípio das partidas dobradas.

Para cada transferência:

- Deve existir um lançamento de débito.
- Deve existir um lançamento de crédito.
- A soma dos lançamentos deve ser zero.
- Os lançamentos devem ser persistidos atomicamente.

Exemplo:

| Conta | Tipo | Valor |
|---|---|---:|
| 10001 | Débito | -500,00 |
| 10002 | Crédito | +500,00 |
| Total | | 0,00 |

O saldo será mantido por meio de uma projeção atualizada atomicamente com os lançamentos, permitindo consultas eficientes.

### 3.5 Payment Service

Responsável pelo processamento de pagamentos.

**Funcionalidades:**
- Pagamentos.
- Pagamentos agendados.
- Consulta de pagamentos.
- Cancelamento quando permitido.
- Processamento de solicitações de pagamento.

**Entidades principais:**
- Payment
- PaymentMethod
- PaymentSchedule

**Eventos publicados:**
- PaymentRequested
- PaymentCompleted
- PaymentFailed
- PaymentCancelled

### 3.6 Fraud Service

Responsável pela análise de risco das transações.

**Funcionalidades:**
- Análise de valores.
- Identificação de movimentações suspeitas.
- Controle de frequência de transações.
- Avaliação de risco.
- Aprovação ou rejeição de operações.

**Entidades principais:**
- FraudAnalysis
- FraudRule
- FraudDecision

**Eventos publicados:**
- FraudApproved
- FraudRejected
- FraudReviewRequired

### 3.7 Notification Service

Responsável pelas notificações da plataforma.

**Funcionalidades:**
- Notificação de transferência.
- Notificação de pagamento.
- Alertas de segurança.
- Histórico de notificações.

**Eventos consumidos:**
- TransferCompleted
- TransferFailed
- PaymentCompleted
- AccountBlocked

---

## 4. Regras de negócio

As regras abaixo são obrigatórias para a implementação.

### 4.1 Regras de clientes

- Um cliente deve possuir identificador único.
- O CPF deve ser único.
- Clientes bloqueados não podem realizar operações financeiras.
- Dados cadastrais devem possuir rastreabilidade.
- Um cliente pode possuir múltiplas contas.

### 4.2 Regras de contas

- Uma conta deve pertencer a um cliente.
- Uma conta deve possuir identificador único.
- Contas bloqueadas não podem movimentar recursos.
- Uma conta deve possuir situação operacional válida.
- Uma conta não pode ser utilizada antes de sua ativação.

### 4.3 Regras de transferências

- A conta de origem deve existir.
- A conta de destino deve existir.
- A conta de origem deve estar ativa.
- A conta de destino deve estar ativa.
- O valor da transferência deve ser positivo.
- Não permitir transferência para a mesma conta.
- Não permitir transferência sem saldo disponível.
- Não permitir transferência duplicada.
- Toda transferência deve possuir identificador único.
- Toda transferência deve possuir rastreabilidade.
- Toda operação deve possuir uma chave de idempotência.

### 4.4 Regras financeiras

- O saldo não pode ficar negativo, salvo se houver uma funcionalidade explícita de limite de crédito.
- Débito e crédito devem ser registrados atomicamente.
- Toda movimentação deve possuir referência à operação de origem.
- Lançamentos efetivados não podem ser excluídos ou alterados.
- Correções financeiras devem ocorrer através de lançamentos compensatórios.
- Operações concorrentes devem preservar a consistência do saldo.
- Não utilizar `float` ou `double` para valores monetários.
- Utilizar `BigDecimal` no Java e `NUMERIC` no PostgreSQL.

### 4.5 Regras de idempotência

Toda operação financeira deve possuir uma chave de idempotência.

Exemplo:

```http
POST /api/transfers
Idempotency-Key: 8a2c4f90-1234
```

Se a mesma solicitação for recebida novamente com a mesma chave:

- Não executar novamente a transferência.
- Retornar o resultado da operação original.
- Não gerar novos lançamentos financeiros.

A chave deve possuir escopo definido, vínculo com o cliente e validação do conteúdo da requisição.

### 4.6 Regras de segurança

- Autenticação centralizada através do Keycloak.
- Autorização baseada em roles e permissões.
- Utilização de OAuth2 e JWT.
- Um cliente não pode consultar contas de terceiros sem autorização.
- Comunicação entre serviços deve ser autenticada.
- Dados sensíveis não devem aparecer nos logs.
- Operações financeiras devem possuir auditoria.

---

## 5. Fluxo de transferência

### 5.1 Diagrama de sequência

```mermaid
sequenceDiagram
    actor Client as Cliente
    participant Gateway as API Gateway
    participant Transfer as Transfer Service
    participant Account as Account Service
    participant Fraud as Fraud Service
    participant Ledger as Ledger Service
    participant Kafka as Apache Kafka
    participant Notification as Notification Service

    Client->>Gateway: Solicita transferência
    Gateway->>Transfer: POST /transfers

    Transfer->>Account: Validar contas
    Account-->>Transfer: Contas válidas

    Transfer->>Fraud: Solicitar análise
    Fraud-->>Transfer: Operação aprovada

    Transfer->>Ledger: Efetivar transferência

    Ledger->>Ledger: Validar saldo e concorrência
    Ledger->>Ledger: Registrar débito e crédito
    Ledger->>Ledger: Registrar Outbox

    Ledger-->>Transfer: Transferência efetivada

    Ledger->>Kafka: Publicar TransferCompleted

    Kafka-->>Notification: Consumir evento
    Notification->>Notification: Enviar notificações

    Transfer-->>Client: Transferência concluída
```

### 5.2 Fluxo de estados

```mermaid
stateDiagram-v2
    [*] --> PENDING

    PENDING --> PROCESSING

    PROCESSING --> REJECTED: Regra de negócio
    PROCESSING --> FAILED: Falha definitiva
    PROCESSING --> COMPLETED: Ledger confirmado

    COMPLETED --> [*]
    REJECTED --> [*]
    FAILED --> [*]
```

A transição para `COMPLETED` somente pode ocorrer depois da confirmação da efetivação financeira no Ledger.

O estado `CANCELLED` poderá ser utilizado para operações canceladas antes da efetivação. Após a efetivação, uma operação não deve ser simplesmente cancelada: deverá passar por um fluxo de estorno.

## Diagrama de sequência — Payment Service

```mermaid
sequenceDiagram
    actor Client as Cliente
    participant Gateway as API Gateway
    participant Payment as Payment Service
    participant Account as Account Service
    participant Fraud as Fraud Service
    participant Ledger as Ledger Service
    participant Kafka as Apache Kafka
    participant Notification as Notification Service

    Client->>Gateway: Solicita pagamento
    Gateway->>Payment: POST /payments

    Payment->>Payment: Validar requisição
    Payment->>Payment: Verificar idempotência

    Payment->>Account: Validar conta e titularidade
    Account-->>Payment: Conta válida

    Payment->>Fraud: Solicitar análise antifraude
    Fraud-->>Payment: Operação aprovada

    Payment->>Payment: Registrar pagamento como PENDING

    Payment->>Ledger: Solicitar liquidação financeira

    Ledger->>Ledger: Validar saldo e concorrência
    Ledger->>Ledger: Registrar débito e crédito
    Ledger->>Ledger: Registrar Outbox

    Ledger-->>Payment: Liquidação confirmada

    Payment->>Payment: Atualizar status para COMPLETED
    Payment->>Payment: Registrar Outbox

    Payment-->>Client: Pagamento confirmado

    Payment->>Kafka: Publicar PaymentCompleted

    Kafka-->>Notification: Consumir evento
    Notification->>Notification: Enviar notificações
```

## 6. Comunicação entre microsserviços

### 6.1 Comunicação síncrona

Utilizar REST quando a resposta for necessária para continuar o processamento.

Exemplos:

- Transfer Service consultando Account Service.
- Transfer Service consultando Customer Service.
- Transfer Service solicitando uma decisão antifraude.

### 6.2 Comunicação assíncrona

Utilizar Kafka para eventos de negócio.

Exemplos:

| Evento | Produtor | Consumidor |
|---|---|---|
| CustomerCreated | Customer | Account |
| AccountCreated | Account | Notification |
| TransferRequested | Transfer | Fraud |
| FraudApproved | Fraud | Transfer |
| FraudRejected | Fraud | Transfer |
| TransferCompleted | Ledger | Transfer / Notification |
| PaymentCompleted | Payment | Notification |

### 6.3 Convenção de eventos

Todo evento deve possuir:

- eventId
- eventType
- eventVersion
- occurredAt
- correlationId
- causationId
- aggregateId
- payload

Exemplo:

```json
{
  "eventId": "uuid",
  "eventType": "TransferCompleted",
  "eventVersion": 1,
  "occurredAt": "2026-11-29T15:00:00Z",
  "correlationId": "uuid",
  "aggregateId": "transfer-123",
  "payload": {
    "transferId": "transfer-123",
    "sourceAccount": "10001",
    "destinationAccount": "10002",
    "amount": 500.00,
    "currency": "BRL"
  }
}
```

---

## 7. Padrões arquiteturais obrigatórios

| Padrão | Aplicação |
|---|---|
| Domain-Driven Design | Organização dos domínios |
| Hexagonal Architecture | Isolamento da lógica de negócio |
| Saga Pattern | Coordenação dos processos distribuídos |
| Transactional Outbox | Publicação confiável de eventos |
| CQRS | Separação de leitura e escrita quando necessário |
| Event-Driven Architecture | Comunicação por eventos |
| Idempotent Consumer | Prevenção de processamento duplicado |
| Circuit Breaker | Proteção contra indisponibilidade |
| Retry | Reprocessamento controlado |
| Dead Letter Queue | Tratamento de eventos não processados |

### Regras de implementação

1. Cada serviço deve possuir seu próprio domínio.
2. Não compartilhar entidades JPA entre microsserviços.
3. Não criar bibliotecas compartilhadas contendo regras de negócio.
4. Compartilhar apenas contratos e componentes técnicos quando houver justificativa.
5. Utilizar DTOs para comunicação externa.
6. Não expor entidades de domínio diretamente nos controllers.
7. Utilizar migrations com Flyway.
8. Implementar logs estruturados.
9. Utilizar correlationId para rastreabilidade.
10. Implementar testes automatizados.

### Saga Pattern

O Transfer Service utilizará o modelo Saga Orchestration para coordenar o processo.

O Ledger será responsável pela atomicidade do débito e crédito.

Caso uma etapa distribuída falhe antes da efetivação, o processo poderá ser rejeitado ou encerrado.

Caso seja necessário reverter uma operação já efetivada, deverá ocorrer uma transação compensatória, com lançamentos financeiros inversos.

---

## 8. Estrutura dos projetos

```text
payment-platform/
│
├── api-gateway/
│
├── customer-service/
│
├── account-service/
│
├── transfer-service/
│
├── ledger-service/
│
├── payment-service/
│
├── fraud-service/
│
├── notification-service/
│
├── frontend/
│
├── infrastructure/
│   ├── docker/
│   ├── kafka/
│   ├── keycloak/
│   ├── monitoring/
│   └── kubernetes/
│
├── documentation/
│   ├── architecture/
│   ├── diagrams/
│   ├── business-rules/
│   ├── api-contracts/
│   └── adr/
│
└── README.md
```

### Estrutura interna dos microsserviços

Adotar arquitetura hexagonal:

```text
transfer-service/
│
└── src/main/java/com/platform/transfer/
    │
    ├── domain/
    │   ├── entity/
    │   ├── valueobject/
    │   ├── service/
    │   └── repository/
    │
    ├── application/
    │   ├── usecase/
    │   ├── command/
    │   ├── query/
    │   └── port/
    │
    ├── infrastructure/
    │   ├── persistence/
    │   ├── messaging/
    │   ├── client/
    │   └── configuration/
    │
    └── interfaces/
        ├── rest/
        └── dto/
```

---

## 9. Stack tecnológica

| Categoria | Tecnologia |
|---|---|
| Linguagem | Java 25 |
| Framework | Spring Boot 4 |
| Spring Cloud | Gateway |
| Segurança | Keycloak |
| Protocolo | OAuth2 / JWT |
| Banco de dados | PostgreSQL |
| Mensageria | Apache Kafka |
| Cache | Redis |
| Migration | Flyway |
| Resiliência | Resilience4j |
| Containerização | Docker |
| Orquestração | Kubernetes |
| Métricas | Prometheus |
| Dashboards | Grafana |
| Logs | Loki |
| Tracing | Tempo |
| Instrumentação | OpenTelemetry |
| Testes | JUnit 5 / Mockito |
| Testes de integração | Testcontainers |
| Frontend | Angular |

---

## 10. Estratégia de testes

### Testes unitários

- Regras de negócio.
- Validações de transferência.
- Cálculo de saldo.
- Regras antifraude.
- Transições de estados.

### Testes de integração

- Persistência PostgreSQL.
- Comunicação REST.
- Publicação e consumo Kafka.
- Integração com Keycloak.
- Transactional Outbox.

### Testes de arquitetura

- Isolamento entre domínios.
- Ausência de dependências indevidas.
- Independência das regras de negócio.
- Respeito às camadas arquiteturais.

### Testes de concorrência

Cenário obrigatório:

Uma conta possui R$ 1.000,00.

Duas transferências simultâneas tentam movimentar R$ 800,00.

Resultado esperado:

- Uma transferência aprovada.
- Uma transferência rejeitada.
- Saldo final de R$ 200,00.
- Nenhum lançamento duplicado.
- Nenhuma inconsistência contábil.

---

## 11. Observabilidade

Toda requisição deverá possuir rastreabilidade entre os microsserviços.

Implementar:

- Logs estruturados.
- Métricas de negócio.
- Métricas de infraestrutura.
- Distributed Tracing.
- Correlation ID.
- Monitoramento de eventos Kafka.
- Monitoramento de falhas e latência.

### Diagrama de observabilidade

```mermaid
flowchart TB
    SERVICES[Microsserviços]

    OTEL[OpenTelemetry Collector]

    PROM[Prometheus]
    LOKI[Loki]
    TEMPO[Tempo]

    GRAFANA[Grafana]

    SERVICES --> OTEL

    OTEL --> PROM
    OTEL --> LOKI
    OTEL --> TEMPO

    PROM --> GRAFANA
    LOKI --> GRAFANA
    TEMPO --> GRAFANA
```

---

## 12. Roadmap de desenvolvimento

### Fase 1 — Fundação

- [x] Criar estrutura dos projetos.
- [x] Implementar Customer Service.
- [x] Implementar Account Service.
- [ ] Implementar Transfer Service.
- [x] Configurar PostgreSQL.
- [x] Configurar API Gateway.
- [ ] Implementar comunicação REST.
- [ ] BFF payment-bff-core

### Fase 2 — Segurança

- [ ] Configurar Keycloak.
- [ ] Implementar OAuth2.
- [ ] Implementar JWT.
- [ ] Configurar autorização.
- [ ] Implementar controle de acesso às contas.

### Fase 3 — Núcleo financeiro

- [ ] Implementar Ledger Service.
- [ ] Implementar partidas dobradas.
- [ ] Implementar controle de saldo.
- [ ] Implementar idempotência.
- [ ] Implementar controle de concorrência.
- [ ] Criar testes financeiros.

### Fase 4 — Arquitetura distribuída

- [ ] Implementar Kafka.
- [ ] Criar contratos de eventos.
- [ ] Implementar Transactional Outbox.
- [ ] Implementar Saga.
- [ ] Implementar Retry.
- [ ] Implementar Dead Letter Queue.
- [ ] Implementar Fraud Service.

### Fase 5 — Expansão

- [ ] Implementar Payment Service.
- [ ] Implementar Notification Service.
- [ ] Criar frontend Angular.
- [ ] Implementar consultas e histórico.

### Fase 6 — Produção simulada

- [ ] Criar Dockerfiles.
- [ ] Configurar Docker Compose.
- [ ] Implementar OpenTelemetry.
- [ ] Configurar Grafana.
- [ ] Configurar Prometheus.
- [ ] Configurar Loki e Tempo.
- [ ] Criar pipelines CI/CD.
- [ ] Realizar testes de carga.
- [ ] Implementar Kubernetes.

---

## 13. Decisões arquiteturais

As decisões relevantes deverão ser documentadas utilizando ADR (Architecture Decision Records).

Exemplos de decisões:

| ADR | Decisão |
|---|---|
| ADR-001 | Adoção de arquitetura de microsserviços |
| ADR-002 | DDD e arquitetura hexagonal |
| ADR-003 | PostgreSQL por microsserviço |
| ADR-004 | Apache Kafka para eventos |
| ADR-005 | Saga Orchestration |
| ADR-006 | Transactional Outbox |
| ADR-007 | Keycloak para IAM |
| ADR-008 | Ledger com partidas dobradas |
| ADR-009 | OpenTelemetry para observabilidade |

---

## 14. Critérios de qualidade

O projeto deverá atender aos seguintes princípios:

- Alta coesão e baixo acoplamento.
- Separação clara de responsabilidades.
- Consistência financeira.
- Segurança por padrão.
- Resiliência a falhas.
- Observabilidade.
- Testabilidade.
- Evolução independente dos serviços.
- Documentação técnica atualizada.

## 15. Objetivo final

Construir uma plataforma de pagamentos e transferências que demonstre conhecimentos práticos de:

- Arquitetura de Software.
- Domain-Driven Design.
- System Design.
- Sistemas Distribuídos.
- Event-Driven Architecture.
- Apache Kafka.
- Spring Boot.
- Segurança e IAM.
- Engenharia de Dados.
- Observabilidade.
- DevOps e Cloud Native.

O projeto será desenvolvido incrementalmente, priorizando primeiro a integridade financeira e as regras de negócio, evoluindo posteriormente para uma arquitetura distribuída resiliente e escalável.

---

**Payment Platform — Distributed Financial Systems Engineering**

Projeto educacional para estudo de arquitetura de software e engenharia de sistemas distribuídos.