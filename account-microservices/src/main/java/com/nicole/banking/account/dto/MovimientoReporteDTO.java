package com.nicole.banking.account.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
public class MovimientoReporteDTO {
    private String tipoMovimiento;
    private BigDecimal valor;
    private BigDecimal saldo;

    @JsonFormat(pattern = "yyyy-MM-dd   HH:mm")
    private LocalDateTime fecha;
}