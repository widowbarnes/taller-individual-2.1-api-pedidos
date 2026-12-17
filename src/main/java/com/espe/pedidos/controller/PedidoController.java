package com.espe.pedidos.controller;

import com.espe.pedidos.model.Pedido;
import com.espe.pedidos.service.PedidoService;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

/**
 * Capa HTTP. Solo delega en el servicio y devuelve Mono/Flux:
 * no se llama a block() ni a subscribe(); es el framework quien se suscribe.
 */
@RestController
@RequestMapping("/api/pedidos")
public class PedidoController {

    private final PedidoService pedidoService;

    // Inyección de dependencias por constructor
    public PedidoController(PedidoService pedidoService) {
        this.pedidoService = pedidoService;
    }

    @GetMapping
    public Flux<Pedido> listarTodos() {
        return pedidoService.listarTodos();
    }

    @GetMapping("/aprobados")
    public Flux<Pedido> listarAprobados() {
        return pedidoService.listarAprobados();
    }

    @GetMapping("/clientes-aprobados")
    public Flux<String> clientesAprobados() {
        return pedidoService.clientesAprobados();
    }

    @GetMapping("/{id}")
    public Mono<Pedido> obtenerPorId(@PathVariable Long id) {
        return pedidoService.obtenerPorId(id);
    }

    @GetMapping(value = "/eventos", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public Flux<String> eventos() {
        return pedidoService.eventos();
    }
}
