package com.bankdp.cuenta.application.service;

import com.bankdp.cuenta.domain.Cuenta;
import com.bankdp.cuenta.domain.Movimiento;
import com.bankdp.cuenta.dto.CuentaReporteDTO;
import com.bankdp.cuenta.dto.MovimientoReporteDTO;
import com.bankdp.cuenta.dto.ReporteDTO;
import com.bankdp.cuenta.exception.BusinessValidationException;
import com.bankdp.cuenta.infrastructure.client.ClienteServiceClient;
import com.bankdp.cuenta.infrastructure.repository.CuentaRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
@Transactional(readOnly = true)
public class ReporteService {

    private final CuentaRepository cuentaRepository;
    private final ClienteServiceClient clienteServiceClient;
    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd");

    /**
     * Genera reporte de estado de cuenta por cliente y rango de fechas
     * F4: Reporte con cuentas, saldos y movimientos
     */
    public ReporteDTO generarReporteEstadoCuenta(String fechaInicio, String fechaFin, String clienteId) {
        log.info("Generando reporte para cliente: {} desde {} hasta {}",
                clienteId, fechaInicio, fechaFin);

        // Validar parámetros
        validarParametros(fechaInicio, fechaFin, clienteId);

        // Parsear fechas
        LocalDateTime fechaInicioDateTime = parsearFecha(fechaInicio, true);
        LocalDateTime fechaFinDateTime = parsearFecha(fechaFin, false);

        // Validar rango de fechas
        if (fechaInicioDateTime.isAfter(fechaFinDateTime)) {
            throw new BusinessValidationException(
                    "La fecha de inicio no puede ser posterior a la fecha de fin");
        }

        // Obtener información del cliente desde Cliente Service
        Map<String, Object> clienteInfo = obtenerInformacionCliente(clienteId);

        // Obtener cuentas del cliente
        List<Cuenta> cuentas = cuentaRepository.findByClienteId(clienteId);

        if (cuentas.isEmpty()) {
            log.warn("No se encontraron cuentas para el cliente: {}", clienteId);
        }

        // Construir DTOs de cuentas con sus movimientos filtrados
        List<CuentaReporteDTO> cuentasReporte = cuentas.stream()
                .map(cuenta -> construirCuentaReporte(cuenta, fechaInicioDateTime, fechaFinDateTime))
                .collect(Collectors.toList());

        // Construir reporte completo
        return ReporteDTO.builder()
                .cliente(clienteInfo.getOrDefault("nombre", "Desconocido").toString())
                .clienteId(clienteId)
                .fechaInicio(fechaInicio)
                .fechaFin(fechaFin)
                .cuentas(cuentasReporte)
                .build();
    }

    /**
     * Construye el DTO de una cuenta con sus movimientos
     */
    private CuentaReporteDTO construirCuentaReporte(
            Cuenta cuenta, LocalDateTime fechaInicio, LocalDateTime fechaFin) {

        // Filtrar movimientos por rango de fechas
        List<Movimiento> movimientosFiltrados = cuenta.getMovimientos().stream()
                .filter(m -> !m.getFecha().isBefore(fechaInicio) && !m.getFecha().isAfter(fechaFin))
                .sorted((m1, m2) -> m2.getFecha().compareTo(m1.getFecha())) // Más recientes primero
                .toList();

        // Construir DTOs de movimientos
        List<MovimientoReporteDTO> movimientosReporte = movimientosFiltrados.stream()
                .map(this::construirMovimientoReporte)
                .collect(Collectors.toList());

        return CuentaReporteDTO.builder()
                .numeroCuenta(cuenta.getNumeroCuenta())
                .tipo(cuenta.getTipoCuenta())
                .saldoInicial(cuenta.getSaldoInicial())
                .estado(cuenta.getEstado())
                .movimientos(movimientosReporte)
                .saldoDisponible(cuenta.getSaldoActual())
                .build();
    }

    /**
     * Construye el DTO de un movimiento
     */
    private MovimientoReporteDTO construirMovimientoReporte(Movimiento movimiento) {
        return MovimientoReporteDTO.builder()
                .fecha(movimiento.getFecha())
                .tipoMovimiento(movimiento.getTipoMovimiento())
                .valor(movimiento.getValor())
                .saldo(movimiento.getSaldo())
                .build();
    }

    /**
     * Obtiene información del cliente desde Cliente Service
     */
    private Map<String, Object> obtenerInformacionCliente(String clienteId) {
        try {
            return clienteServiceClient.obtenerClientePorClienteId(clienteId);
        } catch (Exception e) {
            log.error("Error al obtener información del cliente: {}", clienteId, e);
            throw new BusinessValidationException(
                    "No se pudo obtener información del cliente: " + clienteId);
        }
    }

    /**
     * Parsea una fecha en formato String a LocalDateTime
     */
    private LocalDateTime parsearFecha(String fecha, boolean inicioDelDia) {
        try {
            LocalDate localDate = LocalDate.parse(fecha, DATE_FORMATTER);
            return inicioDelDia
                    ? localDate.atStartOfDay()
                    : localDate.atTime(LocalTime.MAX);
        } catch (Exception e) {
            throw new BusinessValidationException(
                    "Formato de fecha inválido. Use el formato: yyyy-MM-dd. Ejemplo: 2024-02-10");
        }
    }

    /**
     * Valida los parámetros del reporte
     */
    private void validarParametros(String fechaInicio, String fechaFin, String clienteId) {
        if (fechaInicio == null || fechaInicio.trim().isEmpty()) {
            throw new BusinessValidationException("La fecha de inicio es obligatoria");
        }
        if (fechaFin == null || fechaFin.trim().isEmpty()) {
            throw new BusinessValidationException("La fecha de fin es obligatoria");
        }
        if (clienteId == null || clienteId.trim().isEmpty()) {
            throw new BusinessValidationException("El clienteId es obligatorio");
        }
    }

    /**
     * Genera reporte simplificado por número de cuenta
     */
    public CuentaReporteDTO generarReportePorCuenta(
            String numeroCuenta, String fechaInicio, String fechaFin) {

        log.info("Generando reporte para cuenta: {} desde {} hasta {}",
                numeroCuenta, fechaInicio, fechaFin);

        LocalDateTime fechaInicioDateTime = parsearFecha(fechaInicio, true);
        LocalDateTime fechaFinDateTime = parsearFecha(fechaFin, false);

        Cuenta cuenta = cuentaRepository.findByNumeroCuenta(numeroCuenta)
                .orElseThrow(() -> new BusinessValidationException(
                        "Cuenta no encontrada con número: " + numeroCuenta));

        return construirCuentaReporte(cuenta, fechaInicioDateTime, fechaFinDateTime);
    }
}
