# Contexto para implementar tu endpoint de la API REST (Hito 3)

> Documento para darle a tu asistente de IA antes de empezar. Describe la base que ya está en `api-rest`,
> las convenciones que los tres seguimos y las trampas del dominio que ya encontramos.
> **Leelo entero antes de escribir código.**

## 1. Qué hay que entregar (por integrante)

Un `@RestController` propio en `com.grupo14.hito2.controllers.api` con:

- **1 `POST`** de alta: DTO de entrada validado, DTO de salida, `201 Created` (+ header `Location`), `400`/`404` cuando corresponde.
- **1 `GET`** de consulta que filtre por **al menos 3 parámetros** (`@RequestParam`), resuelto con una query en el Repository.
- Documentado con anotaciones de Swagger y probado desde Swagger UI (`http://localhost:8080/swagger-ui.html`).
- Su fila en la sección `ApiRest` del `README.md` con el link al PR.

| Recurso | POST | GET | Responsable |
|---|---|---|---|
| Pedidos | `POST /api/unidades/{unidadId}/pedidos` — lista de ítems `platoId` + `cantidad` | `GET /api/pedidos?unidadId&fechaDesde&fechaHasta&platoId` | a definir |
| Platos | `POST /api/unidades/{unidadId}/platos` — nombre, costo, precio | `GET /api/platos?unidadId&nombre&precioMin&precioMax&eliminado` | a definir |
| Empleados | `POST /api/unidades/{unidadId}/empleados` — datos del empleado + tipo | `GET /api/empleados?unidadId&tipoPersonal&texto&activo` | a definir |

## 2. Stack

Java 21 · Spring Boot 4.1.1 · Spring Data JPA (MySQL, `ddl-auto=create-drop` + `data.sql`) · Spring Security ·
Lombok · Bean Validation · springdoc-openapi 3.0.0. Se compila con `./mvnw compile` y se levanta con `./mvnw spring-boot:run`.

## 3. La base que ya existe — usala, no la dupliques ni la modifiques

| Pieza | Dónde | Qué te da |
|---|---|---|
| Cadena de seguridad de la API | `configuration/SecurityConfiguration.java` (`apiFilterChain`, `@Order(1)`) | `/api/**` y Swagger sin login, sin sesión y **sin CSRF**: los POST desde Swagger no dan 403 |
| Interceptor excluido | `configuration/WebConfiguration.java` | `CuentaActivaInterceptor` no redirige requests de la API |
| Config de OpenAPI | `configuration/OpenApiConfig.java` | Título de la API y constantes de tag: `TAG_PEDIDOS`, `TAG_PLATOS`, `TAG_EMPLEADOS` |
| Properties de springdoc | `application.properties` | Swagger solo escanea `controllers.api` y `/api/**` |
| Formato de error único | `dtos/api/ErrorApiDTO.java` (record: `status`, `mensaje`, `errores`, `timestamp`) | Todos los errores de la API salen con este JSON |
| Manejo de errores de la API | `configuration/ApiExceptionHandler.java` (`@RestControllerAdvice` limitado a `controllers.api`) | Convierte excepciones a `ErrorApiDTO` (ver tabla abajo) |
| Búsqueda de unidad por id | `UnidadVentaService.buscarPorId(long id)` | Devuelve la `UnidadVenta` o lanza `NoEncontradoException` (→ 404) |

**Mapeo de excepciones ya resuelto** — en tu código **no** pongas `try/catch` para devolver errores, lanzá la excepción y listo:

| Excepción | HTTP |
|---|---|
| `NoEncontradoException` | 404 |
| `ReglaDeNegocioException` | 400 |
| `MethodArgumentNotValidException` (falla `@Valid` en el body) | 400 con `errores` por campo |
| `HandlerMethodValidationException` (falla una validación en `@RequestParam`/`@PathVariable`) | 400 |
| `MethodArgumentTypeMismatchException` (ej. `fechaDesde=hola`) | 400 |
| `HttpMessageNotReadableException` (JSON mal formado) | 400 |
| `MissingServletRequestParameterException` | 400 |
| Cualquier otra | 500 sin detalles internos (queda en el log) |

**Archivos compartidos — no los toques en tu rama** (si necesitás un cambio, avisá al grupo y va en un PR aparte):
`SecurityConfiguration`, `WebConfiguration`, `OpenApiConfig`, `ApiExceptionHandler`, `ErrorApiDTO`, `application.properties`, `pom.xml`.

## 4. Convenciones (las tres implementaciones tienen que verse iguales)

**Capas:** `Controller → Service → Repository`. El controller solo recibe, valida (`@Valid`), llama al service y arma la respuesta. Nada de lógica de negocio ni acceso a repositorios desde el controller.

**Nombres:**
- Controller: `<Recurso>ApiController` → `PedidoApiController`, `PlatoApiController`, `EmpleadoApiController` (ya existe un `EmpleadoController` web, no lo pises).
- DTOs nuevos de la API en `com.grupo14.hito2.dtos.api`, como `record`:
  - Respuesta: `<Recurso>RespuestaDTO` con un método estático `desde(Entidad)` que la arma.
  - Entrada: reutilizá el `Crear<Recurso>DTO` del Hito 2 si ya tiene las validaciones que necesitás (`CrearPlatoDTO` y `CrearEmpleadoDTO` las tienen). Si no alcanza, creá `Crear<Recurso>ApiDTO` en `dtos.api`. **No agregues validaciones a un DTO del Hito 2 sin revisar que el formulario web que lo usa siga funcionando.**

**Nunca devuelvas entidades JPA en la respuesta.** Las relaciones bidireccionales (`Pedido ↔ DetallePedido`, `UnidadVenta ↔ Plato`) generan recursión infinita al serializar, y `Personal` tiene el campo `pass` (hash de la contraseña).

**POST:**
```java
@PostMapping("/api/unidades/{unidadId}/platos")
public ResponseEntity<PlatoRespuestaDTO> crear(@PathVariable long unidadId, @Valid @RequestBody CrearPlatoDTO dto) {
    PlatoRespuestaDTO creado = platoService.crearDesdeApi(unidadId, dto);   // el service busca la unidad y crea
    URI ubicacion = URI.create("/api/platos/" + creado.id());
    return ResponseEntity.created(ubicacion).body(creado);                  // 201 + Location
}
```

**GET con filtros:**
- Todos los filtros **opcionales** (`required = false`), salvo que tenga sentido exigir alguno.
- Fechas: `@RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fechaDesde` (formato `2026-12-08`).
- Validar rangos en el **service** (`fechaDesde > fechaHasta`, `precioMin > precioMax`) lanzando `ReglaDeNegocioException` → 400.
- Lista vacía → `200` con `[]`, **no** 404.
- La query va en el Repository con el patrón de parámetros opcionales que ya usa el proyecto en `EmpleadoRepository.filtrar`:
  ```java
  @Query("""
      SELECT p FROM Plato p
      WHERE (:unidadId IS NULL OR p.unidadVenta.id = :unidadId)
        AND (:nombre IS NULL OR LOWER(p.nombre) LIKE :nombre)
        AND (:precioMin IS NULL OR p.precioVenta >= :precioMin)
      """)
  ```
  (el `%texto%` en minúscula se arma en el service, como en `EmpleadoService.obtenerEmpleados`).

**Swagger:**
```java
@RestController
@RequiredArgsConstructor
@Tag(name = OpenApiConfig.TAG_PLATOS)                 // io.swagger.v3.oas.annotations.tags.Tag
public class PlatoApiController { ... }
```
En cada endpoint: `@Operation(summary = ..., description = ...)`, `@ApiResponse` para cada código posible (201/200, 400, 404) con `content = @Content(schema = @Schema(implementation = ErrorApiDTO.class))` en los de error, y `@Parameter(description = ..., example = ...)` en cada filtro para que en Swagger aparezcan valores de ejemplo listos para la defensa.

**Unidad:** en la API **no** uses `@UnidadDelResponsable` (sale del usuario logueado y la API no tiene login). La unidad llega por `{unidadId}` y se busca con `UnidadVentaService.buscarPorId`.

## 5. Lo que ya existe para reutilizar (Hito 2)

| Necesitás | Ya está |
|---|---|
| Crear pedido | `PedidoService.crearPedido(CrearPedidoDTO, UnidadVenta)` — valida caja cerrada, unidad habilitada, festival en curso, al menos un plato; guarda precio y costo unitario en cada detalle |
| Crear plato | `PlatoService.crearPlato(CrearPlatoDTO, UnidadVenta)` — valida precio ≥ costo y nombre único en la unidad |
| Crear empleado | `EmpleadoService.crearEmpleado(CrearEmpleadoDTO, UnidadVenta)` — valida DNI único, crea la cuenta con rol EMPLEADO y lo agrega al staff |
| Filtrar empleados | `EmpleadoRepository.filtrar(unidadId, texto, tipo)` — solo activos; podés tomarlo de modelo para agregar el filtro `activo` |
| Tipo de personal | `enums/TipoPersonal.desde(String)` → `"Cajero"` / `"Cocinero"` y su clase |

Modelo relevante:
- `Pedido`: `fechaPedido` (LocalDate), `festival`, `unidadVenta`, `detallesPedido` (Set de `DetallePedido`: `plato`, `cantidad`, `precioUnitario`, `costoUnitario`).
- `Plato`: `nombre`, `costoProduccion`, `precioVenta` (BigDecimal), `eliminado` (baja lógica), `unidadVenta`.
- `Personal` (abstracta, JOINED) → `Empleado` (abstracta) → `Cajero` (`turno`) / `Cocinero` (`especialidad`, `categoria`). La pertenencia a una unidad es `AsignacionStaff` (`unidadVenta`, `personal`, `eliminado`): **"activo" = `AsignacionStaff.eliminado = false`**.

## 6. Trampas conocidas

- **Pedidos solo en festival en curso.** `Pedido.nuevo` rechaza la unidad si su festival no está en curso hoy o si su responsable no activó la cuenta. En `data.sql` el único festival con fechas relativas a hoy es **"Festival Primavera 2026"**: usá una unidad suya (ej. `FTPRIMAV26`, "Food Truck La Primavera") para la demo del POST de pedidos. Las de 2024 y Otoño van a dar 400, y eso también sirve para mostrar el manejo de errores.
- **La base se recrea en cada arranque** (`create-drop` + `data.sql`): los IDs son siempre los mismos, pero todo lo que crees desde Swagger se pierde al reiniciar.
- **El alta de empleado manda un mail** con credenciales (después del commit). Si no hay credenciales de mail en `.env`, el alta no se deshace: el error queda en el log. No es un bug del endpoint.
- **Lazy loading:** armá el DTO de respuesta dentro del service (`@Transactional`) o asegurate de que la query haga `JOIN FETCH` de lo que vas a leer.
- `BigDecimal` para plata, nunca `double`.

## 7. Git

```bash
git fetch origin
git switch -c Api<Recurso><TuNombre> origin/api-rest      # ej: ApiPlatosJoaquinAdra
```
- Commits chicos, estilo del repo: `feat(api-platos): ...`, `docs(readme): ...`. Que compile después de cada commit.
- PR **hacia `api-rest`**, no hacia `main`. Después de crearlo, poné su link en tu fila de la sección `ApiRest` del README.

## 8. Terminado cuando

- [ ] `./mvnw compile` sin errores y la app levanta.
- [ ] En Swagger UI aparece tu tag con los 2 endpoints documentados (summary, parámetros con ejemplo, respuestas).
- [ ] POST válido → `201` con body y header `Location`.
- [ ] POST con un campo inválido → `400` con `errores` por campo.
- [ ] POST con `unidadId` inexistente → `404`.
- [ ] GET combinando los 3+ filtros devuelve lo esperado; un rango invertido → `400`; sin resultados → `200 []`.
- [ ] Ningún archivo compartido modificado.
- [ ] Fila del README completa con el link al PR.

---

## 9. Notas por recurso: Pedidos

### POST `/api/unidades/{unidadId}/pedidos`

- **No reutilices `CrearPedidoDTO` como entrada de la API.** No tiene validaciones y `PedidoService.crearPedido` **ignora en silencio** los ítems con `platoId` nulo o `cantidad <= 0`. Eso es a propósito para el formulario web, que manda filas vacías. **No lo cambies.** Creá en `dtos.api`:
  ```java
  public record ItemPedidoApiDTO(
          @NotNull(message = "El plato es obligatorio") Long platoId,
          @NotNull(message = "La cantidad es obligatoria") @Positive(message = "La cantidad debe ser mayor a 0") Integer cantidad) {}

  public record CrearPedidoApiDTO(
          @NotEmpty(message = "El pedido debe tener al menos un plato") List<@Valid ItemPedidoApiDTO> items) {}
  ```
  En el service, convertilo a `CrearPedidoDTO` y llamá a `crearPedido(dto, unidad)` para reutilizar la lógica del Hito 2. No la dupliques.
- **Las reglas de negocio ya están en el dominio** (`Pedido.nuevo` y `Pedido.agregarDetalle`) y salen solas como 400: unidad no habilitada, festival que no está en curso, caja cerrada hoy, plato de otra unidad, plato dado de baja. Un `platoId` inexistente lanza `NoEncontradoException` → 404. No repitas esas validaciones en el controller.
- **La fecha no se manda:** el pedido toma siempre la fecha de hoy y el festival de la unidad.
- **Respuesta `PedidoRespuestaDTO`:** `id`, `fecha`, `unidadId`, `unidad` (nombre comercial), `festival` (nombre), `items` (`platoId`, `plato`, `cantidad`, `precioUnitario`, `subtotal`) y `total`. `Pedido.getTotal()` y `DetallePedido.getSubtotal()` ya existen. Usá `precioUnitario` del detalle, no el precio actual del plato: el precio puede cambiar después de la venta.

### GET `/api/pedidos?unidadId&fechaDesde&fechaHasta&platoId`

- Hace falta una query nueva en `PedidoRepository`. La que existe (`findByUnidadVentaIdWithDetalles`) solo filtra por unidad.
- **Trampa del filtro por plato:** si hacés `JOIN FETCH p.detallesPedido d` y además ponés `WHERE d.plato.id = :platoId`, Hibernate carga **solo el detalle de ese plato** y el pedido aparece incompleto (con un total incorrecto). Filtrá con `EXISTS` y hacé el fetch aparte:
  ```java
  @Query("""
      SELECT DISTINCT p FROM Pedido p
      LEFT JOIN FETCH p.detallesPedido detalle
      LEFT JOIN FETCH detalle.plato
      WHERE (:unidadId IS NULL OR p.unidadVenta.id = :unidadId)
        AND (:fechaDesde IS NULL OR p.fechaPedido >= :fechaDesde)
        AND (:fechaHasta IS NULL OR p.fechaPedido <= :fechaHasta)
        AND (:platoId IS NULL OR EXISTS (
              SELECT 1 FROM DetallePedido d2 WHERE d2.pedido = p AND d2.plato.id = :platoId))
      ORDER BY p.fechaPedido DESC, p.id DESC
      """)
  List<Pedido> filtrar(@Param("unidadId") Long unidadId, @Param("fechaDesde") LocalDate fechaDesde,
                       @Param("fechaHasta") LocalDate fechaHasta, @Param("platoId") Long platoId);
  ```
  Los parámetros van como `Long` y no `long`, para que puedan ser `null`. Probá cada filtro solo y combinados.
- Si `fechaDesde > fechaHasta` → `ReglaDeNegocioException` en el service (400).

### Datos para la demo

| Qué | Valor |
|---|---|
| Unidad para el POST | **"Food Truck La Primavera"** (`FTPRIMAV26`, id 3): festival en curso y responsable (Sofía) activa |
| Sus platos | "Empanada de Carne" y "Hamburguesa Completa" (ids 7 y 8 si no cambió el orden de `data.sql`; verificalo con `SELECT id, nombre FROM plato WHERE unidad_venta_id = 3;`) |
| Pedidos ya cargados | La unidad 3 tiene un pedido de hoy y uno de ayer. Las unidades 1 y 2 tienen pedidos de diciembre de 2024, útiles para mostrar el filtro por rango de fechas |
| Para mostrar un 400 | POST a la unidad 1 (festival de 2024, no está en curso) o con el plato de otra unidad |
