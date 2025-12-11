package com.bankdp.cuenta.infrastructure.controller;

import com.bankdp.cuenta.application.service.MovimientoService;
import com.bankdp.cuenta.dto.MovimientoDTO;
import com.bankdp.cuenta.dto.MovimientoResponseDTO;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/movimientos")
@RequiredArgsConstructor
@Slf4j
@CrossOrigin(origins = "*")
public class MovimientoController {

    private final MovimientoService movimientoService;

    @GetMapping
    public ResponseEntity<List<MovimientoResponseDTO>> obtenerTodos() {
        log.info("GET /api/movimientos - Obteniendo todos los movimientos");
        List<MovimientoResponseDTO> movimientos = movimientoService.obtenerTodos();
        return ResponseEntity.ok(movimientos);
    }

    @GetMapping("/{id}")
    public ResponseEntity<MovimientoResponseDTO> obtenerPorId(@PathVariable Long id) {
        log.info("GET /api/movimientos/{} - Obteniendo movimiento por ID", id);
        MovimientoResponseDTO movimiento = movimientoService.obtenerPorId(id);
        return ResponseEntity.ok(movimiento);
    }

    @GetMapping("/cuenta/{cuentaId}")
    public ResponseEntity<List<MovimientoResponseDTO>> obtenerPorCuenta(@PathVariable Long cuentaId) {
        log.info("GET /api/movimientos/cuenta/{} - Obteniendo movimientos por cuenta", cuentaId);
        List<MovimientoResponseDTO> movimientos = movimientoService.obtenerPorCuenta(cuentaId);
        return ResponseEntity.ok(movimientos);
    }

    @PostMapping
    public ResponseEntity<MovimientoResponseDTO> crear(@Valid @RequestBody MovimientoDTO movimientoDTO) {
        log.info("POST /api/movimientos - Creando nuevo movimiento");
        MovimientoResponseDTO movimientoCreado = movimientoService.crear(movimientoDTO);
        return ResponseEntity.status(HttpStatus.CREATED).body(movimientoCreado);
    }

    @PutMapping("/{id}")
    public ResponseEntity<MovimientoResponseDTO> actualizar(
            @PathVariable Long id,
            @Valid @RequestBody MovimientoDTO movimientoDTO) {
        log.info("PUT /api/movimientos/{} - Actualizando movimiento", id);
        MovimientoResponseDTO movimientoActualizado = movimientoService.actualizar(id, movimientoDTO);
        return ResponseEntity.ok(movimientoActualizado);
    }
}
