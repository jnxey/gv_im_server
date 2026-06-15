# IM Server (Java Spring)

Multi-module Spring Boot 3 migration of the NestJS IM server (`gv_chat_server`).

## Build

Requires **JDK 17+** and **Maven 3.9+** (or use Maven from CI).

```bash
cd gv_im_server
mvn install -DskipTests
```

## Run

```bash
cd im-app
# Set DB/Redis/JWT env vars (see ../gv_chat_server/.env.example)
mvn spring-boot:run
```

- REST API: `http://localhost:3000/api/*`
- Swagger: `http://localhost:3000/api-docs`
- WebSocket: `ws://localhost:3000/ws/im?token={jwt}`

## Docker

```bash
cd gv_im_server
docker compose up --build
```

MySQL init SQL is mounted from `../gv_chat_server/sql/mysql/init.sql`.

## Modules

| Module | Role |
|--------|------|
| im-common | DTOs, enums, constants |
| im-domain | JPA entities, services |
| im-infrastructure | Security, Redis, push, Flyway |
| im-api | REST controllers |
| im-websocket | WebSocket gateway |
| im-app | Boot entry + application.yml |

## Acceptance tests

Node golden-path baseline (run from `gv_chat_server`):

```bash
npm run test:e2e
```

Use the same 12 scenarios against the Java server for parity checks.
