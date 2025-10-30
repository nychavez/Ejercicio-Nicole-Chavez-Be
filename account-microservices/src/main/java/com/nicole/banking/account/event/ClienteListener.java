package com.nicole.banking.account.event;

import com.nicole.banking.account.entities.Cuenta;
import com.nicole.banking.account.repositories.CuentaRepository;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;

@Component
public class ClienteListener {

    private final CuentaRepository cuentaRepository;

    public ClienteListener(CuentaRepository cuentaRepository) {
        this.cuentaRepository = cuentaRepository;
    }

    @EventListener
    public void handleClienteCreado(ClienteCreadoEvent event) {
        Cuenta cuenta = new Cuenta();
        cuenta.setClienteId(event.getClienteId());
        cuenta.setTipoCuenta("Ahorro");
        cuenta.setSaldoInicial(new BigDecimal(0));
        cuenta.setEstado(true);

        cuentaRepository.save(cuenta);

        System.out.println("Cuenta inicial creada para cliente: " + event.getNombre());
    }
}