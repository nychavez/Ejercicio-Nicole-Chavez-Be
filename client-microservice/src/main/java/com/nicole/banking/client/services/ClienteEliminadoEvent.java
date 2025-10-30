package com.nicole.banking.client.services;

public class ClienteEliminadoEvent {

    private Long clienteId;

    public ClienteEliminadoEvent() { }

    public ClienteEliminadoEvent(Long clienteId) {
        this.clienteId = clienteId;
    }

    public Long getClienteId() { return clienteId; }
    public void setClienteId(Long clienteId) { this.clienteId = clienteId; }

}
