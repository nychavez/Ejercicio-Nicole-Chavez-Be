package com.nicole.banking.client.integration;

import com.nicole.banking.client.entities.Cliente;
import com.nicole.banking.client.repositories.ClienteRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.context.ActiveProfiles;

import java.util.HashMap;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@ActiveProfiles("test")
@DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_EACH_TEST_METHOD)
class ClienteIntegrationTest {

    @Autowired
    private TestRestTemplate restTemplate;

    @Autowired
    private ClienteRepository clienteRepository;

    @Test
    @DisplayName("Flujo completo: crear, obtener, actualizar y eliminar cliente")
    void flujoCompletoCliente() {

        Cliente nuevoCliente = new Cliente();
        nuevoCliente.setNombre("Nicole Chávez");
        nuevoCliente.setGenero("F");
        nuevoCliente.setEdad(28);
        nuevoCliente.setIdentificacion("0123456789");
        nuevoCliente.setDireccion("Av. Siempre Viva 123");
        nuevoCliente.setTelefono("0987654321");
        nuevoCliente.setClienteId(1001L);
        nuevoCliente.setContrasena("secret123");
        nuevoCliente.setEstado(true);

        ResponseEntity<Cliente> postResponse = restTemplate.postForEntity(
                "/clientes", nuevoCliente, Cliente.class);

        assertThat(postResponse.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(postResponse.getBody()).isNotNull();
        assertThat(postResponse.getBody().getIdentificacion()).isEqualTo("0123456789");

        ResponseEntity<Cliente> getResponse = restTemplate.getForEntity(
                "/clientes/identificacion/0123456789", Cliente.class);

        assertThat(getResponse.getStatusCode()).isEqualTo(HttpStatus.OK);
        Cliente clienteObtenido = getResponse.getBody();
        assertThat(clienteObtenido).isNotNull();
        assertThat(clienteObtenido.getNombre()).isEqualTo("Nicole Chávez");

        Map<String, Object> updateDTO = new HashMap<>();
        updateDTO.put("nombre", "Nicole Actualizada");
        updateDTO.put("direccion", "Quito");
        updateDTO.put("edad", 28);
        updateDTO.put("genero", "F");
        updateDTO.put("estado", false);
        updateDTO.put("telefono","0987654321");
        updateDTO.put("contrasena","secret123");
        updateDTO.put("estado", true);

        HttpEntity<Map<String, Object>> requestEntity = new HttpEntity<>(updateDTO);
        ResponseEntity<Cliente> putResponse = restTemplate.exchange(
                "/clientes/0123456789",
                HttpMethod.PUT,
                requestEntity,
                Cliente.class);

        assertThat(putResponse.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(putResponse.getBody()).isNotNull();
        assertThat(putResponse.getBody().getNombre()).isEqualTo("Nicole Actualizada");
        assertThat(putResponse.getBody().getEstado()).isTrue();

        ResponseEntity<Map> deleteResponse = restTemplate.exchange(
                "/clientes/0123456789",
                HttpMethod.DELETE,
                null,
                Map.class);

        assertThat(deleteResponse.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(deleteResponse.getBody()).containsEntry("mensaje", "Cliente eliminado correctamente");


        Cliente clienteDB = clienteRepository.findByIdentificacion("0123456789").orElse(null);
        assertThat(clienteDB).isNull();

        System.out.println(postResponse);
        System.out.println(postResponse.getBody());

    }
}
