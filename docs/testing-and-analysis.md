# Pruebas y análisis de calidad — Pokédex API

Este documento complementa la sección [Pruebas y cobertura](../README.md#pruebas-y-cobertura) del
README. Los números que siguen se tomaron de la ejecución más reciente disponible en el proyecto
(`target/surefire-reports` y `target/site/jacoco/jacoco.xml`), no son estimaciones.

## 1. Resumen de pruebas unitarias

**91 pruebas, 0 fallas, 0 errores, 0 omitidas**, distribuidas en 19 clases de test:

| Paquete | Clases de test | Enfoque |
|---|---|---|
| `controller.impl` | 6 (`PokemonControllerTest`, `TeamControllerTest`, `FavoriteControllerTest`, `AuthControllerTest`, `StatsControllerTest`, `GlobalExceptionHandlerTest`) | MockMvc / respuesta HTTP y mapeo de errores |
| `core.service` | 5 (`PokemonServiceImplTest`, `TeamServiceImplTest`, `FavoriteServiceImplTest`, `AuthServiceImplTest`, `StatsServiceImplTest`) | Lógica de negocio con puertos mockeados |
| `core.validator` | 1 (`TeamValidatorTest`) | Reglas de validación (ej. límite de 6 Pokémon por equipo) |
| `persistence.adapter` | 5 | Traducción de puertos a JPA/Mongo |
| `security` | 2 (`JwtServiceTest`, `CurrentUserProviderTest`) | Emisión/validación de JWT y resolución del usuario autenticado |

La arquitectura por puertos (ver [architecture.md](architecture.md)) es lo que permite que las
pruebas de `core.service` no necesiten Spring context ni base de datos: cada servicio se prueba
mockeando su `*PersistencePort`, lo que explica por qué esas 26 pruebas corren en menos de 1
segundo en total.

## 2. Cobertura por paquete (JaCoCo, cobertura de líneas)

| Paquete | Líneas cubiertas | Líneas totales | % |
|---|---:|---:|---:|
| `controller.impl` | 41 | 41 | **100 %** |
| `core.exception` | 7 | 7 | **100 %** |
| `core.validator` | 6 | 6 | **100 %** |
| `persistence.adapter` | 128 | 129 | **99.2 %** |
| `core.service.impl` | 75 | 81 | **92.6 %** |
| `core.model` | 4 | 5 | **80.0 %** |
| `controller.handler` | 12 | 17 | **70.6 %** |
| `security` | 22 | 56 | **39.3 %** |
| **Total del proyecto** | **295** | **342** | **86.3 %** |

El total (86.3 %) supera holgadamente el mínimo de 70 % que exige el `jacoco-maven-plugin` en el
build (`mvn test` falla si baja de ese umbral). El paquete `security` es el único que arrastra el
promedio hacia abajo; se detalla por qué en la siguiente sección.

## 3. Brechas de cobertura identificadas (análisis dinámico)

La cobertura de JaCoCo es en esencia un análisis dinámico: mide qué líneas se ejecutaron
realmente al correr las pruebas, no qué líneas *podrían* ejecutarse. Desglosando `security` por
clase:

| Clase | Cobertura de líneas | Motivo |
|---|---:|---|
| `JwtService` | 100 % | Cubierta por `JwtServiceTest` (generación, extracción y validación de expiración) |
| `CurrentUserProvider` | 100 % | Cubierta por `CurrentUserProviderTest` |
| `JwtAuthFilter` | **0 %** | No tiene clase de test propia — solo se ejerce indirectamente si algún test de controller lo atraviesa, lo cual no ocurre |
| `UserDetailsServiceImpl` | **0 %** | Sin test propio |
| `OAuth2SuccessHandler` | **0 %** | Sin test propio; consistente con que el login OAuth2 está deshabilitado en `SecurityConfig` hasta tener credenciales reales de Google |

**Recomendación priorizada:**

1. `JwtAuthFilterTest`: es el componente de seguridad más crítico sin cubrir — intercepta *toda*
   petición autenticada. Un test con `MockHttpServletRequest`/`MockFilterChain` cubriendo: token
   ausente, token inválido, token válido y token de un usuario que ya no existe, subiría la
   cobertura de `security` de 39.3 % a más del 90 % con relativamente poco esfuerzo.
2. `UserDetailsServiceImplTest`: cubrir el caso feliz y el caso de usuario no encontrado
   (`UsernameNotFoundException`).
3. `OAuth2SuccessHandlerTest` puede quedar en un backlog razonable mientras el login con Google
   siga desactivado en `SecurityConfig`, ya que hoy es código no alcanzable en producción.

`SecurityConfig` no aparece en el reporte porque el propio `pom.xml` lo excluye de JaCoCo junto
con el resto de clases `*Config.*`, `*Application.*`, DTOs, entidades y mappers — una exclusión
razonable porque son clases de cableado declarativo, no lógica de negocio.

## 4. Análisis estático

El proyecto **no tiene actualmente un plugin de análisis estático configurado** en `pom.xml` (no
hay Checkstyle, PMD ni SpotBugs). Lo que sigue es una revisión manual de convenciones y riesgos
sobre el código fuente, útil como punto de partida si se quiere incorporar una herramienta
automática más adelante.

**Puntos fuertes observados:**
- La regla de dependencias `controller → core → port ← adapter` se respeta de forma consistente
  en todo `src/main/java`; no se encontró ningún import de `persistence.entity` ni de
  `persistence.repository` dentro de `core`.
- Manejo de errores centralizado en `GlobalExceptionHandler`, con códigos de error explícitos
  (`ex.getErrorCode()`) en vez de mensajes crudos de excepción expuestos al cliente.
- Los puertos (`core/port/*.java`) son interfaces pequeñas y con responsabilidad única por
  agregado (`PokemonPersistencePort`, `TeamPersistencePort`, etc.), lo que facilita mockearlos en
  pruebas y evita interfaces "todo en uno".

**Riesgos / mejoras sugeridas:**
- En `GlobalExceptionHandler.handleBusiness`, la excepción se referencia con el nombre
  completamente calificado (`com.pokedex.core.exception.BusinessException`) en lugar de un
  `import` — funciona, pero es inconsistente con el resto de la clase y vale la pena limpiarlo.
- El `handleGeneric` (catch-all de `Exception.class`) es necesario como red de seguridad, pero
  conviene revisar periódicamente los logs en `WARN`/`ERROR` para detectar excepciones que en
  realidad deberían tener su propio `@ExceptionHandler` más específico.
- Se recomienda incorporar **PMD o Checkstyle** al `pom.xml` (con un `execution` en la fase
  `verify`, como ya se hace con JaCoCo) para automatizar parte de esta revisión en cada build de
  CI, en lugar de depender de revisión manual.

## 5. Resumen ejecutivo

| Métrica | Valor |
|---|---|
| Pruebas totales | 91 (0 fallas) |
| Cobertura de líneas del proyecto | 86.3 % |
| Umbral mínimo exigido por build | 70 % |
| Paquetes con 100 % de cobertura | `controller.impl`, `core.exception`, `core.validator` |
| Paquete con mayor brecha | `security` (39.3 %), por `JwtAuthFilter`, `UserDetailsServiceImpl` y `OAuth2SuccessHandler` sin test |
| Análisis estático automatizado | No configurado (recomendado: PMD o Checkstyle) |
