package com.nicole.banking.client.repositories;

import com.nicole.banking.client.entities.Cliente;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface ClienteRepository extends JpaRepository<Cliente, Long> {

    Optional<Cliente> findByIdentificacion(String identificacion);

    Optional<Cliente> findByNombre(String nombre);

    @Query("SELECT MAX(c.clienteId) FROM Cliente c")
    Optional<Long> findMaxClienteId();


}
