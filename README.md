# WOWSM Backend

API do **World of Warcraft Server Manager** (WOWSM) para administrar servidores AzerothCore (WoW WotLK 3.3.5a) sem edição manual de arquivos `.conf` e SQL.

- Kotlin + Spring Boot 3 (Java 17)
- Gradle (Kotlin DSL)
- MySQL (AzerothCore `acore_auth` / `acore_world`)
- JWT para autenticação
- JaCoCo (cobertura) + SonarQube Cloud

## Funcionalidades

- Autenticação do painel (JWT)
- Leitura/edição dos arquivos `worldserver.conf` e `authserver.conf` com backup automático (`.bak`) e escrita atômica
- Catálogo curado de configurações + presets de rates (Blizzlike, Casual, Fast, Fun)
- Editor raw de `.conf`
- Gestão de contas: criar, senha (SRP6 compatível com AC), GM level, ban/unban
- Editor de NPCs (`creature_template`) com whitelist de campos
- Regras/termos do servidor (exibidas no login)
- Status de containers Docker (opcional)

## Rodando localmente

Pré-requisitos: JDK 17, acesso ao MySQL do AzerothCore.

```bash
./gradlew bootRun
```

Ou com Docker:

```bash
docker build -t wowsm-backend .
docker run --rm -p 8080:8080 \
  -v /caminho/azerothcore/env/dist/etc:/acore/env/dist/etc \
  -e ACORE_WORLDSERVER_CONF=/acore/env/dist/etc/worldserver.conf \
  -e ACORE_AUTHSERVER_CONF=/acore/env/dist/etc/authserver.conf \
  -e ACORE_AUTH_DB_URL='jdbc:mysql://host:3306/acore_auth?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC' \
  -e ACORE_AUTH_DB_USER=acore -e ACORE_AUTH_DB_PASSWORD=acore \
  -e WOWSM_ADMIN_USER=admin -e WOWSM_ADMIN_PASSWORD=troque-esta-senha \
  -e JWT_SECRET='troque-por-um-segredo-de-32-chars-ou-mais' \
  wowsm-backend
```

API em `http://localhost:8080/api`, Swagger em `/swagger-ui.html`, health em `/actuator/health/liveness`.

## Variáveis de ambiente

| Variável | Default | Descrição |
|---|---|---|
| `SERVER_PORT` | 8080 | Porta HTTP |
| `WOWSM_ADMIN_USER` / `WOWSM_ADMIN_PASSWORD` | admin/admin | Credenciais do painel (troque!) |
| `JWT_SECRET` | (dev) | Segredo HMAC (32+ chars) |
| `JWT_EXPIRATION_SECONDS` | 86400 | Validade do token |
| `ACORE_WORLDSERVER_CONF` | `/acore/env/dist/etc/worldserver.conf` | Caminho do worldserver.conf |
| `ACORE_AUTHSERVER_CONF` | `/acore/env/dist/etc/authserver.conf` | Caminho do authserver.conf |
| `ACORE_AUTH_DB_URL` | MySQL localhost/acore_auth | JDBC da base auth |
| `ACORE_AUTH_DB_USER` / `ACORE_AUTH_DB_PASSWORD` | acore/acore | Credenciais da base auth |
| `ACORE_WORLD_DB_URL` | MySQL localhost/acore_world | JDBC da base world |
| `ACORE_WORLD_DB_USER` / `ACORE_WORLD_DB_PASSWORD` | acore/acore | Credenciais da base world |
| `WOWSM_DATA_PATH` | /app/data | Persistência local (regras) |
| `DOCKER_MANAGEMENT_ENABLED` | false | Habilita status Docker |
| `DOCKER_CONTAINER_NAMES` | ac-worldserver,ac-authserver,ac-database | Containers monitorados |

## Testes e cobertura

```bash
./gradlew test jacocoTestReport                          # testes + relatório
./gradlew jacocoTestCoverageVerification                 # gate de cobertura
```

Gate: **95% linhas** e **90% branches** (mínimo). Relatório em `build/reports/jacoco/test/html`.

## Qualidade (SonarQube Cloud)

```bash
SONAR_TOKEN=xxx ./gradlew sonarqube
```

Regras: zero bugs, zero code smells, zero vulnerabilidades (quality gate obrigatório no PR).

## Contribuição

Veja [CONTRIBUTING.md](CONTRIBUTING.md). Fluxo: `main` → branch de feature → PR para `develop` → esteira completa + Sonar → merge.

## Frontend

Este repositório cobre apenas o backend. O frontend vive em `wowsm-frontend`.
