# Defensa de la API de platos (Ignacio Puig)

Qué probar en Swagger del `POST` y el `GET` de platos, y cómo está hecho.

## Antes de empezar

```bash
git pull
./mvnw spring-boot:run
```

- Abrir **http://localhost:8080/swagger-ui.html** y bajar hasta el tag **Platos**.
- Reiniciar la app justo antes de exponer: la base se recrea en cada arranque con `data.sql`. Si se practicó antes, el plato de ejemplo ya existe y el alta da `400` por nombre repetido en vez de `201`.

## 1. Alta: `POST /api/unidades/{unidadId}/platos`

En "Try it out", poner el `unidadId` y elegir el ejemplo del desplegable del body.

| unidadId | Ejemplo del body | Resultado |
|---|---|---|
| `3` | **Plato válido**: `{"nombre": "Choripán Especial", "costoProduccion": 2500, "precioVenta": 8000}` | `201` con el plato creado y el header `Location: /api/platos/{id}` |
| `3` | **Inválido: sin nombre y precio menor al costo** | `400` con un error por campo en `errores` |
| `999` | Plato válido | `404`: la unidad no existe |

Si sobra tiempo: copiar el id del `Location` y probarlo en `GET /api/platos/{id}`, que devuelve el plato recién creado.

Otros bodies que dan error:

| Body | Resultado |
|---|---|
| `{"nombre": "Empanada de Carne", "costoProduccion": 800, "precioVenta": 2500}` | `400`: ya existe en la unidad 3 |
| `{"nombre": "Gratis", "costoProduccion": 0, "precioVenta": 0}` | `400`: el precio tiene que ser mayor a 0 |
| `{"nombre": "Incompleto"}` | `400`: faltan el costo y el precio |

## 2. Búsqueda: `GET /api/platos`

Los filtros se combinan con **AND**: devuelve todos los platos que cumplen todos los filtros a la vez. Un filtro vacío no filtra.

| Prueba | Parámetros | Resultado |
|---|---|---|
| Los 5 filtros | `unidadId=1`, `nombre=pizza`, `precioMin=10000`, `precioMax=12000`, `eliminado=false` | `200` con 3 platos: Margherita, Pepperoni y Vegetariana |
| Más específico | Igual, con `nombre=margherita` | `200` con 1 plato |
| Rango invertido | `precioMin=20000`, `precioMax=10000` | `400` |
| Sin resultados | `nombre=zzz` | `200` con `[]` |
| Dados de baja | Solo `eliminado=true` | `200` con la Provoleta |

## 3. Cómo está hecho

**Flujo:** Controller → Service → Repository → base de datos. Se responde con un DTO, nunca con la entidad.

| Capa | Qué hace |
|---|---|
| `PlatoApiController` | Recibe el request, valida el body con `@Valid` y llama al service. No tiene lógica |
| `PlatoService` | `crearPlatoEnUnidad` busca la unidad (`404` si no existe) y reutiliza `crearPlato` del Hito 2. `buscarPlatos` valida el rango de precios y arma el patrón `%texto%` del nombre |
| `PlatoRepository.filtrar` | Query JPQL donde cada filtro es `(:filtro IS NULL OR ...)`: si viene vacío, no filtra |
| `CrearPlatoDTO` | Validaciones de entrada: `@NotBlank`, `@Positive`, `@AssertTrue` (precio no menor al costo) |
| `PlatoRespuestaDTO` | Lo que devuelve la API |

**Swagger (springdoc-openapi):** lee los controllers y genera la documentación y la interfaz para probarlos.

| Anotación | Para qué sirve |
|---|---|
| `@Tag(name = "Platos")` | Agrupa los endpoints bajo "Platos" |
| `@Operation(summary, description)` | Título y descripción de cada endpoint |
| `@ApiResponse(responseCode = ...)` | Documenta cada código posible (`201`, `200`, `400`, `404`) |
| `@Parameter(example = ...)` | Valor de ejemplo que aparece cargado en cada filtro |
| `@ExampleObject` | Bodies de ejemplo del POST que se eligen en el desplegable |
