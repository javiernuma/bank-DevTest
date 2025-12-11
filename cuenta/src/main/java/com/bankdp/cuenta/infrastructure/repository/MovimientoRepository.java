package com.bankdp.cuenta.infrastructure.repository;

import com.bankdp.cuenta.domain.Movimiento;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Repository para Movimiento
 */
@Repository
public interface MovimientoRepository extends JpaRepository<Movimiento, Long> {

    List<Movimiento> findByCuentaId(Long cuentaId);

    List<Movimiento> findByFechaBetween(LocalDateTime fechaInicio, LocalDateTime fechaFin);

    List<Movimiento> findByCuentaIdAndFechaBetween(
            Long cuentaId, LocalDateTime fechaInicio, LocalDateTime fechaFin);

    List<Movimiento> findByCuentaIdOrderByFechaDesc(Long cuentaId);
}