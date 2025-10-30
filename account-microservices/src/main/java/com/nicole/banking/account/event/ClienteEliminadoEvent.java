package com.nicole.banking.account.event;

import java.io.Serializable;

public class ClienteEliminadoEvent implements Serializable {
    private Long clienteId;
    private String identificacion;

    public ClienteEliminadoEvent() { }

    public ClienteEliminadoEvent(Long clienteId, String identificacion) {
        this.clienteId = clienteId;
        this.identificacion = identificacion;
    }

    public Long getClienteId() { return clienteId; }
    public void setClienteId(Long clienteId) { this.clienteId = clienteId; }

    public String getIdentificacion() { return identificacion; }
    public void setIdentificacion(String identificacion) { this.identificacion = identificacion; }
}
