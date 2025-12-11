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
public class CuentaResponseDTO {

    @JsonProperty("id")
    private Long id;

    @JsonProperty("numeroCuenta")
    private String numeroCuenta;

    @JsonProperty("tipoCuenta")
    private String tipoCuenta;

    @JsonProperty("saldoInicial")
    private BigDecimal saldoInicial;

    @JsonProperty("saldoActual")
    private BigDecimal saldoActual;

    @JsonProperty("estado")
    private Boolean estado;

    @JsonProperty("clienteId")
    private String clienteId;

    @JsonProperty("createdAt")
    private LocalDateTime createdAt;

    @JsonProperty("updatedAt")
    private LocalDateTime updatedAt;
}
