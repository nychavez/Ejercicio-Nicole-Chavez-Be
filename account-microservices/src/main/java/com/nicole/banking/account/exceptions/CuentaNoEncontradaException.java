package com.nicole.banking.account.exceptions;

public class CuentaNoEncontradaException extends RuntimeException {
    public CuentaNoEncontradaException(String dato, boolean esIdentificacion) {
        super(esIdentificacion
                ? "Cliente con identificación " + dato + " no encontrado"
                : "Cuenta " + dato + " no encontrada");
    }
}
