package com.nicole.banking.account.mapper;

import com.nicole.banking.account.dto.CuentaDTO;
import com.nicole.banking.account.entities.Cuenta;
import org.springframework.stereotype.Component;

@Component
public class CuentaMapper {

    public CuentaDTO toDTO(Cuenta cuenta) {
        CuentaDTO dto = new CuentaDTO();
        dto.setTipoCuenta(cuenta.getTipoCuenta());
        dto.setSaldoInicial(cuenta.getSaldoInicial());
        dto.setNumeroCuenta(cuenta.getNumeroCuenta());
        dto.setEstado(cuenta.getEstado());
        return dto;
    }

    public Cuenta toEntity(CuentaDTO dto) {
        Cuenta cuenta = new Cuenta();
        cuenta.setTipoCuenta(dto.getTipoCuenta());
        cuenta.setSaldoInicial(dto.getSaldoInicial());
        cuenta.setEstado(dto.getEstado());
        return cuenta;
    }
}