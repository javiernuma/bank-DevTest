package com.bankdp.cuenta.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "movimiento", indexes = {
        @Index(name = "idx_movimiento_fecha", columnList = "fecha"),
        @Index(name = "idx_movimiento_cuenta_id", columnList = "cuenta_id")
})
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Movimiento {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotNull(message = "La fecha es obligatoria")
    @Column(nullable = false)
    @Builder.Default
    private LocalDateTime fecha = LocalDateTime.now();

    @NotNull(message = "El tipo de movimiento es obligatorio")
    @Column(name = "tipo_movimiento", nullable = false, length = 20)
    private String tipoMovimiento; // Deposito o Retiro

    @NotNull(message = "El valor es obligatorio")
    @Column(nullable = false, precision = 15, scale = 2)
    private BigDecimal valor;

    @NotNull(message = "El saldo es obligatorio")
    @Column(nullable = false, precision = 15, scale = 2)
    private BigDecimal saldo; // Saldo resultante después del movimiento

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "cuenta_id", nullable = false)
    private Cuenta cuenta;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    /**
     * Valida que el movimiento tenga datos correctos
     */
    public void validate() {
        if (tipoMovimiento == null || (!tipoMovimiento.equals("Deposito") && !tipoMovimiento.equals("Retiro"))) {
            throw new IllegalArgumentException("El tipo de movimiento debe ser 'Deposito' o 'Retiro'");
        }
        if (valor == null || valor.compareTo(BigDecimal.ZERO) == 0) {
            throw new IllegalArgumentException("El valor no puede ser cero");
        }
        if (cuenta == null) {
            throw new IllegalArgumentException("El movimiento debe estar asociado a una cuenta");
        }
    }

    /**
     * Verifica si es un depósito
     */
    public boolean esDeposito() {
        return "Deposito".equals(this.tipoMovimiento);
    }

    /**
     * Verifica si es un retiro
     */
    public boolean esRetiro() {
        return "Retiro".equals(this.tipoMovimiento);
    }

    /**
     * Obtiene el valor absoluto del movimiento
     */
    public BigDecimal getValorAbsoluto() {
        return valor.abs();
    }
}
