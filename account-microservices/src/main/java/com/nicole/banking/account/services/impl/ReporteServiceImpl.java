package com.nicole.banking.account.services.impl;

import com.nicole.banking.account.dto.*;
import com.nicole.banking.account.entities.Cuenta;
import com.nicole.banking.account.mapper.MovimientoMapper;
import com.nicole.banking.account.repositories.CuentaRepository;
import com.nicole.banking.account.repositories.MovimientoRepository;
import com.nicole.banking.account.services.CuentaService;
import com.nicole.banking.account.services.ReporteService;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class ReporteServiceImpl implements ReporteService {

    private final CuentaService cuentaService;
    private final CuentaRepository cuentaRepository;
    private final MovimientoRepository movimientoRepository;
    private final MovimientoMapper movimientoMapper;

    public ReporteServiceImpl(CuentaService cuentaService,
                              CuentaRepository cuentaRepository,
                              MovimientoRepository movimientoRepository,
                              MovimientoMapper movimientoMapper) {
        this.cuentaService = cuentaService;
        this.cuentaRepository = cuentaRepository;
        this.movimientoRepository = movimientoRepository;
        this.movimientoMapper = movimientoMapper;
    }

    @Override
    public ReporteDTO generarReporte(String identificacion, LocalDate fechaDesde, LocalDate fechaHasta) {

        LocalDateTime desde = fechaDesde.atStartOfDay();
        LocalDateTime hasta = fechaHasta.atTime(LocalTime.MAX);

        String CLIENTES_URL = "http://localhost:8080/clientes/identificacion/{identificacion}";
        Map<String, String> params = Map.of("identificacion", identificacion);
        Map clienteResponse;
        try {
            clienteResponse = new RestTemplate().getForObject(CLIENTES_URL, Map.class, params);
        } catch (Exception e) {
            throw new RuntimeException("Cliente no encontrado: " + identificacion);
        }

        if (clienteResponse == null || clienteResponse.get("id") == null) {
            throw new RuntimeException("Cliente no encontrado: " + identificacion);
        }

        String nombreCliente = (String) clienteResponse.get("nombre");
        String identificacionCliente = (String) clienteResponse.get("identificacion");

        List<CuentaDTO> cuentasDTO = cuentaService.listarPorCliente(identificacion);

        List<CuentaReporteDTO> cuentasReporte = cuentasDTO.stream().map(cuentaDTO -> {

            Cuenta cuentaEntity = cuentaRepository.findByNumeroCuenta(cuentaDTO.getNumeroCuenta())
                    .orElseThrow(() -> new RuntimeException("Cuenta no encontrada: " + cuentaDTO.getNumeroCuenta()));

            List<MovimientoReporteDTO> movimientosReporte = movimientoRepository
                    .findByCuentaId(cuentaEntity.getId()).stream()
                    .filter(m -> !m.getFecha().isBefore(desde) && !m.getFecha().isAfter(hasta))
                    .map(movimientoMapper::toDTO)
                    .sorted((m1, m2) -> m2.getFecha().compareTo(m1.getFecha()))
                    .collect(Collectors.toList());

            BigDecimal saldoActual = movimientosReporte.isEmpty()
                    ? cuentaDTO.getSaldoInicial()
                    : movimientosReporte.get(0).getSaldo();

            CuentaReporteDTO cr = new CuentaReporteDTO();
            cr.setNumeroCuenta(cuentaDTO.getNumeroCuenta());
            cr.setTipoCuenta(cuentaDTO.getTipoCuenta());
            cr.setSaldoActual(saldoActual);
            cr.setMovimientos(movimientosReporte);
            cr.setNombreCliente(nombreCliente);
            cr.setIdentificacionCliente(identificacionCliente);

            return cr;
        }).collect(Collectors.toList());

        ReporteDTO reporte = new ReporteDTO();
        reporte.setIdentificacion(identificacion);
        reporte.setNombreCliente(nombreCliente);
        reporte.setCuentas(cuentasReporte);

        return reporte;
    }
}
