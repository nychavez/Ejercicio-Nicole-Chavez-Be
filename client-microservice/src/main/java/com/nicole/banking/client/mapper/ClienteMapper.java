package com.nicole.banking.client.mapper;

import com.nicole.banking.client.dto.ClienteDTO;
import com.nicole.banking.client.entities.Cliente;
import org.springframework.stereotype.Component;

@Component
public class ClienteMapper {
    public static Cliente toClienteEntity(ClienteDTO dto) {
        Cliente cliente = new Cliente();
        cliente.setNombre(dto.getNombre());
        cliente.setGenero(dto.getGenero());
        cliente.setEdad(dto.getEdad());
        cliente.setIdentificacion(dto.getIdentificacion());
        cliente.setDireccion(dto.getDireccion());
        cliente.setTelefono(dto.getTelefono());
        cliente.setContrasena(dto.getContrasena());
        cliente.setEstado(dto.getEstado());
        return cliente;
    }
}
