package com.bankdp.cuenta.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class MovimientoResponseDTO {

    @JsonProperty("id")
    private Long id;

    @JsonProperty("fecha")
    private LocalDateTime fecha;

    @JsonProperty("tipoMovimiento")
    private String tipoMovimiento;

    @JsonProperty("valor")
    private BigDecimal valor;

    @JsonProperty("saldo")
    private BigDecimal saldo;

    @JsonProperty("numeroCuenta")
    private String numeroCuenta;

    @JsonProperty("createdAt")
    private LocalDateTime createdAt;
}
