package com.nicole.banking.client.exceptions;

public class ClienteNoEncontradoException extends RuntimeException {
    public ClienteNoEncontradoException(String dato, boolean esNombre) {
        super(esNombre
                ? "Cliente con nombre " + dato + " no encontrado"
                : "Cliente con identificación " + dato + " no encontrado");
    }
}
