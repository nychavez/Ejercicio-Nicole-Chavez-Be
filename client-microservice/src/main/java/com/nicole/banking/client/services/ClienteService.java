package com.nicole.banking.client.services;

import com.nicole.banking.client.config.RabbitConfig;
import com.nicole.banking.client.dto.ClienteDTO;
import com.nicole.banking.client.dto.ClienteUpdateDTO;
import com.nicole.banking.client.entities.Cliente;
import com.nicole.banking.client.exceptions.ClienteNoEncontradoException;
import com.nicole.banking.client.mapper.ClienteMapper;
import com.nicole.banking.client.repositories.ClienteRepository;
import jakarta.transaction.Transactional;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ClienteService {

    @Autowired
    private ApplicationEventPublisher publisher;

    @Autowired
    private ClienteRepository clienteRepository;

    @Autowired
    private RabbitTemplate rabbitTemplate;


    private final ClienteEventPublisher clienteEventPublisher;

    public ClienteService(ClienteRepository clienteRepository,
                          ApplicationEventPublisher publisher,
                          ClienteEventPublisher clienteEventPublisher) {
        this.clienteRepository = clienteRepository;
        this.publisher = publisher;
        this.clienteEventPublisher = clienteEventPublisher;
    }

    @Transactional
    public Cliente crearCliente(ClienteDTO dto) {

        if (clienteRepository.findByIdentificacion(dto.getIdentificacion()).isPresent()) {
            throw new IllegalArgumentException("La identificación ya existe");
        }

        Cliente cliente = ClienteMapper.toClienteEntity(dto);

        Long maxId = clienteRepository.findMaxClienteId().orElse(0L);
        cliente.setClienteId(maxId + 1);

        Cliente saved = clienteRepository.save(cliente);

        return saved;
    }


    public Cliente buscarPorIdentificacion(String identificacion) {
        return clienteRepository.findByIdentificacion(identificacion)
                .orElseThrow(() -> new RuntimeException("Cliente no encontrado"));
    }

    public List<Cliente> listarClientes() {
        return clienteRepository.findAll();
    }

    @Transactional
    public Cliente actualizarCliente(String identificacion, ClienteUpdateDTO dto) {
        Cliente cliente = clienteRepository.findByIdentificacion(identificacion)
                .orElseThrow(() -> new ClienteNoEncontradoException(identificacion, false));


        cliente.setNombre(dto.getNombre());
        cliente.setGenero(dto.getGenero());
        cliente.setEdad(dto.getEdad());
        cliente.setDireccion(dto.getDireccion());
        cliente.setTelefono(dto.getTelefono());
        cliente.setContrasena(dto.getContrasena());
        cliente.setEstado(dto.getEstado());

        return clienteRepository.save(cliente);
    }

    public void eliminarCliente(String identificacion) {
        Cliente cliente = clienteRepository.findByIdentificacion(identificacion)
                .orElseThrow(() -> new ClienteNoEncontradoException(identificacion, false));

        Long clienteId = cliente.getId();
        clienteRepository.delete(cliente);

        clienteEventPublisher.publicarClienteEliminado(cliente.getId());

        ClienteEliminadoEvent event = new ClienteEliminadoEvent(clienteId);
        rabbitTemplate.convertAndSend(RabbitConfig.EXCHANGE, event);

        System.out.println("Evento publicado: Cliente eliminado ID=" + clienteId);
    }


    public Cliente obtenerPorIdentificacion(String identificacion) {
        return clienteRepository.findByIdentificacion(identificacion)
                .orElseThrow(() -> new ClienteNoEncontradoException(identificacion, false));
    }

    public Cliente obtenerPorId(Long id) {
        return clienteRepository.findById(id)
                .orElseThrow(() -> new ClienteNoEncontradoException(id.toString(), false));
    }

    public Cliente obtenerPorNombre(String nombre) {
        return clienteRepository.findByNombre(nombre)
                .orElseThrow(() -> new ClienteNoEncontradoException(nombre, true));
    }


}

