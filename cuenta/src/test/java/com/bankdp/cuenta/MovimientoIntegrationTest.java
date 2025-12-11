package com.bankdp.cuenta;

import com.bankdp.cuenta.application.service.MovimientoService;
import com.bankdp.cuenta.domain.Cuenta;
import com.bankdp.cuenta.domain.Movimiento;
import com.bankdp.cuenta.dto.MovimientoDTO;
import com.bankdp.cuenta.dto.MovimientoResponseDTO;
import com.bankdp.cuenta.exception.SaldoInsuficienteException;
import com.bankdp.cuenta.infrastructure.repository.CuentaRepository;
import com.bankdp.cuenta.infrastructure.repository.MovimientoRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

@SpringBootTest
@ActiveProfiles("test")
@Transactional
@DisplayName("Pruebas de Integración de Movimientos")
class MovimientoIntegrationTest {

    @Autowired
    private MovimientoService movimientoService;

    @Autowired
    private CuentaRepository cuentaRepository;

    @Autowired
    private MovimientoRepository movimientoRepository;

    private Cuenta cuentaTest;

    @BeforeEach
    void setUp() {
        // Limpiar datos
        movimientoRepository.deleteAll();
        cuentaRepository.deleteAll();

        // Crear cuenta de prueba
        cuentaTest = Cuenta.builder()
                .numeroCuenta("123456")
                .tipoCuenta("Ahorros")
                .saldoInicial(new BigDecimal("1000.00"))
                .saldoActual(new BigDecimal("1000.00"))
                .estado(true)
                .clienteId("CLI001")
                .build();
        cuentaTest = cuentaRepository.save(cuentaTest);
    }

    @Test
    @DisplayName("Debe registrar un depósito correctamente")
    void debeRegistrarDepositoCorrectamente() {
        // Arrange
        MovimientoDTO movimientoDTO = MovimientoDTO.builder()
                .numeroCuenta("123456")
                .tipoMovimiento("Deposito")
                .valor(new BigDecimal("500.00"))
                .build();

        // Act
        MovimientoResponseDTO resultado = movimientoService.crear(movimientoDTO);

        // Assert
        assertNotNull(resultado);
        assertEquals("Deposito", resultado.getTipoMovimiento());
        assertEquals(new BigDecimal("500.00"), resultado.getValor());
        assertEquals(new BigDecimal("1500.00"), resultado.getSaldo());

        // Verificar que la cuenta se actualizó
        Cuenta cuentaActualizada = cuentaRepository.findById(cuentaTest.getId()).orElseThrow();
        assertEquals(new BigDecimal("1500.00"), cuentaActualizada.getSaldoActual());
    }

    @Test
    @DisplayName("Debe registrar un retiro correctamente")
    void debeRegistrarRetiroCorrectamente() {
        // Arrange
        MovimientoDTO movimientoDTO = MovimientoDTO.builder()
                .numeroCuenta("123456")
                .tipoMovimiento("Retiro")
                .valor(new BigDecimal("300.00"))
                .build();

        // Act
        MovimientoResponseDTO resultado = movimientoService.crear(movimientoDTO);

        // Assert
        assertNotNull(resultado);
        assertEquals("Retiro", resultado.getTipoMovimiento());
        assertTrue(resultado.getValor().compareTo(BigDecimal.ZERO) < 0); // Valor negativo
        assertEquals(new BigDecimal("700.00"), resultado.getSaldo());

        // Verificar que la cuenta se actualizó
        Cuenta cuentaActualizada = cuentaRepository.findById(cuentaTest.getId()).orElseThrow();
        assertEquals(new BigDecimal("700.00"), cuentaActualizada.getSaldoActual());
    }

    @Test
    @DisplayName("Debe lanzar excepción cuando saldo es insuficiente")
    void debeLanzarExcepcionCuandoSaldoEsInsuficiente() {
        // Arrange
        MovimientoDTO movimientoDTO = MovimientoDTO.builder()
                .numeroCuenta("123456")
                .tipoMovimiento("Retiro")
                .valor(new BigDecimal("5000.00")) // Más del saldo disponible
                .build();

        // Act & Assert
        SaldoInsuficienteException exception = assertThrows(
                SaldoInsuficienteException.class,
                () -> movimientoService.crear(movimientoDTO)
        );

        assertEquals("Saldo no disponible", exception.getMessage());

        // Verificar que el saldo no cambió
        Cuenta cuentaActualizada = cuentaRepository.findById(cuentaTest.getId()).orElseThrow();
        assertEquals(new BigDecimal("1000.00"), cuentaActualizada.getSaldoActual());
    }

    @Test
    @DisplayName("Debe manejar múltiples movimientos consecutivos")
    void debeManarMultiplesMovimientosConsecutivos() {
        // Depósito 1
        MovimientoDTO deposito1 = MovimientoDTO.builder()
                .numeroCuenta("123456")
                .tipoMovimiento("Deposito")
                .valor(new BigDecimal("200.00"))
                .build();
        movimientoService.crear(deposito1);

        // Retiro 1
        MovimientoDTO retiro1 = MovimientoDTO.builder()
                .numeroCuenta("123456")
                .tipoMovimiento("Retiro")
                .valor(new BigDecimal("150.00"))
                .build();
        movimientoService.crear(retiro1);

        // Depósito 2
        MovimientoDTO deposito2 = MovimientoDTO.builder()
                .numeroCuenta("123456")
                .tipoMovimiento("Deposito")
                .valor(new BigDecimal("300.00"))
                .build();
        MovimientoResponseDTO resultado = movimientoService.crear(deposito2);

        // Saldo esperado: 1000 + 200 - 150 + 300 = 1350
        assertEquals(new BigDecimal("1350.00"), resultado.getSaldo());

        // Verificar cuenta
        Cuenta cuentaActualizada = cuentaRepository.findById(cuentaTest.getId()).orElseThrow();
        assertEquals(new BigDecimal("1350.00"), cuentaActualizada.getSaldoActual());
    }

    @Test
    @DisplayName("Debe registrar correctamente los movimientos en la base de datos")
    void debeRegistrarMovimientosEnBaseDatos() {
        // Crear varios movimientos
        movimientoService.crear(MovimientoDTO.builder()
                .numeroCuenta("123456")
                .tipoMovimiento("Deposito")
                .valor(new BigDecimal("100.00"))
                .build());

        movimientoService.crear(MovimientoDTO.builder()
                .numeroCuenta("123456")
                .tipoMovimiento("Retiro")
                .valor(new BigDecimal("50.00"))
                .build());

        // Verificar que se guardaron
        java.util.List<Movimiento> movimientos =
                movimientoRepository.findByCuentaId(cuentaTest.getId());

        assertEquals(2, movimientos.size());
    }
}
