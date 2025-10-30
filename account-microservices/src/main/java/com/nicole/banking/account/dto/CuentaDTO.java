package com.nicole.banking.account.dto;


import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.Data;

import java.math.BigDecimal;

@Data
public class CuentaDTO {

    private String numeroCuenta;

    @NotBlank(message = "Tipo de cuenta es obligatorio")
    private String tipoCuenta;

    @NotNull(message = "Saldo inicial obligatorio")
    @Positive(message = "El saldo inicial debe ser mayor a cero")
    private BigDecimal saldoInicial;
    
    private Boolean estado;

    private String nombreCliente;
    private String identificacion;
}
