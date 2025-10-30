package com.nicole.banking.client.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.nicole.banking.client.controllers.ClienteController;
import com.nicole.banking.client.dto.ClienteDTO;
import com.nicole.banking.client.dto.ClienteUpdateDTO;
import com.nicole.banking.client.entities.Cliente;
import com.nicole.banking.client.services.ClienteEventPublisher;
import com.nicole.banking.client.services.ClienteService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Collections;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(controllers = ClienteController.class)
class ClienteControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private ClienteService clienteService;

    @MockBean
    private ClienteEventPublisher clienteEventPublisher;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    @DisplayName("GET /clientes/identificacion/{identificacion} -> retorna cliente existente")
    void deberiaRetornarClientePorIdentificacion() throws Exception {
        Cliente cliente = crearClienteMock();
        Mockito.when(clienteService.obtenerPorIdentificacion(eq("0123456789")))
                .thenReturn(cliente);

        mockMvc.perform(get("/clientes/identificacion/0123456789")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.identificacion").value("0123456789"))
                .andExpect(jsonPath("$.nombre").value("Nicole Chávez"))
                .andExpect(jsonPath("$.clienteId").value(1001))
                .andExpect(jsonPath("$.estado").value(true));
    }

    @Test
    @DisplayName("POST /clientes -> crear cliente")
    void deberiaCrearCliente() throws Exception {
        ClienteDTO dto = new ClienteDTO();
        dto.setNombre("Nicole Chávez");
        dto.setGenero("F");
        dto.setEdad(28);
        dto.setIdentificacion("0123456789");
        dto.setDireccion("Av. Siempre Viva 123");
        dto.setTelefono("0987654321");
        dto.setContrasena("secret123");
        dto.setEstado(true);

        Cliente clienteCreado = crearClienteMock();

        Mockito.when(clienteService.crearCliente(any(ClienteDTO.class)))
                .thenReturn(clienteCreado);

        mockMvc.perform(post("/clientes")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(dto)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.identificacion").value("0123456789"))
                .andExpect(jsonPath("$.nombre").value("Nicole Chávez"));
    }

    @Test
    @DisplayName("PUT /clientes/{identificacion} -> actualizar cliente")
    void deberiaActualizarCliente() throws Exception {
        ClienteUpdateDTO updateDTO = new ClienteUpdateDTO();
        updateDTO.setNombre("Nicole Actualizada");
        updateDTO.setContrasena("12345");
        updateDTO.setTelefono("0987654321");
        updateDTO.setEdad(20);
        updateDTO.setDireccion("Av. Siempre Viva 123");
        updateDTO.setEstado(false);

        Cliente clienteActualizado = crearClienteMock();
        clienteActualizado.setNombre("Nicole Actualizada");
        clienteActualizado.setEstado(false);

        Mockito.when(clienteService.actualizarCliente(eq("0123456789"), any(ClienteUpdateDTO.class)))
                .thenReturn(clienteActualizado);

        mockMvc.perform(put("/clientes/0123456789")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(updateDTO)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nombre").value("Nicole Actualizada"))
                .andExpect(jsonPath("$.estado").value(false));
    }

    @Test
    @DisplayName("DELETE /clientes/{identificacion} -> eliminar cliente")
    void deberiaEliminarCliente() throws Exception {
        Cliente cliente = crearClienteMock();
        Mockito.when(clienteService.obtenerPorIdentificacion("0123456789")).thenReturn(cliente);
        Mockito.doNothing().when(clienteService).eliminarCliente("0123456789");
        Mockito.doNothing().when(clienteEventPublisher).publicarClienteEliminado(cliente.getId());

        mockMvc.perform(delete("/clientes/0123456789")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.mensaje").value("Cliente eliminado correctamente"));
    }

    @Test
    @DisplayName("GET /clientes -> listar todos los clientes")
    void deberiaListarClientes() throws Exception {
        Cliente cliente = crearClienteMock();
        Mockito.when(clienteService.listarClientes()).thenReturn(Collections.singletonList(cliente));

        mockMvc.perform(get("/clientes")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].identificacion").value("0123456789"))
                .andExpect(jsonPath("$[0].nombre").value("Nicole Chávez"));
    }

    private Cliente crearClienteMock() {
        Cliente cliente = new Cliente();
        cliente.setId(1L);
        cliente.setNombre("Nicole Chávez");
        cliente.setGenero("F");
        cliente.setEdad(28);
        cliente.setIdentificacion("0123456789");
        cliente.setDireccion("Av. Siempre Viva 123");
        cliente.setTelefono("0987654321");
        cliente.setClienteId(1001L);
        cliente.setContrasena("secret123");
        cliente.setEstado(true);
        return cliente;
    }
}
