package com.nicole.banking.account.controller;

import com.nicole.banking.account.dto.MovimientoDTO;
import com.nicole.banking.account.services.MovimientoService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/movimientos")
public class MovimientoController {

    private final MovimientoService movimientoService;

    public MovimientoController(MovimientoService movimientoService) {
        this.movimientoService = movimientoService;
    }

    @PostMapping
    public ResponseEntity<MovimientoDTO> crearMovimiento(@RequestBody @Valid MovimientoDTO dto) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(movimientoService.crearMovimiento(dto));
    }

    @GetMapping("/{numeroCuenta}")
    public ResponseEntity<List<MovimientoDTO>> listarMovimientos(@PathVariable String numeroCuenta) {
        return ResponseEntity.ok(movimientoService.listarMovimientos(numeroCuenta));
    }

    @DeleteMapping("/cuenta/{numeroCuenta}/todos")
    public ResponseEntity<Map<String, Object>> eliminarTodos(@PathVariable String numeroCuenta) {
        movimientoService.eliminarTodosMovimientos(numeroCuenta);

        Map<String, Object> response = new HashMap<>();
        response.put("timestamp", LocalDateTime.now());
        response.put("mensaje", "Todos los movimientos eliminados de la cuenta " + numeroCuenta);
        response.put("cuenta", numeroCuenta);
        response.put("status", 200);

        return ResponseEntity.ok(response);
    }

    @DeleteMapping("/cuenta/{numeroCuenta}/ultimo")
    public ResponseEntity<Map<String, Object>> eliminarUltimo(@PathVariable String numeroCuenta) {
        movimientoService.eliminarUltimoMovimiento(numeroCuenta);

        Map<String, Object> response = new HashMap<>();
        response.put("timestamp", LocalDateTime.now());
        response.put("mensaje", "Último movimiento eliminado correctamente");
        response.put("cuenta", numeroCuenta);
        response.put("status", 200);

        return ResponseEntity.ok(response);
    }

    @PutMapping("/cuenta/{numeroCuenta}/ultimo")
    public ResponseEntity<MovimientoDTO> actualizarUltimo(
            @PathVariable String numeroCuenta,
            @Valid @RequestBody MovimientoDTO dto) {

        return ResponseEntity.ok(movimientoService.actualizarUltimoMovimiento(numeroCuenta, dto));
    }

    @GetMapping("/cliente/{identificacion}")
    public ResponseEntity<List<Map<String, Object>>> listarPorIdentificacion(@PathVariable String identificacion) {
        return ResponseEntity.ok(movimientoService.listarMovimientosPorIdentificacion(identificacion));
    }

}