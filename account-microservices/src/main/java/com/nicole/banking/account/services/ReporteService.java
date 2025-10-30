package com.nicole.banking.account.services;

import com.nicole.banking.account.dto.ReporteDTO;
import java.time.LocalDate;

public interface ReporteService {
    ReporteDTO generarReporte(String identificacion, LocalDate fechaDesde, LocalDate fechaHasta);
}