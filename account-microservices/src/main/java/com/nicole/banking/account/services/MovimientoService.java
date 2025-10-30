package com.nicole.banking.account.services;

import com.nicole.banking.account.dto.MovimientoDTO;
import com.nicole.banking.account.entities.Cuenta;
import com.nicole.banking.account.entities.Movimiento;
import com.nicole.banking.account.exceptions.CuentaNoEncontradaException;
import com.nicole.banking.account.mapper.MovimientoMapper;
import com.nicole.banking.account.repositories.CuentaRepository;
import com.nicole.banking.account.repositories.MovimientoRepository;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;


@Service
public class MovimientoService {

    private final MovimientoRepository movimientoRepository;
    private final CuentaRepository cuentaRepository;
    private final MovimientoMapper movimientoMapper;
    private final RestTemplate restTemplate;

    private static final String CLIENTES_URL = "http://localhost:8080/clientes/identificacion/{identificacion}";

    public MovimientoService(MovimientoRepository movimientoRepository,
                             CuentaRepository cuentaRepository,
                             MovimientoMapper movimientoMapper,
                             RestTemplate restTemplate) {
        this.movimientoRepository = movimientoRepository;
        this.cuentaRepository = cuentaRepository;
        this.movimientoMapper = movimientoMapper;
        this.restTemplate = restTemplate;
    }

    public MovimientoDTO crearMovimiento(MovimientoDTO dto) {
        Cuenta cuenta = cuentaRepository.findByNumeroCuenta(dto.getNumeroCuenta())
                .orElseThrow(() -> new CuentaNoEncontradaException(dto.getNumeroCuenta(), false));

        BigDecimal nuevoSaldo = cuenta.getSaldoInicial().add(dto.getValor());

        if (nuevoSaldo.compareTo(BigDecimal.ZERO) < 0) {
            throw new RuntimeException("Saldo insuficiente para realizar el movimiento");
        }

        cuenta.setSaldoInicial(nuevoSaldo);
        cuentaRepository.save(cuenta);

        Movimiento movimiento = movimientoMapper.toEntity(dto, cuenta.getId(), nuevoSaldo);
        movimientoRepository.save(movimiento);

        return movimientoMapper.toDTO(movimiento, cuenta.getNumeroCuenta());
    }

    public List<MovimientoDTO> listarMovimientos(String numeroCuenta) {
        Cuenta cuenta = cuentaRepository.findByNumeroCuenta(numeroCuenta)
                .orElseThrow(() -> new CuentaNoEncontradaException(numeroCuenta, false));

        return movimientoRepository.findByCuentaId(cuenta.getId())
                .stream()
                .map(m -> movimientoMapper.toDTO(m, numeroCuenta))
                .toList();
    }

    public void eliminarTodosMovimientos(String numeroCuenta) {
        Cuenta cuenta = cuentaRepository.findByNumeroCuenta(numeroCuenta)
                .orElseThrow(() -> new CuentaNoEncontradaException(numeroCuenta, false));

        List<Movimiento> movimientos = movimientoRepository.findByCuentaId(cuenta.getId());
        if (movimientos.isEmpty()) return;

        BigDecimal saldoActual = cuenta.getSaldoInicial();
        for (Movimiento m : movimientos) {
            saldoActual = saldoActual.add(m.getValor());
        }

        cuenta.setSaldoInicial(saldoActual);
        cuentaRepository.save(cuenta);

        movimientoRepository.deleteAll(movimientos);
    }

    public void eliminarUltimoMovimiento(String numeroCuenta) {
        Cuenta cuenta = cuentaRepository.findByNumeroCuenta(numeroCuenta)
                .orElseThrow(() -> new RuntimeException("Cuenta no encontrada con número: " + numeroCuenta));

        List<Movimiento> movimientos = movimientoRepository.findByCuentaId(cuenta.getId())
                .stream()
                .sorted((a, b) -> b.getFecha().compareTo(a.getFecha()))
                .toList();

        if (movimientos.isEmpty()) return;

        Movimiento ultimo = movimientos.get(0);

        BigDecimal saldoActual = cuenta.getSaldoInicial();
        saldoActual = saldoActual.add(ultimo.getValor());

        cuenta.setSaldoInicial(saldoActual);
        cuentaRepository.save(cuenta);

        movimientoRepository.delete(ultimo);
    }

    public MovimientoDTO actualizarUltimoMovimiento(String numeroCuenta, MovimientoDTO dto) {
        Cuenta cuenta = cuentaRepository.findByNumeroCuenta(numeroCuenta)
                .orElseThrow(() -> new CuentaNoEncontradaException(numeroCuenta, false));

        List<Movimiento> movimientos = movimientoRepository.findByCuentaId(cuenta.getId())
                .stream()
                .sorted((a, b) -> b.getFecha().compareTo(a.getFecha()))
                .toList();

        if (movimientos.isEmpty()) throw new RuntimeException("No hay movimientos para editar");

        Movimiento ultimo = movimientos.get(0);
        if (dto.getTipoMovimiento() != null) ultimo.setTipoMovimiento(dto.getTipoMovimiento());
        if (dto.getValor() != null) ultimo.setValor(dto.getValor());

        BigDecimal saldoActual = movimientos.stream()
                .map(m -> m.getValor())
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        cuenta.setSaldoInicial(saldoActual);
        cuentaRepository.save(cuenta);

        Movimiento actualizado = movimientoRepository.save(ultimo);
        return movimientoMapper.toDTO(actualizado, numeroCuenta);
    }


    public List<Map<String, Object>> listarMovimientosPorIdentificacion(String identificacion) {
        Map<String, String> params = new HashMap<>();
        params.put("identificacion", identificacion);
        Map clienteResponse;

        try {
            clienteResponse = restTemplate.getForObject(CLIENTES_URL, Map.class, params);
        } catch (Exception e) {
            throw new CuentaNoEncontradaException(identificacion, true);
        }

        if (clienteResponse == null || clienteResponse.get("id") == null) {
            throw new CuentaNoEncontradaException(identificacion, true);
        }

        Long clienteId = ((Number) clienteResponse.get("id")).longValue();
        String nombreCliente = (String) clienteResponse.get("nombre");
        String identificacionCliente = (String) clienteResponse.get("identificacion");

        List<Cuenta> cuentas = cuentaRepository.findByClienteId(clienteId);

        return cuentas.stream().map(cuenta -> {
            Map<String, Object> cuentaData = new HashMap<>();
            cuentaData.put("numeroCuenta", cuenta.getNumeroCuenta());
            cuentaData.put("tipoCuenta", cuenta.getTipoCuenta());
            cuentaData.put("saldoInicial", cuenta.getSaldoInicial());
            cuentaData.put("estado", cuenta.getEstado());
            cuentaData.put("nombreCliente", nombreCliente);
            cuentaData.put("identificacion", identificacionCliente);

            List<MovimientoDTO> movimientos = movimientoRepository.findByCuentaId(cuenta.getId())
                    .stream()
                    .map(mov -> movimientoMapper.toDTO(mov, cuenta.getNumeroCuenta()))
                    .collect(Collectors.toList());

            cuentaData.put("movimientos", movimientos);

            return cuentaData;
        }).collect(Collectors.toList());
    }
}