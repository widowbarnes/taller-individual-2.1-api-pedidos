package com.espe.pedidos.controller;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.reactive.server.WebTestClient;

/**
 * Pruebas de integración HTTP: se levanta el contexto completo de Spring
 * (controlador + servicio) en un puerto aleatorio y se consulta con WebTestClient.
 */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class PedidoControllerIntegrationTest {

    @Autowired
    private WebTestClient webTestClient;

    @Test
    @DisplayName("GET /api/pedidos/aprobados responde 200 y solo APROBADOS con total >= 100")
    void aprobadosResponde200() {
        webTestClient.get().uri("/api/pedidos/aprobados")
                .accept(MediaType.APPLICATION_JSON)
                .exchange()
                .expectStatus().isOk()
                .expectBody()
                .jsonPath("$.length()").isEqualTo(3)
                .jsonPath("$[0].estado").isEqualTo("APROBADO")
                .jsonPath("$[1].total").isEqualTo(100.0);
    }

    @Test
    @DisplayName("GET /api/pedidos/{id} inexistente responde 404")
    void pedidoInexistenteResponde404() {
        webTestClient.get().uri("/api/pedidos/999")
                .exchange()
                .expectStatus().isNotFound();
    }
}
