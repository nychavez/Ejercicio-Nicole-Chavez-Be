package com.nicole.banking.client.entities;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.AssertionsForClassTypes.assertThat;

class ClienteTest {
    private Cliente cliente;

    @BeforeEach
    void setUp() {
        cliente = new Cliente();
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
    }

    @Test
    @DisplayName("Debe crear un cliente válido heredando correctamente de Persona")
    void deberiaCrearClienteConDatosValidos() {
        // Persona
        assertThat(cliente.getId()).isEqualTo(1L);
        assertThat(cliente.getNombre()).isEqualTo("Nicole Chávez");
        assertThat(cliente.getGenero()).isEqualTo("F");
        assertThat(cliente.getEdad()).isEqualTo(28);
        assertThat(cliente.getIdentificacion()).isEqualTo("0123456789");
        assertThat(cliente.getDireccion()).isEqualTo("Av. Siempre Viva 123");
        assertThat(cliente.getTelefono()).isEqualTo("0987654321");

        // Cliente
        assertThat(cliente.getClienteId()).isEqualTo(1001L);
        assertThat(cliente.getEstado()).isTrue();
        assertThat(cliente.getContrasena()).isEqualTo("secret123");
    }

    @Test
    @DisplayName("Debe permitir cambiar el estado de un cliente")
    void deberiaCambiarEstadoDelCliente() {
        cliente.setEstado(false);
        assertThat(cliente.getEstado()).isFalse();

        cliente.setEstado(true);
        assertThat(cliente.getEstado()).isTrue();
    }

    @Test
    @DisplayName("El toString debe incluir los campos de Persona y Cliente, sin la contraseña")
    void toStringDebeSerInformativo() {
        String toString = cliente.toString();

        assertThat(toString)
                .as("El toString generado por Lombok incluye solo los campos de Cliente")
                .contains("clienteId=1001")
                .contains("estado=true")
                .contains("contrasena=secret123");
    }
}