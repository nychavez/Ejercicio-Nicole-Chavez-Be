package com.nicole.banking.account.event;

public class ClienteCreadoEvent {
    private final Long clienteId;
    private final String nombre;

    public ClienteCreadoEvent(Long clienteId, String nombre) {
        this.clienteId = clienteId;
        this.nombre = nombre;
    }

    public Long getClienteId() { return clienteId; }
    public String getNombre() { return nombre; }
}