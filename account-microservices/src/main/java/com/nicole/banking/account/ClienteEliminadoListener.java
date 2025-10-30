package com.nicole.banking.account;

import com.nicole.banking.account.config.RabbitConfig;
import com.nicole.banking.account.event.ClienteEliminadoEvent;
import com.nicole.banking.account.repositories.CuentaRepository;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class ClienteEliminadoListener {

    @Autowired
    private CuentaRepository cuentaRepository;

    @RabbitListener(queues = RabbitConfig.CLIENTE_ELIMINADO_QUEUE)
    public void escucharClienteEliminado(ClienteEliminadoEvent event) {
        Long clienteId = event.getClienteId();
        System.out.println("Recibido evento ClienteEliminado para clienteId=" + clienteId);

        cuentaRepository.deleteByClienteId(clienteId);
        System.out.println("Cuentas del clienteId=" + clienteId + " eliminadas");
    }
}
