package com.bankdp.cuenta.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.PositiveOrZero;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

/**
 * DTO para Cuenta con validaciones mejoradas
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CuentaDTO {

    @NotBlank(message = "El numero de cuenta es obligatorio")
    @Pattern(regexp = "^[0-9]{6,20}$",
            message = "El numero de cuenta debe tener entre 6 y 20 digitos")
    @JsonProperty("numeroCuenta")
    private String numeroCuenta;

    @NotBlank(message = "El tipo de cuenta es obligatorio")
    @Pattern(regexp = "^(Ahorros|Corriente)$",
            message = "El tipo de cuenta debe ser 'Ahorros' o 'Corriente'")
    @JsonProperty("tipoCuenta")
    private String tipoCuenta;

    @NotNull(message = "El saldo inicial es obligatorio")
    @PositiveOrZero(message = "El saldo inicial debe ser mayor o igual a cero")
    @JsonProperty("saldoInicial")
    private BigDecimal saldoInicial;

    @NotNull(message = "El estado es obligatorio")
    @JsonProperty("estado")
    private Boolean estado;

    @NotBlank(message = "El clienteId es obligatorio")
    @Pattern(regexp = "^CLI[0-9]{3,10}$",
            message = "El clienteId debe tener el formato CLI### (ej: CLI001)")
    @JsonProperty("clienteId")
    private String clienteId;
}
