package com.bankdp.cuenta.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

/**
 * DTO para Movimiento con validaciones mejoradas
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class MovimientoDTO {

    @NotBlank(message = "El numero de cuenta es obligatorio")
    @Pattern(regexp = "^[0-9]{6,20}$",
            message = "El numero de cuenta debe tener entre 6 y 20 digitos")
    @JsonProperty("numeroCuenta")
    private String numeroCuenta;

    @NotBlank(message = "El tipo de movimiento es obligatorio")
    @Pattern(regexp = "^(Deposito|Retiro)$",
            message = "El tipo de movimiento debe ser 'Deposito' o 'Retiro'")
    @JsonProperty("tipoMovimiento")
    private String tipoMovimiento;

    @NotNull(message = "El valor es obligatorio")
    @DecimalMin(value = "0.01", message = "El valor debe ser mayor a cero")
    @JsonProperty("valor")
    private BigDecimal valor;
}
