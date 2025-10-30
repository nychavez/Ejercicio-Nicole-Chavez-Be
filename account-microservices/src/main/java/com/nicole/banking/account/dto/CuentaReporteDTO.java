package com.nicole.banking.account.dto;

import lombok.Data;

import java.math.BigDecimal;
import java.util.List;

@Data
public class CuentaReporteDTO {
    private String numeroCuenta;
    private String tipoCuenta;
    private BigDecimal saldoActual;
    private List<MovimientoReporteDTO> movimientos;
    private String nombreCliente;
    private String identificacionCliente;

}