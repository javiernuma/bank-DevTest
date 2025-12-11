package com.bankdp.cuenta.infrastructure.controller;

import com.bankdp.cuenta.application.service.ReporteService;
import com.bankdp.cuenta.dto.CuentaReporteDTO;
import com.bankdp.cuenta.dto.ReporteDTO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/reportes")
@RequiredArgsConstructor
@Slf4j
@CrossOrigin(origins = "*")
public class ReporteController {

    private final ReporteService reporteService;

    /**
     * Genera reporte de estado de cuenta
     * Endpoint: GET /api/reportes?fechaInicio=YYYY-MM-DD&fechaFin=YYYY-MM-DD&clienteId=CLIXX
     */
    @GetMapping
    public ResponseEntity<ReporteDTO> generarReporte(
            @RequestParam String fechaInicio,
            @RequestParam String fechaFin,
            @RequestParam String clienteId) {

        log.info("GET /api/reportes - Generando reporte para cliente: {}, desde: {} hasta: {}",
                clienteId, fechaInicio, fechaFin);

        ReporteDTO reporte = reporteService.generarReporteEstadoCuenta(fechaInicio, fechaFin, clienteId);
        return ResponseEntity.ok(reporte);
    }

    /**
     * Genera reporte por número de cuenta
     */
    @GetMapping("/cuenta/{numeroCuenta}")
    public ResponseEntity<CuentaReporteDTO> generarReportePorCuenta(
            @PathVariable String numeroCuenta,
            @RequestParam String fechaInicio,
            @RequestParam String fechaFin) {

        log.info("GET /api/reportes/cuenta/{} - Generando reporte desde: {} hasta: {}",
                numeroCuenta, fechaInicio, fechaFin);

        CuentaReporteDTO reporte =
                reporteService.generarReportePorCuenta(numeroCuenta, fechaInicio, fechaFin);
        return ResponseEntity.ok(reporte);
    }
}
