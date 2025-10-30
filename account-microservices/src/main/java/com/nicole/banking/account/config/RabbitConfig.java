package com.nicole.banking.account.config;

import org.springframework.amqp.core.Queue;
import org.springframework.amqp.support.converter.Jackson2JsonMessageConverter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RabbitConfig {

    public static final String CLIENTE_ELIMINADO_QUEUE = "cuentas.cliente.eliminado";

    @Bean
    public Queue clienteEliminadoQueue() {
        return new Queue(CLIENTE_ELIMINADO_QUEUE, true);
    }

    @Bean
    public Jackson2JsonMessageConverter messageConverter() {
        return new Jackson2JsonMessageConverter();
    }
}
