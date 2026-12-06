# Customer Service

Microsservico responsavel pelo cadastro, consulta e atualizacao dos clientes da plataforma de pagamentos.

## Visao geral

O Customer Service expõe uma API REST para:

- criar clientes;
- consultar os dados cadastrados por UUID;
- atualizar nome, email, documento, tipo de cliente e endereco;
- validar documentos CPF ou CNPJ;
- impedir duplicidade de email e documento.

A aplicacao usa Spring Boot, PostgreSQL e Java 25. A arquitetura separa dominio, casos de uso e adaptadores de entrada e saida.

## Tecnologias

| Tecnologia | Uso |
|---|---|
| Java 25 | Linguagem principal |
| Spring Boot 4.2 | Framework da aplicacao |
| Spring Web MVC | API REST |
| Spring Data JPA / Hibernate | Persistencia |
| PostgreSQL | Banco de dados da aplicacao |
| H2 | Banco usado nos testes |
| Bean Validation | Validacao dos dados de entrada |
| SpringDoc OpenAPI | Documentacao Swagger |
| Spring Actuator | Health, info e metricas |
| Micrometer OTLP / OpenTelemetry | Metricas e rastreamento |
| JaCoCo | Cobertura de testes |
| JUnit 5 / Mockito | Testes unitarios |
| Maven Wrapper | Build e execucao |

## Arquitetura

O projeto segue uma arquitetura hexagonal com separacao por responsabilidade:

```text
REST / Swagger
      |
      v
Controller / CustomerApi
      |
      v
Casos de uso e portas de entrada
      |
      v
Entidades e value objects do dominio
      |
      v
Repositorio de dominio
      |
      v
Adaptador JPA / PostgreSQL
```

### Fluxo de uma requisicao

1. `CustomerController` recebe o HTTP.
2. `CustomerDTO` passa pela validacao de Bean Validation.
3. A porta de entrada encaminha para o caso de uso correspondente.
4. O caso de uso transforma o DTO em value objects e entidades.
5. `CustomerRepositoryAdapter` persiste ou consulta no PostgreSQL.
6. `CustomerExceptionHandler` converte erros em respostas HTTP padronizadas.

## Estrutura

```text
src/main/java/com/payment/platform/customer/
|-- application/
|   |-- dto/                    Contratos de entrada e saida
|   |-- port/in/                Portas dos casos de uso
|   `-- usecase/                Regras de orquestracao
|-- domain/
|   |-- entity/                 Entidade Customer
|   |-- exception/              Erros de negocio
|   |-- repository/             Porta de persistencia
|   |-- types/                  Tipo PF ou PJ
|   |-- validators/             Validadores CPF e CNPJ
|   `-- valueobject/            Name, Email, Document e Address
`-- infrastructure/
    |-- adapter/in/rest/        Controller, API e tratamento de erros
    `-- adapter/out/persistence/ Implementacao JPA

src/test/java/                  Testes JUnit e Mockito
src/main/resources/application.yaml
```

## Modelo de dominio

### Customer

A entidade `Customer` possui:

- UUID gerado no momento da criacao;
- nome completo;
- email;
- documento com tipo PF ou PJ;
- endereco;
- identificacao persistida na tabela `customers`.

### Value objects

- `CustomerName`: nome e sobrenome.
- `Email`: email normalizado e validado pelo dominio.
- `CustomerDoc`: documento limpo e validado conforme CPF ou CNPJ.
- `CustomerAddress`: rua, numero, complemento, bairro, cidade, estado e CEP.

### Tipos de cliente

| Valor | Tipo | Documento esperado |
|---|---|---|
| `PF` | Pessoa fisica | CPF |
| `PJ` | Pessoa juridica | CNPJ |

## API REST

Base URL padrao:

```text
http://localhost:8101/api/v1/customers
```

| Metodo | Endpoint | Descricao | Resposta |
|---|---|---|---|
| `POST` | `/api/v1/customers` | Cria um cliente | `201` com UUID no corpo |
| `GET` | `/api/v1/customers/{customerId}` | Consulta um cliente | `200` com `CustomerDTO` |
| `PUT` | `/api/v1/customers/{customerId}` | Atualiza um cliente | `204` sem corpo |

### Criar cliente

```http
POST /api/v1/customers
Content-Type: application/json
```

```json
{
  "firstName": "Ana",
  "lastName": "Silva",
  "email": "ana@example.com",
  "document": "52998224725",
  "customerType": "PF",
  "street": "Rua Um",
  "number": "100",
  "complement": "Apto 1",
  "neighborhood": "Centro",
  "city": "Recife",
  "state": "PE",
  "zipCode": "50000-001"
}
```

Resposta `201 Created`:

```json
"6382caf7-ef5e-46f2-a2df-771a5c51f6a0"
```

O header `Location` recebe a URL do novo recurso:

```text
Location: /api/v1/customers/6382caf7-ef5e-46f2-a2df-771a5c51f6a0
```

### Consultar cliente

```http
GET /api/v1/customers/6382caf7-ef5e-46f2-a2df-771a5c51f6a0
```

### Atualizar cliente

A atualizacao exige o UUID na URL e um DTO completo no corpo da requisicao.

```http
PUT /api/v1/customers/6382caf7-ef5e-46f2-a2df-771a5c51f6a0
Content-Type: application/json
```

O PUT atualiza nome, email, documento, tipo de cliente e endereco.

## Regras e validacoes

- todos os campos marcados como obrigatorios devem ser preenchidos;
- CPF e CNPJ sao validados pelos respectivos validadores;
- `customerType` aceita apenas `PF` ou `PJ`;
- o documento deve corresponder ao tipo informado;
- email e documento possuem indices unicos no banco;
- o cliente informado em consultas ou atualizacoes deve existir;
- erros de constraint sao identificados por email ou documento;
- o documento de entrada pode conter pontuacao; o valor armazenado fica normalizado.

## Respostas de erro

Todas as respostas de erro usam:

```json
{
  "status": 400,
  "message": "Validation failed",
  "errors": {
    "firstName": "must not be blank"
  }
}
```

| Status | Situacao |
|---|---|
| `400 Bad Request` | DTO invalido, documento ou tipo de cliente invalido |
| `404 Not Found` | UUID do cliente nao encontrado |
| `409 Conflict` | Email ou documento ja existente |

## Configuracao

As variaveis usadas pelo `application.yaml` sao:

| Variavel | Obrigatoria | Valor local de exemplo |
|---|---|---|
| `DATASOURCE_URL` | Sim | `jdbc:postgresql://localhost:5432/customerdb` |
| `DATASOURCE_USERNAME` | Sim | `postgres` |
| `DATASOURCE_PASSWORD` | Sim | `postgres` |
| `SERVER_PORT` | Sim | `8101` |
| `OTEL_EXPORTER_OTLP_METRICS_ENDPOINT` | Nao | `http://localhost:4318/v1/metrics` |
| `OTEL_EXPORTER_OTLP_TRACES_ENDPOINT` | Nao | `http://localhost:4318/v1/traces` |
| `OTEL_TRACES_SAMPLING_PROBABILITY` | Nao | `0.1` |

Um exemplo local esta em `env-local`.

## Executar localmente

### Requisitos

- Java 25;
- PostgreSQL;
- banco `customerdb`;
- Docker opcional.

### PostgreSQL

Com PostgreSQL em execucao, crie o banco e configure as variaveis:

```powershell
$env:DATASOURCE_URL="jdbc:postgresql://localhost:5432/customerdb"
$env:DATASOURCE_USERNAME="postgres"
$env:DATASOURCE_PASSWORD="postgres"
$env:SERVER_PORT="8101"
```

### Maven Wrapper

Windows:

```powershell
.\mvnw.cmd spring-boot:run
```

Linux/macOS:

```bash
./mvnw spring-boot:run
```

A aplicacao sera iniciada em `http://localhost:8101`.

### Docker

Na raiz deste microsservico:

```bash
docker build -t customer-service .
docker run --rm -p 8101:8101 \
  -e DATASOURCE_URL=jdbc:postgresql://host.docker.internal:5432/customerdb \
  -e DATASOURCE_USERNAME=postgres \
  -e DATASOURCE_PASSWORD=postgres \
  -e SERVER_PORT=8101 \
  customer-service
```

No Windows PowerShell, use aspas nas variaveis de ambiente que tenham caracteres especiais.

## Documentacao da API

Com a aplicacao em execucao:

- Swagger UI: `http://localhost:8101/swagger-ui.html`
- OpenAPI JSON: `http://localhost:8101/v3/api-docs`
- Especificacao OpenAPI versionada: [`docs/openapi.yaml`](docs/openapi.yaml)

As rotas de clientes pertencem a versao `v1` e usam o prefixo `/api/v1/customers`.
O Swagger UI e o OpenAPI JSON sao gerados a partir de `CustomerApi` e dos
metadados da aplicacao; a especificacao exportada e mantida em `docs/openapi.yaml`.

## Testes

Executar todos os testes e gerar o relatorio de cobertura:

```powershell
.\mvnw.cmd verify
```

Ou apenas os testes:

```powershell
.\mvnw.cmd test
```

Cobertura JaCoCo:

```text
target/site/jacoco/index.html
```

O build aplica um minimo de 70% de cobertura de linhas. Atualmente o projeto pode ser compilado e verificado com:

```text
mvn verify
```

## Observabilidade

Os endpoints disponiveis no Spring Actuator sao:

- `GET /actuator/health`
- `GET /actuator/info`
- `GET /actuator/metrics`

Metricas sao exportadas via OTLP a cada 30 segundos. Traces usam OTLP com probabilidade de amostragem padrao de `0.1`.

Consulte `OBSERVABILITY.md` para detalhes de configuracao do OpenTelemetry.

## Bruno

A pasta `bruno` contem uma colecao pronta para testes manuais.

1. Abra a pasta no Bruno.
2. Selecione o ambiente `local`.
3. Confirme `baseUrl=http://localhost:8080` ou ajuste para a porta configurada.
4. Execute `Create Customer`.
5. Copie o UUID retornado para `customerId`.
6. Execute consulta ou atualizacao.

Detalhes em `bruno/README.md`.
