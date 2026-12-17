package com.espe.pedidos.service;

import com.espe.pedidos.model.Pedido;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.time.Duration;
import java.util.List;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.Predicate;
import java.util.function.Supplier;

/**
 * Capa de procesamiento: combina interfaces funcionales (Predicate, Function,
 * Consumer, Supplier), Streams API y flujos reactivos (Mono y Flux).
 * Los datos viven en memoria; no se usa base de datos.
 */
@Service
public class PedidoService {

    public static final double TOTAL_MINIMO = 100.0;

    // ---------- Interfaces funcionales (expresiones lambda) ----------

    /** Predicate: pedido APROBADO cuyo total sea >= 100. */
    public static final Predicate<Pedido> APROBADO_MAYOR_O_IGUAL_100 =
            pedido -> Pedido.APROBADO.equals(pedido.getEstado()) && pedido.getTotal() >= TOTAL_MINIMO;

    /** Function: obtiene el nombre del cliente en mayúsculas. */
    public static final Function<Pedido, String> CLIENTE_EN_MAYUSCULAS =
            pedido -> pedido.getCliente().toUpperCase();

    /** Consumer: muestra un resumen del pedido en consola. */
    public static final Consumer<Pedido> MOSTRAR_RESUMEN =
            pedido -> System.out.println("[RESUMEN] Pedido #" + pedido.getId()
                    + " | " + pedido.getCliente()
                    + " | total=" + pedido.getTotal()
                    + " | " + pedido.getEstado());

    /** Supplier: proporciona un mensaje de estado sin recibir parámetros. */
    public static final Supplier<String> MENSAJE_ESTADO =
            () -> "Servicio de pedidos activo";

    // ---------- Datos en memoria ----------

    private final List<Pedido> pedidos;

    /** Constructor usado por Spring: carga los pedidos iniciales. */
    @Autowired
    public PedidoService() {
        this(datosIniciales());
    }

    /** Constructor para pruebas unitarias: permite controlar los datos (Arrange). */
    public PedidoService(List<Pedido> pedidos) {
        this.pedidos = List.copyOf(pedidos); // copia inmutable: la lista original no se modifica
    }

    private static List<Pedido> datosIniciales() {
        return List.of(
                new Pedido(1L, "Ana Torres", 150.00, Pedido.APROBADO),
                new Pedido(2L, "Luis Mora", 100.00, Pedido.APROBADO),      // total exactamente 100
                new Pedido(3L, "Carlos Vega", 80.00, Pedido.PENDIENTE),   // total menor de 100
                new Pedido(4L, "Ana Torres", 250.50, Pedido.APROBADO),    // cliente repetido
                new Pedido(5L, "Carlos Vega", 320.00, Pedido.PENDIENTE),  // cliente repetido
                new Pedido(6L, "Maria Perez", 45.90, Pedido.PENDIENTE)
        );
    }

    // ---------- Streams API (procesamiento síncrono sobre la colección) ----------

    /**
     * Nombres de clientes con pedidos aprobados >= 100, sin duplicados y en orden alfabético.
     * filter -> map -> distinct -> sorted son operaciones intermedias (perezosas);
     * collect/toList es la operación terminal que dispara el procesamiento.
     */
    public List<String> nombresClientesAprobados() {
        return pedidos.stream()
                .filter(APROBADO_MAYOR_O_IGUAL_100)
                .map(CLIENTE_EN_MAYUSCULAS)
                .distinct()
                .sorted()
                .toList();
    }

    // ---------- Flujos reactivos (Mono / Flux) ----------

    /** Flux con todos los pedidos. */
    public Flux<Pedido> listarTodos() {
        return Flux.fromIterable(pedidos);
    }

    /** Flux con los pedidos APROBADOS y total >= 100. */
    public Flux<Pedido> listarAprobados() {
        return Flux.fromIterable(pedidos)
                .filter(APROBADO_MAYOR_O_IGUAL_100)
                .doOnNext(MOSTRAR_RESUMEN);
    }

    /** Versión reactiva de la consulta de clientes aprobados. */
    public Flux<String> clientesAprobados() {
        return Flux.fromIterable(pedidos)
                .filter(APROBADO_MAYOR_O_IGUAL_100)
                .map(CLIENTE_EN_MAYUSCULAS)
                .distinct()
                .sort();
    }

    /** Mono con el pedido pedido, o error HTTP 404 si no existe. */
    public Mono<Pedido> obtenerPorId(Long id) {
        return Flux.fromIterable(pedidos)
                .filter(pedido -> pedido.getId().equals(id))
                .next()
                .switchIfEmpty(Mono.error(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Pedido no encontrado con id " + id)));
    }

    /**
     * Flujo de eventos para SSE: un mensaje de estado y un evento por pedido,
     * separados por 1 segundo con delayElements (no bloquea ningún hilo).
     */
    public Flux<String> eventos() {
        return Flux.concat(
                        Mono.fromSupplier(MENSAJE_ESTADO),
                        Flux.fromIterable(pedidos).map(this::describir))
                .delayElements(Duration.ofSeconds(1));
    }

    private String describir(Pedido pedido) {
        return "Pedido #" + pedido.getId() + " procesado: " + pedido.getCliente()
                + " - " + pedido.getEstado() + " - total " + pedido.getTotal();
    }
}
