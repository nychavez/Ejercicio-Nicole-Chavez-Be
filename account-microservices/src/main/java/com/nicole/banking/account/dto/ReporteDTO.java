package com.nicole.banking.account.dto;

import lombok.Data;

import java.util.List;

@Data
public class ReporteDTO {
    private String identificacion;
    private String nombreCliente;
    private List<CuentaReporteDTO> cuentas;
}