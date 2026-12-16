# Gestão de Eventos

Aplicação full stack para cadastrar, consultar, editar e excluir eventos. A exclusão é lógica: a linha permanece no banco com `deleted = true`.

Este repositório é uma solução de desafio técnico. Não é um sistema oficial da Petrobras.

## Stack

| Camada | Tecnologia |
| --- | --- |
| API | Java 21, Spring Boot 4.2, Spring Data JPA, Bean Validation |
| Banco | PostgreSQL 16, migrations Flyway |
| Contrato | OpenAPI 3 via springdoc, erros em Problem Details (RFC 7807) |
| Interface | Angular 22 em módulos Core, Shared e Feature, Angular Material, formulários reativos |
| Entrega | Docker multi-stage, Compose, rede própria |

## Arquitetura

```text
browser
  -> Nginx (estáticos + proxy /api)
    -> EventController
      -> EventService
        -> Event (regras de texto, agenda e remoção)
        -> EventRepository
          -> PostgreSQL
```

A API não devolve a entidade JPA. Entrada e saída passam por DTOs. A entidade guarda as invariantes (texto obrigatório, descrição em branco vira nulo, remoção idempotente). O serviço orquestra transação, paginação e conflito de versão. O repositório é Spring Data JPA.

Pacotes do backend:

```text
br.com.desafio.gestaoeventos
  config          CORS, auditoria JPA, OpenAPI
  event.api       controller, DTOs e mapper
  event.application
  event.domain
  event.infrastructure
  shared.web      tratamento global de erros
```

Módulos do frontend:

```text
core      HttpClient, interceptors, serviço da API, paginação em português
shared    Angular Material, diálogo de confirmação, estado vazio, data
features/events   lista, formulário e detalhe
```

Rotas: `/events`, `/events/new`, `/events/:id/edit` e `/events/:id`.

## Modelo

A tabela `events` guarda título (até 100), descrição (até 1000, opcional), data e hora, local (até 200), `deleted`, `deleted_at`, `created_at`, `updated_at` e `version`.

Datas sem fuso são horário civil de `America/Sao_Paulo`. O relógio da aplicação é fixado nesse fuso para a validação `@FutureOrPresent` não depender do fuso da máquina.

A atualização envia a `version` lida antes. Se outra operação já gravou o evento, a API responde `409` e a interface pede para recarregar. O `@Version` do Hibernate continua protegendo a corrida entre duas transações que leram a mesma versão.

`DELETE /api/events/{id}` marca a linha e não executa `DELETE` SQL. Evento removido responde `404` na consulta, igual a um id inexistente.

## Clonar e executar com Docker

Este é o caminho recomendado para avaliar o projeto. Requer Git e Docker Desktop com o mecanismo de containers Linux e Docker Compose v2 em execução. Java, Maven, Node.js e PostgreSQL não precisam ser instalados no computador: as imagens Docker fornecem esses serviços e ferramentas.

No PowerShell do Windows:

```powershell
git clone https://github.com/wellemlyra/desafio-petrobras-gestao-eventos-wellemlyra-2026.git
cd desafio-petrobras-gestao-eventos-wellemlyra-2026
Copy-Item .env.example .env
docker compose up --build -d
docker compose ps
```

No macOS ou Linux, use os mesmos comandos, trocando a cópia do arquivo por:

```bash
cp .env.example .env
```

Espere os serviços `db`, `backend` e `frontend` aparecerem como `healthy` ou `running` em `docker compose ps`. Na primeira execução, o Docker baixa imagens e compila os projetos; isso pode levar alguns minutos. Abra então:

| Serviço | Endereço |
| --- | --- |
| Interface | http://localhost |
| API | http://localhost:8080/api/events |
| Swagger | http://localhost:8080/swagger-ui.html |
| PostgreSQL | localhost:5432, banco `gestao_eventos`, usuário e senha `eventos` |

O Nginx do frontend também encaminha `/api` e o Swagger, então a documentação fica em http://localhost/swagger-ui.html.

Se uma dessas portas já estiver ocupada, altere no `.env` apenas a porta do host: `FRONTEND_PORT`, `BACKEND_PORT` ou `POSTGRES_PORT`. Por exemplo, `FRONTEND_PORT=8081` publica a interface em `http://localhost:8081`; a porta interna de cada container permanece a mesma e o Compose libera automaticamente a origem da interface para o backend.

Para acompanhar a inicialização ou diagnosticar falhas:

```bash
docker compose logs -f
```

Para parar os containers mantendo os dados do banco:

```bash
docker compose down
```

## Subir sem Docker

Este modo requer Java 21, Node.js 22 e npm. Também é necessário um PostgreSQL com o banco `gestao_eventos` e usuário `eventos`; os padrões estão em `backend/src/main/resources/application.yml`.

No PowerShell, em um terminal para o backend:

```powershell
Set-Location backend
.\mvnw.cmd test
.\mvnw.cmd spring-boot:run
```

Em outro terminal, na raiz do repositório:

```powershell
Set-Location frontend
npm ci
npm start
```

No macOS/Linux, use `./mvnw` no lugar de `mvnw.cmd`.

```bash
cd backend
./mvnw test
./mvnw spring-boot:run
```

Em outro terminal:

```bash
cd frontend
npm ci
npm start
```

A interface de desenvolvimento abre em http://localhost:4200 e o proxy envia `/api` para a porta 8080.

O build de produção usa `npm run build`, que executa `ng build --configuration=production`. Esse é o comando atual no lugar de `ng build --prod`.

## API

| Método | Caminho | Resultado |
| --- | --- | --- |
| GET | `/api/events?page=0&size=10` | Página de eventos ativos, ordenados pela data |
| GET | `/api/events/{id}` | Detalhe |
| POST | `/api/events` | Cria e devolve `201` com `Location` |
| PUT | `/api/events/{id}` | Substitui os dados. Exige `version` |
| DELETE | `/api/events/{id}` | Remoção lógica. Responde `204` |

`page` começa em 0. `size` vai de 1 a 100 e o padrão é 10.

Exemplo de criação:

```bash
curl -X POST http://localhost:8080/api/events \
  -H "Content-Type: application/json" \
  -d "{\"title\":\"Oficina de arquitetura\",\"description\":\"Revisão do desenho\",\"eventDateTime\":\"2026-12-20T14:30:00\",\"location\":\"Auditório 2\"}"
```

Erros de validação voltam como `application/problem+json`, com a lista `errors` no formato `{ "field", "message" }`.

## Testes

Backend, com H2 em memória e a mesma migration Flyway:

```bash
cd backend
./mvnw test
```

No PowerShell do Windows, use `cd backend; .\mvnw.cmd test`.

Há testes da entidade, do serviço (criação, consulta ausente, remoção lógica e página) e um teste de integração que percorre criar, alterar, conflito de versão, listar e excluir sem apagar a linha.

Frontend:

```bash
cd frontend
npm ci
npm test
```

O build de produção pode ser verificado com `npm run build`.

## Decisões

- Controller, serviço e repositório permanecem explícitos. Não há interface de serviço com uma única implementação.
- A listagem não usa o `Page` do Spring no JSON. O contrato é `content`, `page`, `size`, `totalElements` e `totalPages`.
- O teste de integração usa H2, como pedido. O SQL da migration foi escrito para valer também no PostgreSQL.
- A paginação da tela é do servidor, com `MatPaginator`, e a página fica na query string.
- O Angular 22 sobe sem Zone.js. O estado que a tela lê fica em signals, então a view atualiza quando a API responde.
- Formulário reativo, com as mesmas regras da API e as mensagens de campo devolvidas pelo backend.
- A interface fala com a API por URL relativa `/api`. Em desenvolvimento o proxy do Angular faz o encaminhamento. No Compose, o Nginx faz.

## Fluxo Git

O desafio permite Pull Requests imaginários. Para registrar esse fluxo, o repositório mantém uma branch por etapa e documenta os PRs simulados; os commits correspondentes já estão integrados à `main`:

| Branch | Entrega simulada | Commit |
| --- | --- | --- |
| `chore/infra-docker` | Estrutura, banco e Docker Compose | `831e91f` |
| `feat/api-eventos` | API Spring Boot, persistência e testes | `539f0e3` |
| `feat/frontend-eventos` | Interface Angular e rotas | `d951efb` |
| `fix/cors-origem` | Libera a origem da interface na porta configurada | `217cc70` |

As mensagens seguem Conventional Commits (`chore`, `feat`).

## Envio para code review

Repositório preparado para publicação pública no GitHub: `wellemlyra/desafio-petrobras-gestao-eventos-wellemlyra-2026`.

Antes do envio, confirme que o repositório contém o código-fonte e a documentação, sem `.env`, dependências instaladas ou artefatos gerados. Para executar localmente, copie `.env.example` para `.env` e siga os passos de Docker acima.
