package com.nicole.banking.account.mapper;

import com.nicole.banking.account.dto.MovimientoDTO;
import com.nicole.banking.account.dto.MovimientoReporteDTO;
import com.nicole.banking.account.entities.Movimiento;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Component
public class MovimientoMapper {

    public Movimiento toEntity(MovimientoDTO dto, Long cuentaId, BigDecimal saldoActual) {
        Movimiento movimiento = new Movimiento();
        movimiento.setCuentaId(cuentaId);
        movimiento.setTipoMovimiento(dto.getTipoMovimiento());
        movimiento.setValor(dto.getValor());
        movimiento.setFecha(LocalDateTime.now());
        movimiento.setSaldo(saldoActual);
        return movimiento;
    }

    public MovimientoDTO toDTO(Movimiento movimiento, String numeroCuenta) {
        MovimientoDTO dto = new MovimientoDTO();
        dto.setId(movimiento.getId());
        dto.setNumeroCuenta(numeroCuenta);
        dto.setTipoMovimiento(movimiento.getTipoMovimiento());
        dto.setValor(movimiento.getValor());
        dto.setSaldo(movimiento.getSaldo());
        dto.setFecha(movimiento.getFecha());
        return dto;
    }

    public MovimientoReporteDTO toDTO(Movimiento movimiento) { // debe recibir solo Movimiento
        MovimientoReporteDTO dto = new MovimientoReporteDTO();
        dto.setTipoMovimiento(movimiento.getTipoMovimiento());
        dto.setValor(movimiento.getValor());
        dto.setSaldo(movimiento.getSaldo());
        dto.setFecha(movimiento.getFecha());
        return dto;
    }


}