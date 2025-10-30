package com.nicole.banking.account.services;

import com.nicole.banking.account.dto.ClienteResponseDTO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestTemplate;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

@Service
public class ClienteApiService {

    @Autowired
    private RestTemplate restTemplate;

    private static final String CLIENTES_URL = "http://localhost:8080/clientes";

    public List<ClienteResponseDTO> obtenerTodosLosClientes() {
        try {
            ResponseEntity<ClienteResponseDTO[]> response =
                    restTemplate.getForEntity(CLIENTES_URL, ClienteResponseDTO[].class);
            return Arrays.asList(response.getBody());
        } catch (RestClientException ex) {
            System.err.println("Error comunicando con microservicio de clientes: " + ex.getMessage());
            return Collections.emptyList();
        }
    }
}