package com.bankdp.cuenta.application.service;

import com.bankdp.cuenta.domain.Cuenta;
import com.bankdp.cuenta.dto.CuentaDTO;
import com.bankdp.cuenta.dto.CuentaResponseDTO;
import com.bankdp.cuenta.exception.BusinessValidationException;
import com.bankdp.cuenta.exception.CuentaNotFoundException;
import com.bankdp.cuenta.exception.DuplicateCuentaException;
import com.bankdp.cuenta.infrastructure.client.ClienteServiceClient;
import com.bankdp.cuenta.infrastructure.mapper.CuentaMapper;
import com.bankdp.cuenta.infrastructure.repository.CuentaRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

/**
 * Servicio de Aplicación para Cuenta
 */
@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class CuentaService {

    private final CuentaRepository cuentaRepository;
    private final CuentaMapper cuentaMapper;
    private final ClienteServiceClient clienteServiceClient;

    @Transactional(readOnly = true)
    public List<CuentaResponseDTO> obtenerTodas() {
        log.info("Obteniendo todas las cuentas");
        return cuentaRepository.findAll().stream()
                .map(cuentaMapper::toResponseDTO)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public CuentaResponseDTO obtenerPorId(Long id) {
        log.info("Obteniendo cuenta por ID: {}", id);
        Cuenta cuenta = cuentaRepository.findById(id)
                .orElseThrow(() -> new CuentaNotFoundException("Cuenta no encontrada con ID: " + id));
        return cuentaMapper.toResponseDTO(cuenta);
    }

    @Transactional(readOnly = true)
    public CuentaResponseDTO obtenerPorNumeroCuenta(String numeroCuenta) {
        log.info("Obteniendo cuenta por número: {}", numeroCuenta);
        Cuenta cuenta = cuentaRepository.findByNumeroCuenta(numeroCuenta)
                .orElseThrow(() -> new CuentaNotFoundException("Cuenta no encontrada: " + numeroCuenta));
        return cuentaMapper.toResponseDTO(cuenta);
    }

    @Transactional(readOnly = true)
    public List<CuentaResponseDTO> obtenerPorClienteId(String clienteId) {
        log.info("Obteniendo cuentas para cliente: {}", clienteId);
        return cuentaRepository.findByClienteId(clienteId).stream()
                .map(cuentaMapper::toResponseDTO)
                .collect(Collectors.toList());
    }

    public CuentaResponseDTO crear(CuentaDTO cuentaDTO) {
        log.info("Creando nueva cuenta: {}", cuentaDTO.getNumeroCuenta());

        // Validar que no exista el número de cuenta
        if (cuentaRepository.existsByNumeroCuenta(cuentaDTO.getNumeroCuenta())) {
            throw new DuplicateCuentaException("Ya existe una cuenta con número: " + cuentaDTO.getNumeroCuenta());
        }

        // Verificar que el cliente existe
        if (!clienteServiceClient.existeCliente(cuentaDTO.getClienteId())) {
            throw new BusinessValidationException("El cliente no existe: " + cuentaDTO.getClienteId());
        }

        // Mapear y guardar
        Cuenta cuenta = cuentaMapper.toEntity(cuentaDTO);
        cuenta.setSaldoActual(cuentaDTO.getSaldoInicial());
        cuenta.validate();

        Cuenta cuentaGuardada = cuentaRepository.save(cuenta);
        log.info("Cuenta creada exitosamente con ID: {}", cuentaGuardada.getId());

        return cuentaMapper.toResponseDTO(cuentaGuardada);
    }

    public CuentaResponseDTO actualizar(Long id, CuentaDTO cuentaDTO) {
        log.info("Actualizando cuenta ID: {}", id);

        Cuenta cuentaExistente = cuentaRepository.findById(id)
                .orElseThrow(() -> new CuentaNotFoundException("Cuenta no encontrada con ID: " + id));

        // Validar número de cuenta único si cambió
        if (!cuentaExistente.getNumeroCuenta().equals(cuentaDTO.getNumeroCuenta())) {
            if (cuentaRepository.existsByNumeroCuenta(cuentaDTO.getNumeroCuenta())) {
                throw new DuplicateCuentaException("Ya existe una cuenta con número: " + cuentaDTO.getNumeroCuenta());
            }
        }

        // Actualizar campos
        cuentaExistente.setNumeroCuenta(cuentaDTO.getNumeroCuenta());
        cuentaExistente.setTipoCuenta(cuentaDTO.getTipoCuenta());
        cuentaExistente.setEstado(cuentaDTO.getEstado());

        Cuenta cuentaActualizada = cuentaRepository.save(cuentaExistente);
        return cuentaMapper.toResponseDTO(cuentaActualizada);
    }

    public CuentaResponseDTO actualizarParcial(Long id, CuentaDTO cuentaDTO) {
        log.info("Actualizando parcialmente cuenta ID: {}", id);

        Cuenta cuentaExistente = cuentaRepository.findById(id)
                .orElseThrow(() -> new CuentaNotFoundException("Cuenta no encontrada con ID: " + id));

        if (cuentaDTO.getEstado() != null) {
            cuentaExistente.setEstado(cuentaDTO.getEstado());
        }
        if (cuentaDTO.getTipoCuenta() != null) {
            cuentaExistente.setTipoCuenta(cuentaDTO.getTipoCuenta());
        }

        Cuenta cuentaActualizada = cuentaRepository.save(cuentaExistente);
        return cuentaMapper.toResponseDTO(cuentaActualizada);
    }
}

