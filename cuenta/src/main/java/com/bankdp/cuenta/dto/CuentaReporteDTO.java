package com.bankdp.cuenta.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CuentaReporteDTO {

    @JsonProperty("numeroCuenta")
    private String numeroCuenta;

    @JsonProperty("tipo")
    private String tipo;

    @JsonProperty("saldoInicial")
    private BigDecimal saldoInicial;

    @JsonProperty("estado")
    private Boolean estado;

    @JsonProperty("movimientos")
    private List<MovimientoReporteDTO> movimientos;

    @JsonProperty("saldoDisponible")
    private BigDecimal saldoDisponible;
}
