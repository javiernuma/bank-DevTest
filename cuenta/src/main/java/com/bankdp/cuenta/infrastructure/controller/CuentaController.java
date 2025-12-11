package com.bankdp.cuenta.infrastructure.controller;

import com.bankdp.cuenta.application.service.CuentaService;
import com.bankdp.cuenta.dto.CuentaDTO;
import com.bankdp.cuenta.dto.CuentaResponseDTO;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * Controlador REST para Cuenta
 */
@RestController
@RequestMapping("/api/cuentas")
@RequiredArgsConstructor
@Slf4j
@CrossOrigin(origins = "*")
public class CuentaController {

    private final CuentaService cuentaService;

    @GetMapping
    public ResponseEntity<List<CuentaResponseDTO>> obtenerTodas() {
        log.info("GET /api/cuentas - Obteniendo todas las cuentas");
        List<CuentaResponseDTO> cuentas = cuentaService.obtenerTodas();
        return ResponseEntity.ok(cuentas);
    }

    @GetMapping("/{id}")
    public ResponseEntity<CuentaResponseDTO> obtenerPorId(@PathVariable Long id) {
        log.info("GET /api/cuentas/{} - Obteniendo cuenta por ID", id);
        CuentaResponseDTO cuenta = cuentaService.obtenerPorId(id);
        return ResponseEntity.ok(cuenta);
    }

    @GetMapping("/numero/{numeroCuenta}")
    public ResponseEntity<CuentaResponseDTO> obtenerPorNumero(@PathVariable String numeroCuenta) {
        log.info("GET /api/cuentas/numero/{} - Obteniendo cuenta por número", numeroCuenta);
        CuentaResponseDTO cuenta = cuentaService.obtenerPorNumeroCuenta(numeroCuenta);
        return ResponseEntity.ok(cuenta);
    }

    @GetMapping("/cliente/{clienteId}")
    public ResponseEntity<List<CuentaResponseDTO>> obtenerPorCliente(@PathVariable String clienteId) {
        log.info("GET /api/cuentas/cliente/{} - Obteniendo cuentas por cliente", clienteId);
        List<CuentaResponseDTO> cuentas = cuentaService.obtenerPorClienteId(clienteId);
        return ResponseEntity.ok(cuentas);
    }

    @PostMapping
    public ResponseEntity<CuentaResponseDTO> crear(@Valid @RequestBody CuentaDTO cuentaDTO) {
        log.info("POST /api/cuentas - Creando nueva cuenta: {}", cuentaDTO.getNumeroCuenta());
        CuentaResponseDTO cuentaCreada = cuentaService.crear(cuentaDTO);
        return ResponseEntity.status(HttpStatus.CREATED).body(cuentaCreada);
    }

    @PutMapping("/{id}")
    public ResponseEntity<CuentaResponseDTO> actualizar(
            @PathVariable Long id,
            @Valid @RequestBody CuentaDTO cuentaDTO) {
        log.info("PUT /api/cuentas/{} - Actualizando cuenta", id);
        CuentaResponseDTO cuentaActualizada = cuentaService.actualizar(id, cuentaDTO);
        return ResponseEntity.ok(cuentaActualizada);
    }

    @PatchMapping("/{id}")
    public ResponseEntity<CuentaResponseDTO> actualizarParcial(
            @PathVariable Long id,
            @RequestBody CuentaDTO cuentaDTO) {
        log.info("PATCH /api/cuentas/{} - Actualizando parcialmente cuenta", id);
        CuentaResponseDTO cuentaActualizada = cuentaService.actualizarParcial(id, cuentaDTO);
        return ResponseEntity.ok(cuentaActualizada);
    }
}
