package com.nicole.banking.account.services;

import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

@Service
public class ClienteAsyncService {


    private final RestTemplate restTemplate;

    public ClienteAsyncService(RestTemplate restTemplate) {
        this.restTemplate = restTemplate;
    }

    @Async
    public void eliminarClienteAsync(Long clienteId) {
        try {
            restTemplate.delete("http://localhost:8080/clientes/id/" + clienteId);
            System.out.println("Cliente eliminado asincrónicamente: " + clienteId);
        } catch (Exception e) {
            System.err.println("Error eliminando cliente: " + e.getMessage());
        }
    }
}