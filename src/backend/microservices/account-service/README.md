# Account Service

Serviço REST para abertura, consulta e gestão do ciclo de vida de contas. A API atual é a **v1**, com prefixo `/api/v1`.

## Requisitos

- Java 25, conforme a configuração Maven do projeto.
- PostgreSQL acessível pelo serviço.

## Configuração e execução local

Configure as variáveis de ambiente obrigatórias para o banco:

```powershell
$env:DATASOURCE_URL = "jdbc:postgresql://localhost:5432/payment"
$env:DATASOURCE_USERNAME = "<usuario>"
$env:DATASOURCE_PASSWORD = "<senha>"
.\mvnw.cmd spring-boot:run
```

O serviço inicia na porta `8201` por padrão. Para alterar a porta, configure `SERVER_PORT`.

```powershell
.\mvnw.cmd test
```

## Documentação da API

- Contrato OpenAPI: [`docs/openapi.yaml`](docs/openapi.yaml)
- Swagger UI: `http://localhost:8201/swagger-ui.html`
- OpenAPI JSON gerado pelo serviço: `http://localhost:8201/v3/api-docs`

## Endpoints

| Método | Caminho | Descrição | Respostas principais |
|---|---|---|---|
| `POST` | `/api/v1/accounts` | Abre uma conta pendente de ativação | `201`, `400`, `409` |
| `GET` | `/api/v1/accounts/{accountId}` | Consulta uma conta pelo UUID | `200`, `400`, `404` |
| `GET` | `/api/v1/accounts/lookup?accountNumber={accountNumber}&branchCode={branchCode}` | Consulta por número e agência | `200`, `404` |
| `GET` | `/api/v1/accounts/customer/{customerId}` | Lista as contas de um cliente | `200`, `400` |
| `POST` | `/api/v1/accounts/{accountId}/activate` | Ativa uma conta | `200`, `400`, `404`, `409` |
| `POST` | `/api/v1/accounts/{accountId}/block` | Bloqueia uma conta ativa | `200`, `400`, `404`, `409` |
| `POST` | `/api/v1/accounts/{accountId}/unblock` | Desbloqueia uma conta bloqueada | `200`, `400`, `404`, `409` |
| `POST` | `/api/v1/accounts/{accountId}/close` | Encerra uma conta bloqueada | `200`, `400`, `404`, `409` |

As operações de mudança de estado não recebem corpo. Transições inválidas retornam `409 Conflict`. Uma consulta por cliente sem contas retorna `200` com uma lista vazia.

## Exemplo: abrir uma conta

```http
POST /api/v1/accounts
Content-Type: application/json
```

```json
{
  "accountNumber": "10681-2",
  "branchCode": "1234",
  "customerId": "e9e733c8-7a8b-41f0-80a2-c8ae8fb89e35",
  "accountType": "CHECKING"
}
```

`accountNumber` deve seguir o formato de cinco dígitos, hífen e um dígito. `branchCode` deve conter quatro dígitos. Os tipos de conta aceitos são `CHECKING`, `SAVINGS` e `PAYMENT`.

## Resposta de erro

Erros da API usam o formato:

```json
{
  "timestamp": "2026-12-06T17:00:00Z",
  "status": 404,
  "error": "Not Found",
  "message": "Account not found",
  "validationErrors": {}
}
```

Em erros de validação, `validationErrors` pode conter mensagens associadas aos campos inválidos.

## Bruno

Importe a pasta [`bruno`](bruno) como coleção no Bruno e selecione o ambiente `local`. O ambiente aponta para `http://localhost:8201` e define `apiVersion: v1`. Ajuste `customerId` e as variáveis de conta para os dados disponíveis no seu ambiente.
