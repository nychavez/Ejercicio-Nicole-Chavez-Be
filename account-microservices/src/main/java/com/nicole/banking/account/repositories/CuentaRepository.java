package com.nicole.banking.account.repositories;

import com.nicole.banking.account.entities.Cuenta;
import jakarta.transaction.Transactional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface CuentaRepository extends JpaRepository<Cuenta, Long> {

    @Query("SELECT MAX(CAST(SUBSTRING(c.numeroCuenta, 3) AS long)) FROM Cuenta c WHERE c.numeroCuenta LIKE CONCAT(?1, '%')")
    Long findMaxNumeroCuentaByPrefijo(String prefijo);

    Optional<Cuenta> findByNumeroCuenta(String numeroCuenta);

    List<Cuenta> findByClienteId(Long clienteId);

    @Transactional
    public void deleteByClienteId(Long clienteId);

}