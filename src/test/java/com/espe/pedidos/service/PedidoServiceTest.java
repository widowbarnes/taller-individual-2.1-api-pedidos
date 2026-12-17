package com.espe.pedidos.service;

import com.espe.pedidos.model.Pedido;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Pruebas unitarias del servicio (sin HTTP, sin servidor): patrón AAA.
 * El servicio se crea con datos controlados mediante su constructor.
 */
class PedidoServiceTest {

    @Test
    @DisplayName("a) Filtra pedidos APROBADOS con total >= 100 (incluye el de exactamente 100)")
    void filtraAprobadosMayoresOIgualesA100() {
        // Arrange
        PedidoService service = new PedidoService(List.of(
                new Pedido(1L, "Ana Torres", 150.00, Pedido.APROBADO),
                new Pedido(2L, "Luis Mora", 100.00, Pedido.APROBADO),
                new Pedido(3L, "Carlos Vega", 80.00, Pedido.APROBADO)));

        // Act
        Flux<Pedido> resultado = service.listarAprobados();

        // Assert
        StepVerifier.create(resultado.map(Pedido::getId))
                .expectNext(1L, 2L)
                .verifyComplete();
    }

    @Test
    @DisplayName("b) Excluye un pedido PENDIENTE aunque su total sea mayor de 100")
    void excluyePedidoPendiente() {
        // Arrange
        PedidoService service = new PedidoService(List.of(
                new Pedido(1L, "Ana Torres", 150.00, Pedido.APROBADO),
                new Pedido(2L, "Carlos Vega", 500.00, Pedido.PENDIENTE)));

        // Act
        Flux<Pedido> resultado = service.listarAprobados();

        // Assert
        StepVerifier.create(resultado.map(Pedido::getEstado))
                .expectNext(Pedido.APROBADO)
                .verifyComplete();
    }

    @Test
    @DisplayName("c) Ordena alfabéticamente, elimina duplicados y no modifica la colección original")
    void ordenaYEliminaDuplicados() {
        // Arrange
        List<Pedido> original = List.of(
                new Pedido(1L, "Luis Mora", 100.00, Pedido.APROBADO),
                new Pedido(2L, "Ana Torres", 150.00, Pedido.APROBADO),
                new Pedido(3L, "Ana Torres", 250.50, Pedido.APROBADO),
                new Pedido(4L, "Carlos Vega", 80.00, Pedido.PENDIENTE));
        PedidoService service = new PedidoService(original);

        // Act
        List<String> nombres = service.nombresClientesAprobados();

        // Assert
        assertThat(nombres).containsExactly("ANA TORRES", "LUIS MORA");
        assertThat(original).hasSize(4); // la colección original queda intacta
    }

    @Test
    @DisplayName("d) Consultar un id inexistente produce un error HTTP 404")
    void idInexistenteDevuelve404() {
        // Arrange
        PedidoService service = new PedidoService(List.of(
                new Pedido(1L, "Ana Torres", 150.00, Pedido.APROBADO)));

        // Act
        Mono<Pedido> resultado = service.obtenerPorId(99L);

        // Assert
        StepVerifier.create(resultado)
                .expectErrorSatisfies(error -> {
                    assertThat(error).isInstanceOf(ResponseStatusException.class);
                    assertThat(((ResponseStatusException) error).getStatusCode())
                            .isEqualTo(HttpStatus.NOT_FOUND);
                })
                .verify();
    }
}
