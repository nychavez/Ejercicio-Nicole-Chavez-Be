package com.nicole.banking.client.controllers;

import com.nicole.banking.client.dto.ClienteDTO;
import com.nicole.banking.client.dto.ClienteUpdateDTO;
import com.nicole.banking.client.entities.Cliente;
import com.nicole.banking.client.services.ClienteService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/clientes")
public class ClienteController {


    private final ClienteService clienteService;

    public ClienteController(ClienteService clienteService) {
        this.clienteService = clienteService;
    }

    @PostMapping
    public Cliente crearCliente(@Valid @RequestBody ClienteDTO dto) {
        return clienteService.crearCliente(dto);
    }

    @GetMapping
    public List<Cliente> listarClientes() {
        return clienteService.listarClientes();
    }

    @PutMapping("/{identificacion}")
    public Cliente actualizarCliente(@PathVariable String identificacion,
                                     @Valid @RequestBody ClienteUpdateDTO dto) {
        return clienteService.actualizarCliente(identificacion, dto);
    }

    @DeleteMapping("/{identificacion}")
    public ResponseEntity<Map<String, String>> eliminarCliente(@PathVariable String identificacion) {
        clienteService.eliminarCliente(identificacion);

        Map<String, String> response = new HashMap<>();
        response.put("mensaje", "Cliente eliminado correctamente");
        return ResponseEntity.ok(response);
    }


    @GetMapping("/identificacion/{identificacion}")
    public ResponseEntity<Cliente> obtenerPorIdentificacion(@PathVariable String identificacion) {
        Cliente cliente = clienteService.obtenerPorIdentificacion(identificacion);
        return ResponseEntity.ok(cliente);
    }

    @GetMapping("/nombre/{nombre}")
    public ResponseEntity<Cliente> obtenerPorNombre(@PathVariable String nombre) {
        Cliente cliente = clienteService.obtenerPorNombre(nombre);
        return ResponseEntity.ok(cliente);
    }

    @GetMapping("/id/{id}")
    public ResponseEntity<Cliente> obtenerPorId(@PathVariable Long id) {
        Cliente cliente = clienteService.obtenerPorId(id);
        return ResponseEntity.ok(cliente);
    }
}
