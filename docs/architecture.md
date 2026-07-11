# Documento de arquitectura — Pokédex API

Este documento complementa el [README](../README.md) y el [documento de requerimientos](requirements.md).
Explica **por qué** el proyecto está organizado como está, qué problema resuelve cada capa y cómo
leer cada uno de los diagramas incluidos en el README.

---

## 1. Estilo arquitectónico

El proyecto sigue **arquitectura por capas con puertos y adaptadores** (una variante ligera de
arquitectura hexagonal), no una arquitectura por capas "tradicional" donde el controller conoce
directamente a JPA. La diferencia es importante y es la decisión de diseño central del proyecto:

- **`core`** contiene la lógica de negocio y **no importa nada de Spring Data ni de JPA**. Define
  *puertos* (`core/port/*Port.java`), que son interfaces que describen qué necesita el negocio de
  la persistencia, sin decir cómo se implementa.
- **`persistence`** implementa esos puertos con *adapters* (`PokemonPersistenceAdapter`,
  `StatsPersistenceAdapter`, etc.), que sí conocen JPA, Spring Data MongoDB y los repositorios.
- **`controller`** depende de las interfaces de `core/service`, nunca de `persistence` directamente.

Esto se traduce en una regla de dependencias que el proyecto respeta en todo el código:

```
controller → core.service (interfaces) → core.port (interfaces)
                                                ↑
                                    persistence.adapter (implementación)
```

**Por qué importa:** si mañana se cambia PostgreSQL por otra base relacional, o Mongo por otro
almacén de estadísticas, solo se tocan los adapters. Los servicios de negocio (`PokemonServiceImpl`,
`TeamServiceImpl`, etc.) no se enteran del cambio. Esto también es lo que hace testeable el core
con mocks simples de los puertos, sin levantar una base de datos real (ver sección 4).

## 2. Por qué dos bases de datos

- **PostgreSQL** guarda todo lo que tiene integridad referencial fuerte y consultas relacionales:
  usuarios, Pokémon, equipos, favoritos, tipos y regiones. Son entidades con relaciones 1–N y N–N
  claras (`TEAM_POKEMON`, `POKEMON_TYPE`), que encajan naturalmente en un modelo relacional y se
  benefician de constraints e índices únicos (`national_number`, `email`, `username`).
- **MongoDB** guarda estadísticas de uso (`pokemon_views`, `team_stats`). Son documentos que se
  escriben con alta frecuencia (cada `GET /pokemon/{id}` dispara una escritura), no tienen
  relaciones entre sí, y su forma puede evolucionar sin necesitar una migración de esquema. Por
  eso el modelo de documentos del README aclara explícitamente que **no hay relaciones formales**
  entre `pokemon_views` y `team_stats`: son colecciones independientes, cada una alimentada por su
  propio evento de dominio (`StatsPersistenceAdapter`).

Esta separación es un caso real de **polyglot persistence**: se usa la base de datos que mejor se
ajusta a la forma y al patrón de acceso de cada tipo de dato, en lugar de forzar todo a un único
motor.

## 3. Explicación de los diagramas del README

### 3.1 Diagrama de componentes (`GET /v1/pokemon/{id}`)

Muestra el recorrido **real** de una petición autenticada opcionalmente, capa por capa:

1. `JwtAuthFilter` intercepta la petición antes de llegar al controller. Si hay un header
   `Authorization: Bearer <token>` válido, puebla el `SecurityContext`; si no, deja pasar la
   petición como anónima (el endpoint es público en lectura).
2. `PokemonController` implementa el contrato `PokemonApi` (de ahí la flecha punteada
   "implementa" en el diagrama) — separar la interfaz Swagger/OpenAPI del controller concreto
   permite documentar el contrato sin ensuciar la clase con anotaciones de OpenAPI.
3. El controller llama a `PokemonServiceImpl` (core), que a su vez:
   - resuelve el Pokémon a través de `PokemonPersistencePort` (implementado por
     `PokemonPersistenceAdapter` → `PokemonJpaRepository` → PostgreSQL), y
   - dispara un incremento de vistas a través de `StatsService` → `StatsPersistenceAdapter` →
     MongoDB, de forma independiente a la consulta principal.
4. `PokemonDtoMapper` convierte el modelo de dominio (`core.model.Pokemon`) al DTO de respuesta,
   para que el modelo de negocio nunca se serialice directamente al cliente.

Este diagrama es el que mejor ilustra por qué existen 5 capas: cada flecha cruza una frontera de
responsabilidad distinta (seguridad → transporte → negocio → persistencia → base de datos).

### 3.2 Diagrama de clases (`core/model`)

Es un corte del **core**, no del proyecto completo — deliberadamente no incluye entidades JPA ni
documentos de Mongo, porque esas son representaciones de persistencia, no el modelo de dominio.
Las cardinalidades documentadas reflejan reglas de negocio, no solo la base de datos:

- `Team "1" --> "1..6" Pokemon`: un equipo válido tiene entre 1 y 6 Pokémon (regla validada por
  `TeamValidator`, cubierta al 100 % por pruebas — ver sección 4).
- `Pokemon "1" --> "0..1" PokemonStats`: las estadísticas de combate son opcionales porque no todos
  los Pokémon del catálogo necesitan tenerlas cargadas al momento de creación.
- `User "1" --> "1" Role`: el rol es obligatorio y determina qué puede hacer el usuario (GUEST /
  TRAINER / ADMIN), enforced con `@PreAuthorize` en los controllers.

### 3.3 Diagrama entidad-relación (PostgreSQL)

Es el mapeo físico del diagrama de clases anterior. Vale la pena notar dos decisiones:

- `POKEMON_TYPE` es una tabla de unión explícita porque un Pokémon puede tener más de un tipo
  (relación N–N real, no un simple enum).
- `POKEMON_STATS` está separada de `POKEMON` (relación 1–0..1) en lugar de ser columnas de la
  misma tabla, siguiendo el mismo criterio de opcionalidad del diagrama de clases.

### 3.4 Diagrama de documentos (MongoDB)

Como se explica en la sección 2, `pokemon_views` y `team_stats` son colecciones independientes.
El diagrama usa notación de entidad-relación solo por legibilidad (Mermaid no tiene un tipo de
diagrama nativo "de documentos"), pero **no** implica que existan relaciones o joins entre ellas:
en Mongo no hay integridad referencial entre colecciones, y el proyecto no la simula.

## 4. Decisiones de seguridad relevantes

- **Stateless con JWT**: no hay sesión de servidor; cada petición se autentica por token. Esto
  simplifica escalar horizontalmente el servicio (no hace falta sticky sessions ni almacenamiento
  de sesión compartido).
- **Autorización declarativa** con `@PreAuthorize` en los controllers en lugar de lógica de roles
  dispersa en los servicios — mantiene la regla de "quién puede hacer qué" visible en un solo
  lugar por endpoint.
- **Endpoints públicos explícitos** (`SecurityConfig`): `/v1/auth/**`, lectura de `/v1/pokemon/**`,
  Swagger y el health check. Todo lo demás requiere token válido por defecto (fail-closed en vez
  de fail-open), que es la postura correcta para una API donde el catálogo es público pero las
  operaciones de escritura y los datos de usuario no lo son.
- El login social con Google (OAuth2) está implementado (`OAuth2SuccessHandler`) pero su
  activación en `SecurityConfig` está comentada hasta configurar credenciales reales de Google —
  esto se refleja también en la cobertura de pruebas (sección 5).

## 5. Relación con el documento de requerimientos

Cada componente de este documento traza a requerimientos funcionales concretos en
[`requirements.md`](requirements.md): por ejemplo, el límite de 6 Pokémon por equipo del diagrama
de clases corresponde al FR de creación de equipos, y los endpoints de `StatsApi`
(`/most-viewed`, `/most-picked`) corresponden al FR de estadísticas. Este documento describe el
*cómo* técnico; `requirements.md` describe el *qué* funcional.
