package com.espe.pedidos.model;

/**
 * Modelo de datos: un pedido registrado en memoria.
 * Clase inmutable (todos los campos son final), por lo que es segura entre hilos.
 */
public final class Pedido {

    public static final String APROBADO = "APROBADO";
    public static final String PENDIENTE = "PENDIENTE";

    private final Long id;
    private final String cliente;
    private final double total;
    private final String estado; // APROBADO o PENDIENTE

    public Pedido(Long id, String cliente, double total, String estado) {
        this.id = id;
        this.cliente = cliente;
        this.total = total;
        this.estado = estado;
    }

    public Long getId() {
        return id;
    }

    public String getCliente() {
        return cliente;
    }

    public double getTotal() {
        return total;
    }

    public String getEstado() {
        return estado;
    }

    @Override
    public String toString() {
        return "Pedido{id=" + id + ", cliente='" + cliente + "', total=" + total + ", estado='" + estado + "'}";
    }
}
