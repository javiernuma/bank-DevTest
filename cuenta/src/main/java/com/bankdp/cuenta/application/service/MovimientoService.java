package com.bankdp.cuenta.application.service;

import com.bankdp.cuenta.domain.Cuenta;
import com.bankdp.cuenta.domain.Movimiento;
import com.bankdp.cuenta.dto.MovimientoDTO;
import com.bankdp.cuenta.dto.MovimientoResponseDTO;
import com.bankdp.cuenta.exception.BusinessValidationException;
import com.bankdp.cuenta.exception.CuentaNotFoundException;
import com.bankdp.cuenta.exception.SaldoInsuficienteException;
import com.bankdp.cuenta.infrastructure.mapper.MovimientoMapper;
import com.bankdp.cuenta.infrastructure.repository.CuentaRepository;
import com.bankdp.cuenta.infrastructure.repository.MovimientoRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class MovimientoService {

    private final MovimientoRepository movimientoRepository;
    private final CuentaRepository cuentaRepository;
    private final MovimientoMapper movimientoMapper;

    /**
     * Obtiene todos los movimientos
     */
    @Transactional(readOnly = true)
    public List<MovimientoResponseDTO> obtenerTodos() {
        log.info("Obteniendo todos los movimientos");
        return movimientoRepository.findAll().stream()
                .map(movimientoMapper::toResponseDTO)
                .collect(Collectors.toList());
    }

    /**
     * Obtiene un movimiento por ID
     */
    @Transactional(readOnly = true)
    public MovimientoResponseDTO obtenerPorId(Long id) {
        log.info("Obteniendo movimiento por ID: {}", id);
        Movimiento movimiento = movimientoRepository.findById(id)
                .orElseThrow(() -> new BusinessValidationException("Movimiento no encontrado con ID: " + id));
        return movimientoMapper.toResponseDTO(movimiento);
    }

    /**
     * Obtiene movimientos por cuenta
     */
    @Transactional(readOnly = true)
    public List<MovimientoResponseDTO> obtenerPorCuenta(Long cuentaId) {
        log.info("Obteniendo movimientos para cuenta ID: {}", cuentaId);
        return movimientoRepository.findByCuentaId(cuentaId).stream()
                .map(movimientoMapper::toResponseDTO)
                .collect(Collectors.toList());
    }

    /**
     * Crea un nuevo movimiento
     * F2: Registra movimiento y actualiza saldo
     * F3: Valida saldo disponible
     */
    public MovimientoResponseDTO crear(MovimientoDTO movimientoDTO) {
        log.info("Creando nuevo movimiento para cuenta: {}", movimientoDTO.getNumeroCuenta());

        // Validar datos del movimiento
        validarMovimiento(movimientoDTO);

        // Buscar cuenta
        Cuenta cuenta = cuentaRepository.findByNumeroCuenta(movimientoDTO.getNumeroCuenta())
                .orElseThrow(() -> new CuentaNotFoundException(
                        "Cuenta no encontrada con número: " + movimientoDTO.getNumeroCuenta()));

        // Validar que la cuenta esté activa
        if (!cuenta.estaActiva()) {
            throw new BusinessValidationException("La cuenta no está activa");
        }

        // Determinar si es depósito o retiro
        BigDecimal valorMovimiento = movimientoDTO.getValor();
        String tipoMovimiento = movimientoDTO.getTipoMovimiento();

        // Validar y ejecutar el movimiento
        BigDecimal nuevoSaldo;
        if ("Retiro".equals(tipoMovimiento)) {
            // F3: Validar saldo disponible
            if (!cuenta.tieneSaldoDisponible(valorMovimiento)) {
                log.warn("Saldo insuficiente en cuenta: {}. Saldo actual: {}, Retiro solicitado: {}",
                        cuenta.getNumeroCuenta(), cuenta.getSaldoActual(), valorMovimiento);
                throw new SaldoInsuficienteException("Saldo no disponible");
            }
            cuenta.retirar(valorMovimiento);
            valorMovimiento = valorMovimiento.negate(); // Valor negativo para retiros
            nuevoSaldo = cuenta.getSaldoActual();
        } else if ("Deposito".equals(tipoMovimiento)) {
            cuenta.depositar(valorMovimiento);
            nuevoSaldo = cuenta.getSaldoActual();
        } else {
            throw new BusinessValidationException(
                    "Tipo de movimiento inválido. Debe ser 'Deposito' o 'Retiro'");
        }

        // Crear y guardar el movimiento
        Movimiento movimiento = Movimiento.builder()
                .fecha(LocalDateTime.now())
                .tipoMovimiento(tipoMovimiento)
                .valor(valorMovimiento)
                .saldo(nuevoSaldo)
                .cuenta(cuenta)
                .build();

        movimiento.validate();

        // Guardar cuenta actualizada y movimiento
        cuentaRepository.save(cuenta);
        Movimiento movimientoGuardado = movimientoRepository.save(movimiento);

        log.info("Movimiento creado exitosamente. ID: {}, Nuevo saldo: {}",
                movimientoGuardado.getId(), nuevoSaldo);

        return movimientoMapper.toResponseDTO(movimientoGuardado);
    }

    /**
     * Actualiza un movimiento (uso limitado por reglas de negocio)
     */
    public MovimientoResponseDTO actualizar(Long id, MovimientoDTO movimientoDTO) {
        log.info("Actualizando movimiento ID: {}", id);

        Movimiento movimientoExistente = movimientoRepository.findById(id)
                .orElseThrow(() -> new BusinessValidationException("Movimiento no encontrado con ID: " + id));

        // Recalcular saldos si es necesario
        // Nota: Esta operación debe ser muy cuidadosa en producción
        log.warn("Actualización de movimientos debe manejarse con cuidado");

        Movimiento movimientoActualizado = movimientoRepository.save(movimientoExistente);
        return movimientoMapper.toResponseDTO(movimientoActualizado);
    }

    /**
     * Obtiene movimientos por rango de fechas
     */
    @Transactional(readOnly = true)
    public List<MovimientoResponseDTO> obtenerPorFechas(LocalDateTime fechaInicio, LocalDateTime fechaFin) {
        log.info("Obteniendo movimientos entre {} y {}", fechaInicio, fechaFin);
        return movimientoRepository.findByFechaBetween(fechaInicio, fechaFin).stream()
                .map(movimientoMapper::toResponseDTO)
                .collect(Collectors.toList());
    }

    /**
     * Obtiene movimientos por cuenta y rango de fechas
     */
    @Transactional(readOnly = true)
    public List<MovimientoResponseDTO> obtenerPorCuentaYFechas(
            Long cuentaId, LocalDateTime fechaInicio, LocalDateTime fechaFin) {
        log.info("Obteniendo movimientos para cuenta {} entre {} y {}",
                cuentaId, fechaInicio, fechaFin);
        return movimientoRepository.findByCuentaIdAndFechaBetween(cuentaId, fechaInicio, fechaFin).stream()
                .map(movimientoMapper::toResponseDTO)
                .collect(Collectors.toList());
    }

    /**
     * Valida los datos del movimiento
     */
    private void validarMovimiento(MovimientoDTO movimientoDTO) {
        if (movimientoDTO.getValor() == null) {
            throw new BusinessValidationException("El valor del movimiento es obligatorio");
        }

        if (movimientoDTO.getValor().compareTo(BigDecimal.ZERO) <= 0) {
            throw new BusinessValidationException("El valor del movimiento debe ser mayor a cero");
        }

        if (movimientoDTO.getTipoMovimiento() == null || movimientoDTO.getTipoMovimiento().trim().isEmpty()) {
            throw new BusinessValidationException("El tipo de movimiento es obligatorio");
        }

        if (!movimientoDTO.getTipoMovimiento().equals("Deposito") &&
                !movimientoDTO.getTipoMovimiento().equals("Retiro")) {
            throw new BusinessValidationException(
                    "El tipo de movimiento debe ser 'Deposito' o 'Retiro'");
        }

        if (movimientoDTO.getNumeroCuenta() == null || movimientoDTO.getNumeroCuenta().trim().isEmpty()) {
            throw new BusinessValidationException("El número de cuenta es obligatorio");
        }
    }
}