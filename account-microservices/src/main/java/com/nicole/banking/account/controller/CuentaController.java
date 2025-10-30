package com.nicole.banking.account.controller;

import com.nicole.banking.account.dto.CuentaDTO;
import com.nicole.banking.account.services.CuentaService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/cuentas")
public class CuentaController {

    @Autowired
    private CuentaService cuentaService;

    @PostMapping("/{identificacion}")
    public ResponseEntity<CuentaDTO> crearCuenta(
            @PathVariable String identificacion,
            @RequestBody CuentaDTO cuentaDTO) {
        return ResponseEntity.ok(cuentaService.crearCuenta(cuentaDTO, identificacion));
    }

    @GetMapping
    public ResponseEntity<List<CuentaDTO>> listarCuentas() {
        return ResponseEntity.ok(cuentaService.listarCuentas());
    }

    @GetMapping("/cliente/{identificacion}")
    public ResponseEntity<List<CuentaDTO>> listarPorCliente(@PathVariable String identificacion) {
        return ResponseEntity.ok(cuentaService.listarPorCliente(identificacion));
    }

    @GetMapping("/{numeroCuenta}")
    public ResponseEntity<CuentaDTO> obtenerCuentaPorNumero(@PathVariable String numeroCuenta) {
        return ResponseEntity.ok(cuentaService.obtenerCuentaPorNumero(numeroCuenta));
    }

    @PutMapping("/{numeroCuenta}")
    public ResponseEntity<CuentaDTO> actualizarCuenta(
            @PathVariable String numeroCuenta,
            @Valid @RequestBody CuentaDTO cuentaDTO) {
        return ResponseEntity.ok(cuentaService.actualizarCuenta(numeroCuenta, cuentaDTO));
    }

    @DeleteMapping("/{numeroCuenta}")
    public ResponseEntity<String> eliminarCuentaPorNumero(@PathVariable String numeroCuenta) {
        cuentaService.eliminarCuentaPorNumero(numeroCuenta);
        return ResponseEntity.ok("Cuenta eliminada correctamente");
    }
}