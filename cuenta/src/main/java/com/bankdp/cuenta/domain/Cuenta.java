package com.bankdp.cuenta.domain;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "cuenta", indexes = {
        @Index(name = "idx_cuenta_numero", columnList = "numeroCuenta"),
        @Index(name = "idx_cuenta_cliente_id", columnList = "clienteId"),
        @Index(name = "idx_cuenta_estado", columnList = "estado")
})
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Cuenta {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "El número de cuenta es obligatorio")
    @Column(name = "numero_cuenta", nullable = false, unique = true, length = 50)
    private String numeroCuenta;

    @NotBlank(message = "El tipo de cuenta es obligatorio")
    @Column(name = "tipo_cuenta", nullable = false, length = 20)
    private String tipoCuenta; // Ahorros o Corriente

    @NotNull(message = "El saldo inicial es obligatorio")
    @PositiveOrZero(message = "El saldo inicial debe ser mayor o igual a cero")
    @Column(name = "saldo_inicial", nullable = false, precision = 15, scale = 2)
    private BigDecimal saldoInicial;

    @NotNull(message = "El saldo actual es obligatorio")
    @Column(name = "saldo_actual", nullable = false, precision = 15, scale = 2)
    private BigDecimal saldoActual;

    @Column(nullable = false)
    @Builder.Default
    private Boolean estado = true;

    @NotBlank(message = "El clienteId es obligatorio")
    @Column(name = "cliente_id", nullable = false, length = 50)
    private String clienteId;

    @OneToMany(mappedBy = "cuenta", cascade = CascadeType.ALL, orphanRemoval = true)
    @Builder.Default
    private List<Movimiento> movimientos = new ArrayList<>();

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    /**
     * Valida que la cuenta tenga datos correctos
     */
    public void validate() {
        if (numeroCuenta == null || numeroCuenta.trim().isEmpty()) {
            throw new IllegalArgumentException("El número de cuenta es obligatorio");
        }
        if (tipoCuenta == null || (!tipoCuenta.equals("Ahorros") && !tipoCuenta.equals("Corriente"))) {
            throw new IllegalArgumentException("El tipo de cuenta debe ser 'Ahorros' o 'Corriente'");
        }
        if (saldoInicial == null || saldoInicial.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("El saldo inicial no puede ser negativo");
        }
        if (clienteId == null || clienteId.trim().isEmpty()) {
            throw new IllegalArgumentException("El clienteId es obligatorio");
        }
    }

    /**
     * Verifica si hay saldo disponible para un retiro
     */
    public boolean tieneSaldoDisponible(BigDecimal monto) {
        return saldoActual.compareTo(monto) >= 0;
    }

    /**
     * Realiza un depósito en la cuenta
     */
    public void depositar(BigDecimal monto) {
        if (monto.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("El monto del depósito debe ser mayor a cero");
        }
        this.saldoActual = this.saldoActual.add(monto);
    }

    /**
     * Realiza un retiro de la cuenta
     */
    public void retirar(BigDecimal monto) {
        if (monto.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("El monto del retiro debe ser mayor a cero");
        }
        if (!tieneSaldoDisponible(monto)) {
            throw new IllegalArgumentException("Saldo no disponible");
        }
        this.saldoActual = this.saldoActual.subtract(monto);
    }

    /**
     * Agrega un movimiento a la cuenta
     */
    public void agregarMovimiento(Movimiento movimiento) {
        movimientos.add(movimiento);
        movimiento.setCuenta(this);
    }

    /**
     * Verifica si la cuenta está activa
     */
    public boolean estaActiva() {
        return Boolean.TRUE.equals(this.estado);
    }
}

