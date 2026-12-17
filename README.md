# API reactiva de pedidos (Spring Boot + WebFlux)

Taller Individual 2.1 – Programación Avanzada (NRC 36759) – ESPE.

Integra **programación funcional** (lambdas, `Predicate`, `Function`, `Consumer`, `Supplier`, Streams API),
**programación reactiva** (`Mono`, `Flux`, SSE) y **pruebas** (JUnit 5, `StepVerifier`, `WebTestClient`).
Los pedidos se guardan en memoria; no hay base de datos.

## Requisitos
- JDK 17 o 21
- Maven 3.9+

## Ejecutar
```bash
mvn spring-boot:run
```
La API queda en `http://localhost:8080`.

## Endpoints
| Método | Ruta | Descripción |
|---|---|---|
| GET | `/api/pedidos` | `Flux<Pedido>` con todos los pedidos |
| GET | `/api/pedidos/aprobados` | Pedidos APROBADOS con total >= 100 |
| GET | `/api/pedidos/clientes-aprobados` | Clientes (mayúsculas, sin duplicados, ordenados) |
| GET | `/api/pedidos/{id}` | `Mono<Pedido>`; 404 si no existe |
| GET | `/api/pedidos/eventos` | SSE (`text/event-stream`), un evento por segundo |

Prueba rápida del flujo SSE: `curl -N http://localhost:8080/api/pedidos/eventos`

## Pruebas
```bash
mvn test
```
- 4 pruebas unitarias (`PedidoServiceTest`, patrón AAA + `StepVerifier`)
- 2 pruebas de integración (`PedidoControllerIntegrationTest`, `WebTestClient`)

## Estructura
```
src/main/java/com/espe/pedidos
├── PedidosApiApplication.java
├── model/Pedido.java
├── service/PedidoService.java
└── controller/PedidoController.java
```
