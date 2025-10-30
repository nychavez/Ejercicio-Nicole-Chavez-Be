package com.nicole.banking.account.services;

import com.nicole.banking.account.dto.CuentaDTO;
import com.nicole.banking.account.entities.Cuenta;
import com.nicole.banking.account.entities.Movimiento;
import com.nicole.banking.account.exceptions.CuentaNoEncontradaException;
import com.nicole.banking.account.mapper.CuentaMapper;
import com.nicole.banking.account.repositories.CuentaRepository;
import com.nicole.banking.account.repositories.MovimientoRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class CuentaService {

    @Autowired
    private CuentaRepository cuentaRepository;

    @Autowired
    private MovimientoRepository movimientoRepository;

    @Autowired
    private RestTemplate restTemplate;

    @Autowired
    private CuentaMapper cuentaMapper;

    private static final String CLIENTES_URL = "http://localhost:8080/clientes/identificacion/{identificacion}";

    public CuentaDTO crearCuenta(CuentaDTO cuentaDTO, String identificacion) {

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

        String prefijo = cuentaDTO.getTipoCuenta().equalsIgnoreCase("AHORRO") ? "53" : "22";
        String numeroCuenta = prefijo + System.currentTimeMillis();

        Cuenta cuenta = cuentaMapper.toEntity(cuentaDTO);
        cuenta.setNumeroCuenta(numeroCuenta);
        cuenta.setClienteId(clienteId);
        cuenta.setEstado(cuentaDTO.getEstado() != null ? cuentaDTO.getEstado() : true);

        cuentaRepository.save(cuenta);

        Movimiento movimiento = new Movimiento();
        movimiento.setCuentaId(cuenta.getId());
        movimiento.setFecha(LocalDateTime.now());
        movimiento.setTipoMovimiento("DEPÓSITO");
        movimiento.setValor(cuenta.getSaldoInicial());
        movimiento.setSaldo(cuenta.getSaldoInicial());
        movimientoRepository.save(movimiento);

        CuentaDTO dto = cuentaMapper.toDTO(cuenta);
        dto.setNombreCliente(nombreCliente);
        dto.setIdentificacion(identificacionCliente);

        return dto;
    }

    public List<CuentaDTO> listarCuentas() {
        return cuentaRepository.findAll().stream()
                .map(cuenta -> {
                    CuentaDTO dto = cuentaMapper.toDTO(cuenta);

                    try {
                        String url = "http://localhost:8080/clientes/id/{id}";
                        Map<String, Object> clienteResponse = restTemplate.getForObject(url, Map.class, cuenta.getClienteId());

                        if (clienteResponse != null) {
                            dto.setNombreCliente((String) clienteResponse.get("nombre"));
                            dto.setIdentificacion((String) clienteResponse.get("identificacion"));
                        } else {
                            dto.setNombreCliente("No disponible");
                            dto.setIdentificacion("No disponible");
                        }

                    } catch (Exception e) {
                        dto.setNombreCliente("Error al consultar cliente");
                        dto.setIdentificacion("Error");
                    }

                    return dto;
                })
                .collect(Collectors.toList());
    }


    public List<CuentaDTO> listarPorCliente(String identificacion) {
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

        return cuentaRepository.findByClienteId(clienteId).stream()
                .map(cuenta -> {
                    CuentaDTO dto = cuentaMapper.toDTO(cuenta);
                    dto.setNombreCliente(nombreCliente);
                    dto.setIdentificacion(identificacionCliente);
                    return dto;
                })
                .collect(Collectors.toList());
    }


    public CuentaDTO obtenerCuentaPorNumero(String numeroCuenta) {
        Cuenta cuenta = cuentaRepository.findByNumeroCuenta(numeroCuenta)
                .orElseThrow(() -> new CuentaNoEncontradaException(numeroCuenta, false));

        CuentaDTO dto = cuentaMapper.toDTO(cuenta);

        try {
            String url = "http://localhost:8080/clientes/id/{id}";
            Map<String, Object> clienteResponse = restTemplate.getForObject(url, Map.class, cuenta.getClienteId());

            if (clienteResponse != null) {
                dto.setNombreCliente((String) clienteResponse.get("nombre"));
                dto.setIdentificacion((String) clienteResponse.get("identificacion"));
            } else {
                dto.setNombreCliente("No disponible");
                dto.setIdentificacion("No disponible");
            }

        } catch (Exception e) {
            dto.setNombreCliente("Error al consultar cliente");
            dto.setIdentificacion("Error");
        }

        return dto;
    }


    public CuentaDTO actualizarCuenta(String numeroCuenta, CuentaDTO cuentaDTO) {
        Cuenta cuenta = cuentaRepository.findByNumeroCuenta(numeroCuenta)
                .orElseThrow(() -> new CuentaNoEncontradaException(numeroCuenta, false));

        if (cuentaDTO.getTipoCuenta() != null)
            cuenta.setTipoCuenta(cuentaDTO.getTipoCuenta());

        if (cuentaDTO.getSaldoInicial() != null)
            cuenta.setSaldoInicial(cuentaDTO.getSaldoInicial());

        if (cuentaDTO.getEstado() != null)
            cuenta.setEstado(cuentaDTO.getEstado());

        Cuenta actualizada = cuentaRepository.save(cuenta);

        return cuentaMapper.toDTO(actualizada);
    }

    public void eliminarCuentaPorNumero(String numeroCuenta) {
        Cuenta cuenta = cuentaRepository.findByNumeroCuenta(numeroCuenta)
                .orElseThrow(() -> new CuentaNoEncontradaException(numeroCuenta, false));
        cuentaRepository.delete(cuenta);
    }

    public void eliminarPorClienteId(Long clienteId) {
        List<Cuenta> cuentas = cuentaRepository.findByClienteId(clienteId);
        cuentaRepository.deleteAll(cuentas);
    }


    public void eliminarCuentasPorCliente(Long clienteId) {
        List<Cuenta> cuentas = cuentaRepository.findByClienteId(clienteId);
        if (!cuentas.isEmpty()) {
            cuentaRepository.deleteAll(cuentas);
            System.out.println("Se eliminaron " + cuentas.size() + " cuentas del clienteId=" + clienteId);
        }
    }
}