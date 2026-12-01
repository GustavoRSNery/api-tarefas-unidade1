# API de Tarefas — Métodos HTTP com Spring Boot

API RESTful para um aplicativo de gerenciamento de tarefas pessoais. Permite **criar, listar, atualizar e excluir** tarefas usando os métodos HTTP `GET`, `POST`, `PUT` e `DELETE`.

**Atividade Processual 1 (Unidade 1)** da disciplina **Serviços WEB e API Rest**: configuração e implementação de um projeto autoral com os métodos HTTP.

## Tecnologias

| Item | Versão / uso |
|---|---|
| Java | 21 |
| Spring Boot | 4.2 (`spring-boot-starter-webmvc`, `-validation`, `-data-jpa`) |
| Banco de dados | H2 em memória |
| Documentação | springdoc-openapi (Swagger UI) em `/docs` |
| Testes | JUnit 5 + MockMvc (21 testes: 20 de integração + 1 de contexto) |
| Build | Maven Wrapper (não precisa ter o Maven instalado) |

## Como executar

```bash
# Windows
.\mvnw.cmd spring-boot:run

# Linux / macOS
./mvnw spring-boot:run
```

A API sobe em `http://127.0.0.1:8080`.

- **Tela básica (HTML):** http://127.0.0.1:8080/ — lista, cria, edita e exclui tarefas chamando a própria API, e mostra o código HTTP e as mensagens de erro de cada operação.
- **Documentação interativa (Swagger UI):** http://127.0.0.1:8080/docs
- **Especificação OpenAPI (JSON):** http://127.0.0.1:8080/docs/openapi.json

Para rodar os testes automatizados:

```bash
.\mvnw.cmd test      # Windows (PowerShell)
./mvnw test          # Linux / macOS
```

## Recurso `Tarefa`

| Campo | Tipo | Regras |
|---|---|---|
| `id` | número | gerado pelo servidor; não pode ser enviado |
| `titulo` | texto | **obrigatório**, não pode ser vazio, até 100 caracteres |
| `descricao` | texto | opcional, até 500 caracteres |
| `status` | texto | `PENDENTE`, `EM_ANDAMENTO` ou `CONCLUIDA` |
| `dataCriacao` | data/hora (UTC) | gerada pelo servidor |
| `dataAtualizacao` | data/hora (UTC) | atualizada pelo servidor a cada `PUT` |

Exemplo de resposta:

```json
{
  "id": 1,
  "titulo": "Estudar métodos HTTP",
  "descricao": "Revisar a unidade 2",
  "status": "PENDENTE",
  "dataCriacao": "2026-11-30T22:00:00Z",
  "dataAtualizacao": "2026-11-30T22:00:00Z"
}
```

## Endpoints

Base: `/api/tarefas`

| Método | Rota | Descrição | Corpo | Respostas |
|---|---|---|---|---|
| `GET` | `/api/tarefas` | Lista todas as tarefas (ordenadas por id) | — | `200` (lista; `[]` se vazia) |
| `GET` | `/api/tarefas/{id}` | Busca uma tarefa | — | `200`, `400` id inválido, `404` |
| `POST` | `/api/tarefas` | Cria uma tarefa | `titulo`, `descricao?`, `status?` | `201` + header `Location`, `400`, `415` |
| `PUT` | `/api/tarefas/{id}` | Substitui uma tarefa existente | `titulo`, `descricao?`, `status` | `200`, `400`, `404`, `415` |
| `DELETE` | `/api/tarefas/{id}` | Exclui uma tarefa | — | `204` sem corpo, `400` id inválido, `404` |

### Parâmetros

- **`{id}`** (path): número inteiro da tarefa. Texto ou número grande demais retorna `400`; id inexistente retorna `404`.
- **POST**: `status` é opcional. Se não for enviado, a tarefa nasce `PENDENTE`.
- **PUT**: é uma **substituição total** (semântica REST): `titulo` e `status` são obrigatórios, e se `descricao` não for enviada, a descrição atual é apagada.
- Campos que não existem no recurso (por exemplo `id` ou `dataCriacao` no corpo) são **rejeitados com `400`**.

### Códigos de resposta

| Código | Quando acontece |
|---|---|
| `200 OK` | `GET` ou `PUT` com sucesso |
| `201 Created` | `POST` com sucesso; o header `Location` traz a URL da nova tarefa |
| `204 No Content` | `DELETE` com sucesso |
| `400 Bad Request` | validação falhou, JSON malformado, `status` inválido, campo não permitido ou id não numérico |
| `404 Not Found` | tarefa com o id informado não existe |
| `405 Method Not Allowed` | método HTTP não suportado na rota (ex.: `PATCH`) |
| `415 Unsupported Media Type` | corpo enviado sem `Content-Type: application/json` |
| `500 Internal Server Error` | erro inesperado (detalhes só no log do servidor) |

### Formato dos erros

Os erros seguem o padrão **Problem Details (RFC 9457)**, com mensagens em português (sem acentos) e sem expor detalhes internos:

```json
{
  "type": "about:blank",
  "title": "Dados invalidos",
  "status": 400,
  "detail": "Um ou mais campos sao invalidos.",
  "instance": "/api/tarefas",
  "campos": { "titulo": "e obrigatorio" }
}
```

## Exemplos com curl

```bash
# POST - criar
curl -i -X POST http://127.0.0.1:8080/api/tarefas \
  -H "Content-Type: application/json" \
  -d '{"titulo":"Estudar métodos HTTP","descricao":"Revisar a unidade 2"}'

# GET - listar todas
curl -i http://127.0.0.1:8080/api/tarefas

# GET - buscar uma
curl -i http://127.0.0.1:8080/api/tarefas/1

# PUT - atualizar
curl -i -X PUT http://127.0.0.1:8080/api/tarefas/1 \
  -H "Content-Type: application/json" \
  -d '{"titulo":"Estudar métodos HTTP","status":"CONCLUIDA"}'

# DELETE - excluir
curl -i -X DELETE http://127.0.0.1:8080/api/tarefas/1

# Falha: título vazio -> 400
curl -i -X POST http://127.0.0.1:8080/api/tarefas \
  -H "Content-Type: application/json" -d '{"titulo":""}'

# Falha: id inexistente -> 404
curl -i http://127.0.0.1:8080/api/tarefas/9999
```

## Testando com o Postman

1. Suba a API (`.\mvnw.cmd spring-boot:run` no PowerShell).
2. No Postman, clique em **Import** e selecione `postman/api-tarefas.postman_collection.json`.
3. Rode a coleção inteira (**Run collection**). Ela executa, em ordem, os casos de **sucesso** e de **falha** de cada método. O id da tarefa criada no `POST` é lido do header `Location` e reaproveitado nas requisições seguintes. Cada requisição tem asserções (`pm.test`) que conferem o código de resposta e o corpo.

A variável `baseUrl` da coleção vale `http://127.0.0.1:8080`.

## Onde cada requisito da atividade está

| Requisito do enunciado | Onde |
|---|---|
| 1. Projeto Spring Boot com as dependências de API RESTful | `pom.xml`, `src/main/resources/application.properties` |
| 2. `GET` — listar as tarefas | `TarefaController#listar` e `#buscar` |
| 2. `POST` — adicionar tarefa | `TarefaController#criar` |
| 2. `PUT` — atualizar tarefa | `TarefaController#atualizar` |
| 2. `DELETE` — excluir tarefa | `TarefaController#excluir` |
| 3. Teste da API (sucesso e falha) | `postman/api-tarefas.postman_collection.json` e `src/test/.../TarefaControllerTest.java` |
| 3. Tratamento dos casos de falha | `exception/ApiExceptionHandler.java` |
| 4. Documentação dos endpoints, parâmetros e códigos | este README e o Swagger UI em `/docs` |

## Estrutura do projeto

```
src/main/java/tasks
├── controller/   TarefaController         -> rotas HTTP
├── service/      TarefaService            -> regras de negócio
├── repository/   TarefaRepository         -> acesso ao banco (Spring Data JPA)
├── domain/       Tarefa, StatusTarefa     -> entidade e enum
├── dto/          *Request, TarefaResponse -> contratos de entrada e saída
├── exception/    ApiExceptionHandler      -> respostas de erro padronizadas
└── config/       OpenApiConfig, ClockConfig

src/main/resources/static
├── index.html    -> tela básica servida em /
├── app.js        -> chamadas fetch para /api/tarefas
└── style.css
```

## Limitações conhecidas (escopo de estudo)

- **Usuário único:** a API não tem autenticação; todas as tarefas pertencem a um único usuário implícito. Por isso ela só escuta em `127.0.0.1`, isto é, só aceita conexões da própria máquina.
- **Banco em memória:** os dados somem quando a aplicação reinicia.
- **Concorrência:** não há controle de versão no `PUT`; se duas atualizações chegarem ao mesmo tempo, a última vence.
- **Sem paginação:** `GET /api/tarefas` devolve todas as tarefas de uma vez.
- **Sem validação do header `Host`:** como não há autenticação, uma página maliciosa aberta no navegador poderia alcançar a API local via DNS rebinding. Para uso real, seria preciso autenticação ou um filtro que aceite só `Host: 127.0.0.1:8080` / `localhost:8080`.
