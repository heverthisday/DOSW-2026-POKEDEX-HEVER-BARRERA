# Pokedex API — DOSW

API REST para gestionar un catalogo de Pokemon, equipos de entrenadores, favoritos y
estadisticas de uso. Construida con **arquitectura por capas** (controller, core,
persistence, config, security), pensada para que la logica de negocio (core) sea
independiente del framework de persistencia y del transporte HTTP.

>  **Documento de requerimientos completo:** [requirements.md](docs/requirements.md)
>
>  **Documento de arquitectura (explicación detallada de cada diagrama y decisiones de diseño):** [architecture.md](docs/architecture.md)
>
>  **Análisis de pruebas, cobertura, estático y dinámico:** [testing-and-analysis.md](docs/testing-and-analysis.md)
>  **Prototipo / Figma del frontend:** [enlace a Figma](#) <!-- reemplazar con el link real -->

## Tabla de contenidos

1. [Descripción del proyecto](#descripción-del-proyecto)
2. [Stack tecnológico](#stack-tecnológico)
3. [Arquitectura por capas](#arquitectura-por-capas)
4. [Cómo levantar el proyecto](#cómo-levantar-el-proyecto)
5. [Diagramas](#diagramas)
6. [Seguridad](#seguridad)
7. [Pruebas y cobertura](#pruebas-y-cobertura)
8. [Análisis estático y dinámico](#análisis-estático-y-dinámico)
9. [CI/CD](#cicd)

## Descripción del proyecto

La Pokedex API expone:

- **Catálogo Pokémon**: consulta pública (paginada, filtrable) y CRUD restringido a `ADMIN`.
- **Autenticación**: registro/login con JWT, y login social con Google (OAuth2).
- **Equipos**: cada entrenador puede crear equipos de hasta 6 Pokémon.
- **Favoritos**: guardar Pokémon de interés.
- **Estadísticas**: número de vistas y elecciones por Pokémon (persistidas en MongoDB).

### Roles

| Rol | Permisos |
|---|---|
| `GUEST` | Ver listado y detalle de Pokémon (sin token) |
| `TRAINER` | Todo lo de GUEST + favoritos, equipos, perfil propio |
| `ADMIN` | Todo lo de TRAINER + CRUD Pokémon + administración de usuarios |

## Stack tecnológico

- Java 21 (Virtual Threads, Records, Pattern Matching)
- Spring Boot 3.3.x (Web, Security, Data JPA, Data MongoDB, OAuth2 Client)
- PostgreSQL (datos relacionales) + Flyway (migraciones)
- MongoDB (estadísticas y logs de consultas)
- JJWT (JSON Web Tokens)
- MapStruct (mapeo DTO ↔ Core ↔ Entity)
- Lombok
- Springdoc OpenAPI (Swagger UI)
- JUnit 5 + Mockito + JaCoCo (cobertura mínima 70%)
- Docker / Docker Compose
- GitHub Actions (CI)

## Arquitectura por capas

```
controller  →  core (solo interfaces de servicio)  →  persistence (a través de adapters)
                         ↑
              config y security (transversales)
```

Regla de dependencias: **nunca** `controller → persistence` directo, ni `core → entity JPA`.
El Core define **puertos** (interfaces); persistence los implementa con **adapters**
(Inversión de Dependencias).

```
src/main/java/com/pokedex/
├── controller/   → API HTTP: api/, impl/, dto/{request,response}/, mapper/, handler/, swagger/
├── core/         → Lógica de negocio: service/{interfaces,impl}/, model/, exception/, port/
├── persistence/  → Acceso a datos: entity/{relational,document}/, repository/, mapper/, adapter/
├── config/       → Configuración transversal (CORS, OpenAPI, Virtual Threads)
└── security/     → JWT, OAuth2, SecurityConfig
```

## Cómo levantar el proyecto

```bash
# 1. Levantar las bases de datos
docker compose up -d

# 2. Configurar variables de entorno (o usar los defaults de desarrollo)
export JWT_SECRET=$(openssl rand -base64 32)

# 3. Ejecutar
./mvnw spring-boot:run
```

- Swagger UI: `http://localhost:8080/api/swagger-ui.html`
- Health check: `http://localhost:8080/api/actuator/health`

## Diagramas

> **No se incluyen diagramas de secuencia** (excluidos del alcance). Los diagramas están
> escritos en Mermaid y se renderizan automáticamente en GitHub.

### Diagrama de componentes específico

Flujo completo de una petición `GET /api/v1/pokemon/{id}` a través de las 5 capas:

```mermaid
---
config:
  theme: dark
  flowchart:
    curve: linear
    nodeSpacing: 30
    rankSpacing: 60
---
flowchart LR
    Client["Client Web/Mobile"]

    subgraph SEC["Seguridad"]
        JWT["JwtAuthFilter"]
    end

    subgraph CTRL["Capa Controller"]
        Ctrl["PokemonController"]
        Api["PokemonApi"]
        DtoMap["PokemonDtoMapper"]
    end

    subgraph CORE["Capa Core"]
        Svc["PokemonServiceImpl"]
        Stats["StatsService"]
    end

    subgraph PERS["Capa Persistence"]
        Port["PokemonPersistencePort"]
        Adapter["PokemonPersistenceAdapter"]
        Repo["PokemonJpaRepository"]
        StatsAdapter["StatsPersistenceAdapter"]
    end

    subgraph DB["Bases de datos"]
        PG[("PostgreSQL")]
        Mongo[("MongoDB")]
    end

    Client --> JWT --> Ctrl
    Ctrl -.implementa.-> Api
    Ctrl --> Svc
    Svc --> Stats
    Svc --> Port
    Svc --> DtoMap
    DtoMap --> Ctrl
    Port -.implementado por.-> Adapter
    Adapter --> Repo
    Stats --> StatsAdapter
    Repo --> PG
    StatsAdapter --> Mongo
    Ctrl --> Client

    classDef security fill:#4a3219,stroke:#b8874a,color:#ffffff
    classDef controller fill:#1b2d4f,stroke:#5a8bf0,color:#ffffff
    classDef core fill:#1a3f1f,stroke:#5fe080,color:#ffffff
    classDef persistence fill:#4f1f1f,stroke:#de7a7a,color:#ffffff
    classDef db fill:#0f1a0f,stroke:#5fe080,color:#ffffff
    classDef ext fill:#101010,stroke:#ffffff,color:#ffffff

    class JWT security
    class Ctrl,Api,DtoMap controller
    class Svc,Stats core
    class Port,Adapter,Repo,StatsAdapter persistence
    class PG,Mongo db
    class Client ext
```

**Lectura del diagrama:** `JwtAuthFilter` intercepta la petición antes que el controller (si no
hay token válido, la deja pasar como anónima porque este endpoint es de lectura pública).
`PokemonController` implementa el contrato `PokemonApi` y delega en `PokemonServiceImpl`, que
resuelve el Pokémon vía `PokemonPersistencePort` (PostgreSQL) y, en paralelo, incrementa el
contador de vistas vía `StatsService` (MongoDB) — dos escrituras/lecturas independientes que no se
bloquean entre sí. Detalle capa por capa en [architecture.md §3.1](docs/architecture.md#31-diagrama-de-componentes-get-v1pokemonid).

### Diagrama de clases

Foco en `core/model` y sus relaciones (cardinalidades incluidas):

```mermaid
---
config:
  theme: dark
---
classDiagram
    class Pokemon {
        Long id
        Integer nationalNumber
        String name
        String description
        String imageUrl
        List~String~ types
        String region
        Long regionId
        Integer generation
        Boolean hasMega
        PokemonStats stats
    }

    class PokemonStats {
        Integer hp
        Integer attack
        Integer defense
        Integer specialAttack
        Integer specialDefense
        Integer speed
        +getTotal() Integer
    }

    class Team {
        Long id
        Long userId
        String name
        List~Pokemon~ pokemons
    }

    class User {
        Long id
        String email
        String username
        String passwordHash
        Role role
        boolean enabled
    }

    class Role {
        <<enumeration>>
        GUEST
        TRAINER
        ADMIN
    }

    class PokemonStatsSummary {
        Long pokemonId
        String pokemonName
        Long viewCount
        Long timesPicked
    }

    Pokemon "1" --> "0..1" PokemonStats : tiene
    Team "1" --> "1..6" Pokemon : contiene
    User "1" --> "0..*" Team : posee
    User "1" --> "1" Role : tiene
    Pokemon "1" --> "0..1" PokemonStatsSummary : resume estadisticas de

    class Pokemon:::core
    class PokemonStats:::core
    class Team:::core
    class User:::identity
    class Role:::identity
    class PokemonStatsSummary:::stats

    classDef core fill:#1a3f1f,stroke:#5fe080,color:#ffffff
    classDef identity fill:#1b2d4f,stroke:#5a8bf0,color:#ffffff
    classDef stats fill:#4a3219,stroke:#b8874a,color:#ffffff
```

**Lectura del diagrama:** es un corte solo del `core` — no incluye entidades JPA ni documentos de
Mongo a propósito, porque esas son representaciones de persistencia, no el modelo de dominio. Las
cardinalidades reflejan reglas de negocio: `Team "1" --> "1..6" Pokemon` es el límite de 6 Pokémon
por equipo (validado por `TeamValidator`), y `Pokemon "1" --> "0..1" PokemonStats` marca que las
estadísticas de combate son opcionales. Más contexto en [architecture.md §3.2](docs/architecture.md#32-diagrama-de-clases-coremodel).

### Diagrama entidad-relación (PostgreSQL)

```mermaid
---
config:
  theme: dark
---
erDiagram
    APP_USER ||--o{ TEAM : "crea"
    APP_USER ||--o{ FAVORITE : "marca"
    REGION ||--o{ POKEMON : "ubica"
    POKEMON ||--o{ POKEMON_TYPE : "tiene"
    TYPE ||--o{ POKEMON_TYPE : "clasifica"
    POKEMON ||--o| POKEMON_STATS : "tiene"
    POKEMON ||--o{ TEAM_POKEMON : "incluido en"
    TEAM ||--o{ TEAM_POKEMON : "contiene"
    POKEMON ||--o{ FAVORITE : "es favorito de"

    APP_USER {
        bigint id PK
        varchar email UK
        varchar username UK
        varchar password_hash
        varchar role
        boolean enabled
    }

    REGION {
        bigint id PK
        varchar name UK
    }

    TYPE {
        bigint id PK
        varchar name UK
    }

    POKEMON {
        bigint id PK
        int national_number UK
        varchar name
        varchar description
        varchar image_url
        int generation
        boolean has_mega
        bigint region_id FK
        timestamp created_at
    }

    POKEMON_TYPE {
        bigint pokemon_id FK
        bigint type_id FK
    }

    POKEMON_STATS {
        bigint id PK
        bigint pokemon_id FK
        int hp
        int attack
        int defense
        int special_attack
        int special_defense
        int speed
    }

    TEAM {
        bigint id PK
        bigint user_id FK
        varchar name
    }

    TEAM_POKEMON {
        bigint team_id FK
        bigint pokemon_id FK
    }

    FAVORITE {
        bigint user_id FK
        bigint pokemon_id FK
    }
```

**Lectura del diagrama:** `POKEMON_TYPE` es tabla de unión porque un Pokémon puede tener más de un
tipo (relación N–N real). `POKEMON_STATS` está separada de `POKEMON` (1–0..1) en vez de ser
columnas de la misma tabla, siguiendo la misma opcionalidad del diagrama de clases.

### Diagrama de documentos (MongoDB)

No tiene relaciones formales entre colecciones (a diferencia de SQL): `pokemon_views` se llena en
cada `GET /pokemon/{id}` y `team_stats` en cada creación de equipo, ambas independientes entre sí
desde `StatsPersistenceAdapter`.

```mermaid
---
config:
  theme: dark
---
erDiagram
    POKEMON_VIEWS {
        string id PK
        long pokemon_id
        string pokemon_name
        long view_count
        datetime last_viewed
    }

    TEAM_STATS {
        string id PK
        long pokemon_id
        string pokemon_name
        long times_picked
        array pickedByTeams
    }
```

**Lectura del diagrama:** se usa notación entidad-relación solo por legibilidad (Mermaid no tiene
un tipo nativo "de documentos"), pero **no** implica joins ni integridad referencial entre
`pokemon_views` y `team_stats`: son colecciones independientes, cada una alimentada por su propio
evento (`StatsPersistenceAdapter`). Por qué el proyecto usa dos bases de datos distintas se explica
en [architecture.md §2](docs/architecture.md#2-por-qué-dos-bases-de-datos).

## Seguridad

- Autenticación **stateless** vía JWT (`Authorization: Bearer <token>`).
- Login social con Google vía OAuth2; el callback genera un JWT propio del sistema.
- Autorización por rol con `@PreAuthorize` a nivel de método en los controllers.
- Endpoints públicos: `GET /v1/pokemon/**`, `/v1/auth/**`, `/swagger-ui/**`.
- El resto requiere token válido; las operaciones de escritura sobre `/v1/pokemon` requieren `ADMIN`.

## Pruebas y cobertura

```bash
./mvnw test
open target/site/jacoco/index.html
```

Meta de cobertura: **≥ 70%** (verificado automáticamente por el plugin de JaCoCo en `mvn test`,
excluyendo DTOs, entidades y clases de configuración).

**Última ejecución registrada:** 91 pruebas unitarias, 0 fallas, 0 errores, distribuidas en
`controller.impl`, `core.service`, `core.validator`, `persistence.adapter` y `security`.
Cobertura de líneas total: **86.3 %**, por encima del mínimo exigido. El análisis completo,
paquete por paquete, está en [testing-and-analysis.md](docs/testing-and-analysis.md).

## Análisis estático y dinámico

- **Dinámico:** la cobertura de JaCoCo funciona como análisis dinámico — mide qué código se
  ejecuta realmente al correr las pruebas. La brecha más relevante hoy está en `security`
  (39.3 % de cobertura de líneas): `JwtService` y `CurrentUserProvider` están cubiertos al 100 %,
  pero `JwtAuthFilter`, `UserDetailsServiceImpl` y `OAuth2SuccessHandler` no tienen pruebas
  propias (0 %). Detalle y pruebas recomendadas para cerrar la brecha en
  [testing-and-analysis.md §3](docs/testing-and-analysis.md#3-brechas-de-cobertura-identificadas-análisis-dinámico).
- **Estático:** el proyecto todavía no tiene un plugin de análisis estático (Checkstyle, PMD o
  SpotBugs) configurado en `pom.xml`. La revisión manual de convenciones, riesgos puntuales y la
  recomendación de incorporarlo al `pom.xml` (siguiendo el mismo patrón que el plugin de JaCoCo)
  está en [testing-and-analysis.md §4](docs/testing-and-analysis.md#4-análisis-estático).

## CI/CD

El pipeline (`.github/workflows/ci.yml`) en cada push/PR a `main`/`develop`:

1. Levanta PostgreSQL y MongoDB como servicios de CI.
2. Compila el proyecto.
3. Corre las pruebas y genera el reporte de JaCoCo.
4. Empaqueta el `.jar` y lo publica como artifact.

El `Dockerfile` (multi-stage) permite construir una imagen lista para desplegar en
cualquier proveedor (Render, Railway, EC2, etc.) — el job de `deploy` está comentado
en el workflow como punto de partida.
