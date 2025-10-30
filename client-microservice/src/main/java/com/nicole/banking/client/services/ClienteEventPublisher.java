package com.nicole.banking.client.services;

import com.nicole.banking.client.config.RabbitConfig;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;


@Service
public class ClienteEventPublisher {

    @Autowired
    private RabbitTemplate rabbitTemplate;

    public void publicarClienteEliminado(Long clienteId) {
        ClienteEliminadoEvent event = new ClienteEliminadoEvent(clienteId);
        rabbitTemplate.convertAndSend(RabbitConfig.EXCHANGE, RabbitConfig.ROUTING_KEY, event);
        System.out.println("Evento ClienteEliminado publicado para clienteId=" + clienteId);
    }
}
