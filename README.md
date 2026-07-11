# Pokedex API — DOSW

API REST para gestionar un catalogo de Pokemon, equipos de entrenadores, favoritos y
estadisticas de uso. Construida con **arquitectura por capas** (controller, core,
persistence, config, security), pensada para que la logica de negocio (core) sea
independiente del framework de persistencia y del transporte HTTP.

> 📄 **Documento de requerimientos completo:** [enlace al documento de requerimientos](#) <!-- reemplazar con el link real (Google Docs / Notion / PDF) -->
> 🎨 **Prototipo / Figma del frontend:** [enlace a Figma](#) <!-- reemplazar con el link real -->

## Tabla de contenidos

1. [Descripción del proyecto](#descripción-del-proyecto)
2. [Stack tecnológico](#stack-tecnológico)
3. [Arquitectura por capas](#arquitectura-por-capas)
4. [Cómo levantar el proyecto](#cómo-levantar-el-proyecto)
5. [Diagramas](#diagramas)
6. [Seguridad](#seguridad)
7. [Pruebas y cobertura](#pruebas-y-cobertura)
8. [CI/CD](#cicd)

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

> Los diagramas se documentan en `/docs/diagrams` (Lucidchart/draw.io) y se enlazan aquí
> con su explicación técnica. **No se incluyen diagramas de secuencia** (excluidos del alcance).

- **Diagrama de componentes específico** — flujo completo de `GET /api/v1/pokemon/{id}` a través de
  `PokemonController → PokemonApi → PokemonService → PokemonPersistencePort → PokemonPersistenceAdapter
  → PokemonJpaRepository → PostgreSQL`.
- **Diagrama de clases** — foco en `core/model` (`Pokemon`, `PokemonStats`, `User`, `Team`) y sus
  relaciones con los servicios.
- **Diagrama entidad-relación (PostgreSQL)** — `app_user`, `pokemon`, `region`, `type`, `pokemon_type`,
  `pokemon_stats`, `team`, `team_pokemon`, `favorite` (ver `V1__init_schema.sql`).
- **Diagrama de documentos (MongoDB)** — colecciones `pokemon_views` y `team_stats`.

*(Pendiente: insertar imágenes/enlaces de cada diagrama una vez creados en la herramienta elegida)*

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

## CI/CD

El pipeline (`.github/workflows/ci.yml`) en cada push/PR a `main`/`develop`:

1. Levanta PostgreSQL y MongoDB como servicios de CI.
2. Compila el proyecto.
3. Corre las pruebas y genera el reporte de JaCoCo.
4. Empaqueta el `.jar` y lo publica como artifact.

El `Dockerfile` (multi-stage) permite construir una imagen lista para desplegar en
cualquier proveedor (Render, Railway, EC2, etc.) — el job de `deploy` está comentado
en el workflow como punto de partida.
